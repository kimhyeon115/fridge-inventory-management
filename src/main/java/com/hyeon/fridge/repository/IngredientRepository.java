package com.hyeon.fridge.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hyeon.fridge.domain.Ingredient;

@Repository	// 생략 가능, 명시 권장
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
	// 기본 CRUD 메서드가 이미 포함

	List<Ingredient> findByStorageIdAndNameOrderByIdAsc(long targetStorageId, String ingredientName);
}
