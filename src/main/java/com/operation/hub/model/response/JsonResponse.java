package com.operation.hub.model.response;

import com.operation.hub.enums.ServiceResult;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 공통 API(ajax) 응답 형식.
 * 성공: HTTP 200, { "result": true, "message": "SUCCESS", "data": 실제 데이터 }
 * 실패: HTTP 400, { "result": false, "message": ErrorCode 이름, "data": 안내 문구 } (GlobalExceptionHandler 가 만든다)
 * 예) return ResponseEntity.ok(new JsonResponse<>(list));
 *     return ResponseEntity.ok(new JsonResponse<>(null));   // 돌려줄 데이터가 없는 저장 / 삭제
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class JsonResponse<T> {

    // 처리 성공 여부
    private boolean result;
    // 성공이면 ServiceResult 이름, 실패면 ErrorCode 이름
    private String message;
    // 응답 데이터 (성공: 실제 데이터, 실패: 안내 문구 또는 항목별 오류)
    private T data;

    public JsonResponse(T data) {
        this.result = true;
        this.message = ServiceResult.SUCCESS.name();
        this.data = data;
    }
}
