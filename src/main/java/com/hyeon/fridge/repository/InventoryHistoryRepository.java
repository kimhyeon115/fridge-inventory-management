package com.hyeon.fridge.repository;

import com.hyeon.fridge.domain.InventoryHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryHistoryRepository extends JpaRepository<InventoryHistory, Long> {
	// 기본 CRUD 메서드가 이미 포함
}
