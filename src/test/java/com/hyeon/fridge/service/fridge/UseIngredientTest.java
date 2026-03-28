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
class UseIngredientTest {
	
	// 테스트에서는 final을 빼고 @Autowired를 사용
	@Autowired private FridgeService fridgeService;
	@Autowired private IngredientRepository ingredientRepository;
	@Autowired private InventoryHistoryRepository inventoryHistoryRepository;
	@Autowired private EntityManager em;
	
	
	// [Step 1] 출고 데이터 준비 (자재: 7, 수량: 0.5)
	long sourceId = 12;
	double quantity = 0.4;
	
	
	@Test
	@Commit  // DB 결과를 직접 확인하고 싶을 때만 사용
	@DisplayName("식자재 재고 업데이트 및 출고 이력 생성 테스트")
	void useingredient() {
		
		// [Step 2] 기존 식자재 정보 조회
		Ingredient ingredient = em.find(Ingredient.class, sourceId);
		double beforeQuantity = ingredient.getTotalQuantity();
		
		// [Step 3] 서비스 호출 (재고 업데이트 + 출고 이력 등록)
		fridgeService.useIngredient(sourceId, quantity);
		
		// 중요! DB 반영 후 메모리 비우기
	    em.flush();
	    em.clear();
		
		// [Step 4] 식자재 재고 업데이트 검증
		Ingredient updatedSource = ingredientRepository.findById(sourceId)
                .orElseThrow(() -> new RuntimeException("수정된 식자재가 존재하지 않습니다."));
		
		assertThat(updatedSource.getTotalQuantity()).isEqualTo(beforeQuantity - quantity);
		
		// [Step 5] 출고 이력 검증
		List<InventoryHistory> historyList = inventoryHistoryRepository.findByIngredientId(sourceId, "OUT");
        
		assertThat(historyList.isEmpty()).isFalse();
		
		// 가장 최근 이력 가져오기 (리스트의 마지막 요소)
		InventoryHistory latestHistory = historyList.get(historyList.size() - 1);
		
		assertThat(latestHistory.getType().name()).isEqualTo("OUT");
	    assertThat(latestHistory.getChangeQuantity()).isEqualTo(quantity);
	    
	    // 콘솔 출력 (성공 확인용)
        System.out.println("=== 출고 테스트 성공 ===");
	    System.out.println("출고 전 수량: " + beforeQuantity);
	    System.out.println("출고 후 수량: " + updatedSource.getTotalQuantity());
	    System.out.println("출고 이력 ID: " + latestHistory.getId());
		
	}

}
