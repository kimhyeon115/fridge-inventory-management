package com.hyeon.fridge.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ingredient {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", columnDefinition = "BIGINT COMMENT '자재 ID'")
	private Long id;
	
	
	@Column(name = "name", nullable = false, columnDefinition = "VARCHAR(50) COMMENT '자재 명칭'")
	private String name;
	
	
	// 연관관계 매핑: 어떤 카테고리 인가?
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "category_id", nullable = false, columnDefinition = "BIGINT COMMENT '분류 ID'")
	private Category category;
	
	
	// 연관관계 매핑: 어느 보관소에 있는가?
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "storage_id", nullable = false, columnDefinition = "BIGINT COMMENT '보관소 ID'")
	private Storage storage;
	
	
	@Column(name = "totalQuantity", nullable = false, columnDefinition = "Double COMMENT '현재 수량'")
	private Double totalQuantity;
	
	
	@Column(name = "unitCode", nullable = false, columnDefinition = "VARCHAR(20) COMMENT '단위 코드'")
	private String unitCode;
	
	
	@Column(name = "expirationDate", columnDefinition = "DATETIME COMMENT '유통기한'")
	private LocalDateTime expirationDate;
	
	
	@Builder
	public Ingredient(String name, Category category, Storage storage, Double totalQuantity, 
					  String unitCode, LocalDateTime expirationDate) {
		this.name = name;
		this.category = category;
		this.storage = storage;
		this.totalQuantity = totalQuantity;
		this.unitCode = unitCode;
		this.expirationDate = expirationDate;
	}
	
	
	// 비즈니스 로직: 재고 변경 및 보관 장소 이동
	public void updateQuantity(Double quantity) {
		this.totalQuantity = quantity;
	}
	
	
	public void moveStorage(Storage newStorage) {
		this.storage = newStorage;
	}

}
