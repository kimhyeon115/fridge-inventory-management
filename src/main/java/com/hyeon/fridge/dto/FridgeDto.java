package com.hyeon.fridge.dto;

public class FridgeDto {

	// 입고 요청
	public record RegisterRequest(
		String name, 
        Long categoryId, 
        Long storageId, 
        Double quantity, 
        String unitCode
	) {}
	
	
	// 출고 요청
    public record UseRequest(
        Long ingredientId, 
        Double quantity
    ) {}

    
    // 이동 요청
    public record MoveRequest(
        Long ingredientId, 
        Long targetStorageId, 
        Double quantity
    ) {}

    
    // 공통 응답 (성공 시 생성된 ID와 메시지 반환)
    public record FridgeResponse(
        Long id, 
        String message
    ) {}
    
}
