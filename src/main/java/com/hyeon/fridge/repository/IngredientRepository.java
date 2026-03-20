package com.hyeon.fridge.repository;

import com.hyeon.fridge.domain.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository	// 생략 가능, 명시 권장
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
	// 기본 CRUD 메서드가 이미 포함
}
