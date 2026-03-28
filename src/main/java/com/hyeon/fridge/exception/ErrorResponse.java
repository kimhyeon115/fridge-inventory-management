package com.hyeon.fridge.exception;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ErrorResponse {
	private final LocalDateTime timestamp = LocalDateTime.now();
    private final int status;			// HTTP 상태 코드 (400, 404 등)
    private final String error;			// 에러 종류 (BAD_REQUEST 등)
    private final String code;			// 우리가 정한 커스텀 에러 코드 (선택사항)
    private final String message;		// 사용자에게 보여줄 메시지
}
