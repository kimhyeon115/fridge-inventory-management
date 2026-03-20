package com.hyeon.fridge.domain;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.transaction.annotation.Transactional;

import com.hyeon.fridge.repository.IngredientRepository;
import com.hyeon.fridge.service.FridgeService;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional // 테스트 후 DB 롤백
class IngredientRepositoryTest {
	
	@Autowired
	FridgeService fridgeService;

	@Autowired
	private IngredientRepository ingredientRepository;
	
	@Autowired
	private EntityManager em;  // 기초 데이터 조회를 위해 사용

	@Test
	@Commit  // 실제 데이터 확인용
	@DisplayName("식자재 관리 통합 시나리오 (등록 -> 이동 -> 출고)")
	void fridgeScenarioTest() {
		// [Step 1] 기초 데이터 준비 (소고기: 6, 냉동실: 3, 냉장실: 2)
        Category beefCategory = em.find(Category.class, 6L);
        Storage freezer = em.find(Storage.class, 3L);
        Storage fridge = em.find(Storage.class, 2L);
        
        // [Step 2] 최초 등록: 냉동실에 한우 등심 5kg 입고
        Ingredient beef = Ingredient.builder()
            .name("한우 등심")
            .category(beefCategory) // 카테고리 연결
            .storage(freezer)       // 보관소 연결
            .totalQuantity(5.0)     // 수량 2
            .unitCode("UNIT_KG")    // 공통코드(킬로그램)
            .build();
		
        Long sourceId = fridgeService.registerIngredient(beef);
        
        // 영속성 컨텍스트를 비워 실제 DB 상태를 반영하기 위해 flush/clear (선택사항)
        em.flush();
        em.clear();
		
        // [Step 3] 이동: 냉동실에서 냉장실로 1.2kg 이동 (원본엔 3.8kg 남아야 함)
        fridgeService.moveIngredient(sourceId, fridge.getId(), 1.2);
        
        em.flush();
        em.clear();
        
        // [Step 4] 출고: 냉동실에 남은 3.8kg 중 1.5kg을 요리에 사용 (최종 2.3kg 남아야 함)
        fridgeService.useIngredient(sourceId, 1.5);
        
        // [Step 5] 최종 검증
        // 1. 원본(냉동실) 자재 검증
        Ingredient updatedSource = ingredientRepository.findById(sourceId)
                .orElseThrow();
        
        // 최종 수량 확인: 5.0 - 1.2(이동) - 1.5(출고) = 2.3
        assertThat(updatedSource.getTotalQuantity()).isEqualTo(2.3);
        
        // 2. 이동된 자재(냉장실) 존재 여부 및 수량 확인
        // (이름과 보관소로 조회 - 실제 서비스에선 이 작업이 많으므로 테스트해봅니다)
        boolean existsInFridge = ingredientRepository.findAll().stream()
                .anyMatch(i -> i.getStorage().getId().equals(fridge.getId()) 
                          && i.getTotalQuantity() == 1.2);
        
        assertThat(existsInFridge).isTrue();

        System.out.println("테스트 완료! 냉동실 잔량: " + updatedSource.getTotalQuantity());
    }

}
