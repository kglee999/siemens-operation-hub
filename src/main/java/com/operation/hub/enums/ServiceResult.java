package com.operation.hub.enums;

// 공통 API 응답(JsonResponse)의 message 에 들어가는 처리 결과
public enum ServiceResult {
    SUCCESS,
    FAIL,
    INVALID_PARAM,
    BAD_REQUEST,
    // 로그인 안 됨 / 세션 만료 (HTTP 401)
    UNAUTHORIZED,
    // 권한 없음 (HTTP 403)
    FORBIDDEN,
    NOT_FOUND
}
