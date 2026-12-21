package com.operation.hub.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.operation.hub.enums.ErrorCode;
import com.operation.hub.enums.ServiceResult;
import com.operation.hub.model.response.JsonResponse;

import lombok.extern.slf4j.Slf4j;

/**
 * API(ajax) 요청의 오류를 공통 응답(JsonResponse, HTTP 400)으로 바꾼다. 화면의 siemens.fetch 가 data 의 문구를 알림으로 띄운다.
 * JSP 화면 요청의 오류(404, 500)까지 JSON 으로 바뀌지 않도록 모든 예외(Exception)는 여기서 잡지 않는다.
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    // @Validated 검증 오류: data 는 { 항목 이름: 안내 문구 }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    protected ResponseEntity<JsonResponse<Object>> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        log.error(e.getMessage());
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return new ResponseEntity<>(new JsonResponse<>(false, ServiceResult.INVALID_PARAM.name(), errors), HttpStatus.BAD_REQUEST);
    }

    // 코드에서 직접 알린 입력 값 오류 (CustomValidationException): 위와 같은 모양
    @ExceptionHandler(CustomValidationException.class)
    protected ResponseEntity<JsonResponse<Object>> handleValidationException(CustomValidationException e) {
        log.error(e.getMessage());
        return new ResponseEntity<>(new JsonResponse<>(false, ServiceResult.INVALID_PARAM.name(), e.getErrors()), HttpStatus.BAD_REQUEST);
    }

    // 요청 본문 JSON 을 읽지 못한 경우 (형식이 잘못된 숫자 / 날짜 등)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    protected ResponseEntity<JsonResponse<Object>> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        log.error(e.getMessage());
        return new ResponseEntity<>(new JsonResponse<>(false, ServiceResult.INVALID_PARAM.name(), null), HttpStatus.BAD_REQUEST);
    }

    // 업로드한 엑셀을 읽을 수 없을 때: message 는 EXCEL_UPLOAD_ERROR, data 는 안내 문구
    @ExceptionHandler(ExcelUploadException.class)
    protected ResponseEntity<JsonResponse<Object>> handleExcelUploadException(ExcelUploadException e) {
        log.error(e.getMessage());
        return new ResponseEntity<>(new JsonResponse<>(false, ErrorCode.EXCEL_UPLOAD_ERROR.name(), e.getMessage()), HttpStatus.BAD_REQUEST);
    }

    // 업무 오류: message 는 ErrorCode 이름, data 는 안내 문구 (오류 목록으로 던졌으면 그 목록)
    @ExceptionHandler(BusinessException.class)
    protected ResponseEntity<JsonResponse<Object>> handleBusinessException(BusinessException e) {
        log.error(e.getMessage());
        Object data = e.getErrors() != null ? e.getErrors() : e.getText();
        return new ResponseEntity<>(new JsonResponse<>(false, e.getMessage(), data), HttpStatus.BAD_REQUEST);
    }
}
