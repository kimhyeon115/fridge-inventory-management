package com.hyeon.fridge.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Category {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", columnDefinition = "BIGINT COMMENT '분류 ID'")
	private Long id;
	
	
	@Column(name = "name", nullable = false, columnDefinition = "VARCHAR(20) COMMENT '분류 명칭'")
	private String name;
	
	
	// 부모 카테고리 (대분류 부모가 Null)
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "parent_id", columnDefinition = "BIGINT COMMENT '부모 분류 ID'")
	private Category parent;
	
	
	// 자식 카테고리 리스트 (대분류 아래의 소분류들)
	@OneToMany(mappedBy = "parent")
	private List<Category> child = new ArrayList<>();
	
	
	@Column(columnDefinition = "INT COMMENT '분류 레벨'")
	private Integer level; // 1: 타입, 2: 대분류, 3: 소분류
	
	
	public Category(String name, Category parent, Integer level) {
		this.name = name;
		this.parent = parent;
		this.level = level;
	}

}
