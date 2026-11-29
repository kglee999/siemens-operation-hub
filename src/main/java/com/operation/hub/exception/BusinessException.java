package com.operation.hub.exception;

import com.operation.hub.enums.ErrorCode;

import lombok.Getter;

/**
 * 업무 오류. 서비스에서 던지면 GlobalExceptionHandler 가 HTTP 400 의 JsonResponse 로 바꾼다
 * (message: ErrorCode 이름, data: 안내 문구). 트랜잭션은 롤백된다.
 */
@Getter
public class BusinessException extends RuntimeException {

    // 화면에 보여 줄 안내 문구
    private final String text;

    public BusinessException(ErrorCode errorCode) {
        this(errorCode, errorCode.getText());
    }

    // 안내 문구를 직접 정할 때
    public BusinessException(ErrorCode errorCode, String text) {
        super(errorCode.name());
        this.text = text;
    }
}
