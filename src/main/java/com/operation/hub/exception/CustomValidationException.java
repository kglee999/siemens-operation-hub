package com.operation.hub.exception;

import java.util.Map;

import com.operation.hub.enums.ServiceResult;

import lombok.Getter;

/**
 * 입력 값 오류를 코드에서 직접 알릴 때 던진다 (showcle 프로젝트의 CustomValidationException).
 * GlobalExceptionHandler 가 @Validated 검증 오류와 같은 모양(HTTP 400, INVALID_PARAM, data: { 항목: 안내 문구 })으로 바꾼다.
 * 예) throw new CustomValidationException(Map.of("pernr", "이미 등록된 사번입니다."));
 */
@Getter
public class CustomValidationException extends RuntimeException {

    private final Map<String, String> errors;

    public CustomValidationException(Map<String, String> errors) {
        super(ServiceResult.INVALID_PARAM.name());
        this.errors = errors;
    }
}
