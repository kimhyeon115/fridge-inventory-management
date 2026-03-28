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
import com.hyeon.fridge.dto.FridgeDto;
import com.hyeon.fridge.dto.FridgeDto.RegisterRequest;
import com.hyeon.fridge.repository.IngredientRepository;
import com.hyeon.fridge.repository.InventoryHistoryRepository;
import com.hyeon.fridge.service.FridgeService;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional  // 테스트 후 DB 롤백
class RegisterIngredientTest {
	
	// 테스트에서는 final을 빼고 @Autowired를 사용
	@Autowired private FridgeService fridgeService;
	@Autowired private IngredientRepository ingredientRepository;
	@Autowired private InventoryHistoryRepository inventoryHistoryRepository;
	@Autowired private EntityManager em;
	
	
	// [Step 1] 입고 데이터 준비 (소고기: 6, 냉동실: 3)
	long categoryId = 6;		// 분류 ID
	long storageId = 3;			// 보관소 ID
	String name = "호주산 안심";	// 자재 명칭
	double quantity = 1.8;		// 자재 수량
	String unit = "UNIT_KG";	// 단위
	
	
	@Test
	@Commit  // DB 결과를 직접 확인하고 싶을 때만 사용
	@DisplayName("식자재 등록 및 입고 이력 생성 테스트")
	void registerIngredient() {
		
		// [Step 2] 기초 정보 조회 및 등록할 식자재 객체 빌드
		RegisterRequest fridge = new FridgeDto.RegisterRequest(
	            name, 
	            categoryId, 
	            storageId, 
	            quantity, 
	            unit
	    );
        
        // [Step 3] 서비스 호출 (등록 + 입고 이력 동시 저장)
        Long sourceId = fridgeService.registerIngredient(fridge);
        
        // 중요! DB에 밀어넣고 메모리 비우기
        em.flush();
        em.clear();
        
        // [Step 4] 식자재 등록 검증
        Ingredient savedIngredient = ingredientRepository.findById(sourceId)
                .orElseThrow(() -> new RuntimeException("식자재가 저장되지 않았습니다."));
        
        assertThat(savedIngredient.getCategory().getId()).isEqualTo(categoryId);
        assertThat(savedIngredient.getStorage().getId()).isEqualTo(storageId);
        assertThat(savedIngredient.getName()).isEqualTo(name);
        assertThat(savedIngredient.getTotalQuantity()).isEqualTo(quantity);
        assertThat(savedIngredient.getUnitCode()).isEqualTo(unit);
        
        // [Step 5] 입고 이력 검증
        List<InventoryHistory> historyList = inventoryHistoryRepository.findByIngredientId(savedIngredient.getId(), "IN");
        
        assertThat(historyList).isNotNull();
        assertThat(historyList.isEmpty()).isFalse();
        
        InventoryHistory inventoryHistory = historyList.get(0);
        assertThat(inventoryHistory.getType().toString()).isEqualTo("IN");
        assertThat(inventoryHistory.getChangeQuantity()).isEqualTo(quantity);
        assertThat(inventoryHistory.getIngredient().getId()).isEqualTo(savedIngredient.getId());
        
        // 콘솔 출력 (성공 확인용)
        System.out.println("=== 등록 테스트 성공 ===");
        System.out.println("자재 등록 수량: " + savedIngredient.getTotalQuantity());
        System.out.println("입고 이력 수량: " + inventoryHistory.getChangeQuantity());
        System.out.println("자재 등록 ID: " + savedIngredient.getId() + ", 입고 이력 ID: " + inventoryHistory.getId());
        
	}

}
