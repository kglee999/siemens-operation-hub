package com.operation.hub.api.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.operation.hub.common.service.BatchLogService;
import com.operation.hub.enums.BatchType;
import com.operation.hub.enums.ErrorCode;
import com.operation.hub.enums.ServiceResult;
import com.operation.hub.model.batch.MainDb;
import com.operation.hub.model.batch.MainDbSaveRequest;
import com.operation.hub.snowflake.service.MainDbService;
import com.operation.hub.exception.BusinessException;
import com.operation.hub.model.batch.BatchLog;
import com.operation.hub.model.response.JsonResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Snowflake 연동 API (CS Webtool 의 SnowFlakeController).
 * 인증: 헤더 "Authorization: Basic base64(username:password)" (application.yml 의 siemens.snowflake.api.username / password).
 * 로그인 세션 없이 서버끼리 부르므로 CSRF 검사에서 뺀다 (SecurityConfig 의 /api/**).
 * 응답은 이 프로젝트의 JsonResponse 형식이다: 성공 200 { result: true, message: "SUCCESS" },
 * 인증 실패 401 { result: false, message: "UNAUTHORIZED", data: 사유 }, 파라미터 오류 400 { result: false, message: "MAIN_DB_INVALID", data: 사유 },
 * 처리 오류 500 { result: false, message: "FAIL" }.
 */
@Slf4j
@RestController
@RequestMapping("/api/snowflake")
@RequiredArgsConstructor
public class SnowflakeController {

    // 등록자 (배치 로그 / 장비 정보 created_by)
    private static final String CREATED_BY = "SNOWFLAKE";
    private static final String BASIC_PREFIX = "Basic ";
    // 검증 오류 필드 경로에서 행 번호를 꺼낸다 (list[2].serialNo → 2)
    private static final Pattern ROW_INDEX = Pattern.compile("\\[(\\d+)]");

    private final MainDbService mainDbService;
    private final BatchLogService batchLogService;

    @Value("${siemens.snowflake.api.username}")
    private String apiUsername;

    @Value("${siemens.snowflake.api.password}")
    private String apiPassword;

    /**
     * 장비 정보(Main DB) 전체 수신. 기존 SOURCE 를 모두 지우고 받은 목록을 넣는다 (CFRM 반영은 MainDbScheduler).
     * 인증을 통과한 요청은 결과와 관계없이 배치 로그(siemens_batch_log, MAIN_DB_SOURCE)를 남긴다.
     */
    @PostMapping("/main-db")
    public ResponseEntity<JsonResponse<Object>> mainDb(@RequestHeader(value = "Authorization", required = false) String authorization,
                                                       @Validated @RequestBody(required = false) MainDbSaveRequest param,
                                                       BindingResult bindingResult) {
        // 1. 인증 (인증 실패는 배치 로그를 남기지 않는다)
        String authError = checkAuthorization(authorization);
        if (authError != null) return fail(HttpStatus.UNAUTHORIZED, ServiceResult.UNAUTHORIZED.name(), authError);

        List<MainDb> list = param == null ? null : param.getList();
        BatchLog batchLog = BatchLog.start(BatchType.MAIN_DB_SOURCE, CREATED_BY);
        batchLog.setResultSummary("수신: " + (list == null ? 0 : list.size()) + "건");

        ResponseEntity<JsonResponse<Object>> response;
        try {
            // 2. 필수값 검증 실패: 지우거나 넣지 않고 끝낸다 (기존 SOURCE 유지)
            if (bindingResult.hasErrors()) throw new BusinessException(ErrorCode.MAIN_DB_INVALID, validationMessage(bindingResult.getFieldError()));

            // 3. 전체 삭제 뒤 전체 등록 (서비스의 한 트랜잭션: 실패하면 삭제도 롤백)
            batchLog.success(mainDbService.insertSource(list, CREATED_BY));
            response = ResponseEntity.ok(new JsonResponse<>(null));

        } catch (BusinessException e) {
            // BusinessException 의 message 는 ErrorCode 이름이다
            batchLog.fail("Parameter Error: " + e.getText());
            response = fail(HttpStatus.BAD_REQUEST, e.getMessage(), e.getText());

        } catch (Exception e) {
            log.error("snowflake main-db failed. {}", e.getMessage(), e);
            batchLog.fail(e.getClass().getSimpleName() + ": " + e.getMessage());
            response = fail(HttpStatus.INTERNAL_SERVER_ERROR, ServiceResult.FAIL.name(), null);
        }

        // 4. 배치 로그 (저장 실패는 서버 로그로만 남고 응답에는 영향이 없다)
        batchLogService.insert(batchLog);
        return response;
    }

    // Basic 인증 확인. 맞으면 null, 아니면 사유
    private String checkAuthorization(String authorization) {
        if (!StringUtils.hasText(authorization)) return "Authorization is Null";
        if (!authorization.regionMatches(true, 0, BASIC_PREFIX, 0, BASIC_PREFIX.length())) return "Authorization is Not Basic";

        String credential;
        try {
            credential = new String(Base64.getDecoder().decode(authorization.substring(BASIC_PREFIX.length()).trim()), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return "Authorization is Invalid";
        }

        // username:password (password 에 ':' 가 있을 수 있어 첫 번째 ':' 로 나눈다)
        int idx = credential.indexOf(':');
        if (idx < 0) return "Authorization is Invalid";

        // 비교 시간으로 값을 짐작할 수 없도록 MessageDigest.isEqual 로 비교한다
        boolean userMatched = MessageDigest.isEqual(apiUsername.getBytes(StandardCharsets.UTF_8), credential.substring(0, idx).getBytes(StandardCharsets.UTF_8));
        boolean passMatched = MessageDigest.isEqual(apiPassword.getBytes(StandardCharsets.UTF_8), credential.substring(idx + 1).getBytes(StandardCharsets.UTF_8));
        return userMatched && passMatched ? null : "Authorization is Not Matched";
    }

    // 검증 오류 문구: 행 번호가 있으면 앞에 붙인다 ("[2] Serial No is required")
    private static String validationMessage(FieldError error) {
        if (error == null) return "Invalid request";
        Matcher m = ROW_INDEX.matcher(error.getField());
        return (m.find() ? "[" + m.group(1) + "] " : "") + error.getDefaultMessage();
    }

    private static ResponseEntity<JsonResponse<Object>> fail(HttpStatus status, String message, Object data) {
        return ResponseEntity.status(status).body(new JsonResponse<>(false, message, data));
    }
}
