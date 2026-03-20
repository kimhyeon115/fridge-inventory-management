package com.hyeon.fridge.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Storage {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", columnDefinition = "BIGINT COMMENT '보관소 ID'")
	private Long id;
	
	
	@Column(name = "name", nullable = false, columnDefinition = "VARCHAR(20) COMMENT '보관소 명칭'")
	private String name;
	
	
	public Storage(String name) {
		this.name = name;
	}

}
