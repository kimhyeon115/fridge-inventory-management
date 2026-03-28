package com.hyeon.fridge.service.fridge;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.transaction.annotation.Transactional;

import com.hyeon.fridge.domain.Ingredient;
import com.hyeon.fridge.domain.InventoryHistory;
import com.hyeon.fridge.repository.IngredientRepository;
import com.hyeon.fridge.repository.InventoryHistoryRepository;
import com.hyeon.fridge.service.FridgeService;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional  // 테스트 후 DB 롤백
class MoveIngredientTest {
	
	// 테스트에서는 final을 빼고 @Autowired를 사용
	@Autowired private FridgeService fridgeService;
	@Autowired private IngredientRepository ingredientRepository;
	@Autowired private InventoryHistoryRepository inventoryHistoryRepository;
	@Autowired private EntityManager em;
	
	
	// [Step 1] 이동 데이터 준비 (자재: 7, 냉장실: 2)
	long sourceId = 12;			// 타겟 자재 ID
	long targetStorageId = 2;	// 타겟 보관소 ID
	double moveQuantity = 0.2;	// 이동 수량
	
	
	@Test
	@Commit  // DB 결과를 직접 확인하고 싶을 때만 사용
	@DisplayName("식자재 재고 업데이트 및 이동 이력 생성 테스트")
	void moveIngredient() {
		
		// [Step 2] 기존 식자재 정보 조회
		Ingredient ingredient = em.find(Ingredient.class, sourceId);
		double beforeQuantity = ingredient.getTotalQuantity();
		String ingredientName = ingredient.getName();
		
		// [Step 3] 서비스 호출 ( 재고 업데이트 + 이동 이력 등록)
		fridgeService.moveIngredient(sourceId, targetStorageId, moveQuantity);
		
		// 중요! DB 반영 후 메모리 비우기
	    em.flush();
	    em.clear();
	    
	    // [Step 4] 식자재 레코드 검증
	    // 1.기존 식자재 재고 차감 확인
		Ingredient updatedSource = ingredientRepository.findById(sourceId)
                .orElseThrow(() -> new RuntimeException("수정된 식자재가 존재하지 않습니다."));
		
		assertThat(updatedSource.getTotalQuantity()).isEqualTo(beforeQuantity - moveQuantity);
		
		// 2.신규 식자재 생성 확인
		List<Ingredient> targets = ingredientRepository.findByStorageIdAndNameOrderByIdAsc(targetStorageId, ingredientName);
				
		// 리스트의 마지막 요소(가장 큰 ID)가 방금 이동되어 생성된 레코드
		Ingredient targetIngredient = targets.get(targets.size() - 1);

		assertThat(targetIngredient.getTotalQuantity()).isEqualTo(moveQuantity);
		assertThat(targetIngredient.getId()).isGreaterThan(sourceId);
		
        // [Step 5] 이력(History) 전수 검증
        // 출발지(MOVE)와 도착지(IN) 이력을 모두 조회
        List<InventoryHistory> sourceHistories = inventoryHistoryRepository.findByIngredientId(sourceId, "MOVE");
        List<InventoryHistory> targetHistories = inventoryHistoryRepository.findByIngredientId(targetIngredient.getId(), "IN");

        // 1. 기존 식자재 이동 이력(MOVE) 확인
        assertThat(sourceHistories).isNotEmpty();
        InventoryHistory moveLog = sourceHistories.get(sourceHistories.size() - 1);
        assertThat(moveLog.getType().name()).isEqualTo("MOVE");
        assertThat(moveLog.getChangeQuantity()).isEqualTo(moveQuantity);
        assertThat(moveLog.getToStorage().getId()).isEqualTo(targetStorageId);

        // 2. 신규 식자재 입고 이력(IN) 확인
        assertThat(targetHistories).isNotEmpty();
        InventoryHistory inLog = targetHistories.get(targetHistories.size() - 1);
        assertThat(inLog.getType().name()).isEqualTo("IN");
        assertThat(inLog.getChangeQuantity()).isEqualTo(moveQuantity);

        // 콘솔 출력 (성공 확인용)
        System.out.println("=== 이동 테스트 성공 ===");
        System.out.println("출발지 남은 수량: " + updatedSource.getTotalQuantity());
        System.out.println("도착지 생성 수량: " + targetIngredient.getTotalQuantity());
        System.out.println("이동 이력 ID: " + moveLog.getId() + ", 입고 이력 ID: " + inLog.getId());
        
    }

}
