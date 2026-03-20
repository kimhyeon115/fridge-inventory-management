package com.hyeon.fridge.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CommonCode {
	
	@Id
	@Column(columnDefinition = "VARCHAR(20) COMMENT '공용 코드'")
	private String code;
	
	
	@Column(nullable = false, columnDefinition = "VARCHAR(20) COMMENT '코드 명칭'")
	private String codeName;
	
	
	public CommonCode(String code, String codeName) {
		this.code = code;
		this.codeName = codeName;
	}

}
