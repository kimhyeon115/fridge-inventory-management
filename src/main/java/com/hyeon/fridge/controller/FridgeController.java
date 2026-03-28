package com.hyeon.fridge.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hyeon.fridge.dto.FridgeDto;
import com.hyeon.fridge.dto.FridgeDto.FridgeResponse;
import com.hyeon.fridge.dto.FridgeDto.MoveRequest;
import com.hyeon.fridge.dto.FridgeDto.RegisterRequest;
import com.hyeon.fridge.dto.FridgeDto.UseRequest;
import com.hyeon.fridge.service.FridgeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/fridge")
@RequiredArgsConstructor
public class FridgeController {
	
	private final FridgeService fridgeService;
	
	
	// 입고 (등록)
	@PostMapping("/register")
	public ResponseEntity<FridgeDto.FridgeResponse> register(@RequestBody RegisterRequest request) {
		Long savedId = fridgeService.registerIngredient(request);
		return ResponseEntity.ok(new FridgeResponse(savedId, "입고 처리가 완료되었습니다."));
	}
	
	
	// 출고 (소모)
    @PostMapping("/use")
    public ResponseEntity<FridgeDto.FridgeResponse> use(@RequestBody UseRequest request) {
        Long id = fridgeService.useIngredient(request.ingredientId(), request.quantity());
        return ResponseEntity.ok(new FridgeResponse(id, "출고 처리가 완료되었습니다."));
    }

    
    // 이동
    @PostMapping("/move")
    public ResponseEntity<FridgeDto.FridgeResponse> move(@RequestBody MoveRequest request) {
        Long newId = fridgeService.moveIngredient(request.ingredientId(), request.targetStorageId(), request.quantity());
        return ResponseEntity.ok(new FridgeResponse(newId, "이동 처리가 완료되었습니다."));
    }
    
}
