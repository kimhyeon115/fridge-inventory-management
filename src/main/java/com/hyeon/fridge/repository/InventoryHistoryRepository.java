package com.hyeon.fridge.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hyeon.fridge.domain.InventoryHistory;

@Repository	// 생략 가능, 명시 권장
public interface InventoryHistoryRepository extends JpaRepository<InventoryHistory, Long> {
	// 기본 CRUD 메서드가 이미 포함
	
	List<InventoryHistory> findByIngredientId(Long ingredientId, String type);  // 최초 등록 이력 조회
}
