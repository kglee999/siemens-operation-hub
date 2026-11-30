package com.operation.hub.exception;

import java.util.List;

import com.operation.hub.enums.ErrorCode;

import lombok.Getter;

/**
 * 업무 오류. 서비스에서 던지면 GlobalExceptionHandler 가 HTTP 400 의 JsonResponse 로 바꾼다
 * (message: ErrorCode 이름, data: 안내 문구, 오류 목록을 넘겼으면 그 목록). 트랜잭션은 롤백된다.
 */
@Getter
public class BusinessException extends RuntimeException {

    // 화면에 보여 줄 안내 문구
    private final String text;
    // 여러 건의 오류 (엑셀 업로드의 행별 오류 등). 있으면 응답의 data 가 이 목록이다
    private final List<String> errors;

    public BusinessException(ErrorCode errorCode) {
        this(errorCode, errorCode.getText());
    }

    // 안내 문구를 직접 정할 때
    public BusinessException(ErrorCode errorCode, String text) {
        super(errorCode.name());
        this.text = text;
        this.errors = null;
    }

    // 오류를 목록으로 돌려줄 때 (data: ["...", "..."])
    public BusinessException(ErrorCode errorCode, List<String> errors) {
        super(errorCode.name());
        this.text = errorCode.getText();
        this.errors = List.copyOf(errors);
    }
}
