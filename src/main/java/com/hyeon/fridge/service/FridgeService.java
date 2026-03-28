package com.hyeon.fridge.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hyeon.fridge.domain.Category;
import com.hyeon.fridge.domain.HistoryType;
import com.hyeon.fridge.domain.Ingredient;
import com.hyeon.fridge.domain.InventoryHistory;
import com.hyeon.fridge.domain.Storage;
import com.hyeon.fridge.dto.FridgeDto;
import com.hyeon.fridge.dto.FridgeDto.RegisterRequest;
import com.hyeon.fridge.repository.IngredientRepository;
import com.hyeon.fridge.repository.InventoryHistoryRepository;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)		// 기본적으로 읽기 전용으로 설정 (성능 이점)
@RequiredArgsConstructor			// final이 붙은 필드에 대해 생성자를 자동으로 만듦 (의존성 주입)
public class FridgeService {
	
	private final IngredientRepository ingredientRepository;
	private final InventoryHistoryRepository historyRepository;
	private final EntityManager em;
	
	
	/**
	 * 자재 최초 등록 및 입고 이력 생성
	 * @param 등록할 식자재 dto 객체
	 * @return 저장된 식자재의 ID
	 */
	@Transactional
	public Long registerIngredient(RegisterRequest dto) {
		
		// 1. 기초 정보 조회
		Storage storage = em.find(Storage.class, dto.storageId());
		Category category = em.find(Category.class, dto.categoryId());
		
		// 2. 식자재 객체 빌드 및 저장
		Ingredient ingredient = Ingredient.builder()
				.name(dto.name())
				.category(category)
				.storage(storage)
				.totalQuantity(dto.quantity())
				.unitCode(dto.unitCode())
				.build();
		
		Ingredient savedItem = ingredientRepository.save(ingredient);
		
		// 3. 입고 이력 객체 빌드 (도착지만 존재) 및 저장
		InventoryHistory history = InventoryHistory.builder()
				.ingredient(savedItem)
				.type(HistoryType.IN)
				.toStorage(savedItem.getStorage())
				.changeQuantity(savedItem.getTotalQuantity())
				.remark("최초 등록 및 입고")
				.build();
		
		historyRepository.save(history);
		
		return savedItem.getId();
	}
	
	
	/**
	 * 자재 이동 (원본 차감 + 신규 생성 + 양방향 이력)
	 * @param ingredientId 원본 자재 ID
	 * @param targetStorageId 이동할 보관소 ID
	 * @param moveQuantity 이동 수량
	 * @return 이동 저장된 식자재의 ID
	 */
	@Transactional
	public Long moveIngredient(Long ingredientId, Long targetStorageId, Double moveQuantity) {
		
		// 1. 데이터 조회 및 검증
		Ingredient source = ingredientRepository.findById(ingredientId)
				.orElseThrow(() -> new IllegalArgumentException("해당 식자재가 없습니다. ID: " + ingredientId));
		
		if (source.getTotalQuantity() < moveQuantity) {
			throw new IllegalStateException("이동 수량이 현재 재고보다 많습니다.");
		}
		
		// 2. 기초 정보 조회 및 재고 차감
		Storage targetStorage = em.find(Storage.class, targetStorageId);
		source.updateQuantity(source.getTotalQuantity() - moveQuantity);
		
		// 3. 새로운 자재 객체 빌드 및 등록
		Ingredient target = Ingredient.builder()
				.name(source.getName())
				.category(source.getCategory())
				.storage(targetStorage)
				.totalQuantity(moveQuantity)
				.unitCode(source.getUnitCode())
				.build();
		
		ingredientRepository.save(target);
		
		// 4. 이력 기록 (원본: 이동으로 인한 차감 기록)
		InventoryHistory history = InventoryHistory.builder()
				.ingredient(source)
				.type(HistoryType.MOVE)
				.fromStorage(source.getStorage())
				.toStorage(targetStorage)
				.changeQuantity(moveQuantity)
				.remark(moveQuantity + source.getUnitCode() + " 이동 출고 -> " + targetStorage.getName())
				.build();
		
		historyRepository.save(history);
		
		// 5. 이력 기록 (신규: 이동으로 인한 생성 기록) - 족보 완성!
		InventoryHistory targetHistory = InventoryHistory.builder()
				.ingredient(target)
				.type(HistoryType.IN)
				.fromStorage(source.getStorage())
				.toStorage(targetStorage)
				.changeQuantity(moveQuantity)
				.remark(source.getStorage().getName() + "로부터 " + moveQuantity + source.getUnitCode() + " 이동 입고")
				.build();
		
		historyRepository.save(targetHistory);
		
		return target.getId();
	}
	
	
	/**
	 * 자재 출고 (소모)
	 * @param ingredientId 소모할 자재 ID
	 * @param useQuantity 사용할 수량
	 * @return 수정된 식자재의 ID
	 */
	@Transactional
	public Long useIngredient(Long ingredientId, Double useQuantity) {
		
		// 1. 데이터 조회 및 검증
		Ingredient ingredient = ingredientRepository.findById(ingredientId)
				.orElseThrow(() -> new IllegalArgumentException("해당 식자재가 없습니다. ID: " + ingredientId));

		if (ingredient.getTotalQuantity() < useQuantity) {
			throw new IllegalStateException("재고가 부족합니다. (현재 재고: " + ingredient.getTotalQuantity() + ")");
		}

		// 2. 수량 차감
		ingredient.updateQuantity(ingredient.getTotalQuantity() - useQuantity);

		// 3. 출고 이력 생성 (소모이므로 fromStorage만 기록) 및 저장
		InventoryHistory history = InventoryHistory.builder()
				.ingredient(ingredient)
				.type(HistoryType.OUT)
				.fromStorage(ingredient.getStorage())
				.changeQuantity(useQuantity)
				.remark(useQuantity + ingredient.getUnitCode() + " 소모 완료")
				.build();

		historyRepository.save(history);
		
		return ingredient.getId();
		
	}

}
