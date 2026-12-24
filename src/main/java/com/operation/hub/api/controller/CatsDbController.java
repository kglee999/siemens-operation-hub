package com.operation.hub.api.controller;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
import com.operation.hub.exception.BusinessException;
import com.operation.hub.model.batch.BatchLog;
import com.operation.hub.model.batch.CatsDb;
import com.operation.hub.model.batch.CatsDbSaveRequest;
import com.operation.hub.model.response.JsonResponse;
import com.operation.hub.util.BasicAuthUtil;
import com.operation.hub.domain.workHours.service.CatsDbService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * RPA 52시간 CATSDB 연동 API. 처리 순서와 응답은 Snowflake 장비 정보 수신(SnowflakeController)과 같다.
 * 인증: 헤더 "Authorization: Basic base64(username:password)" (application.yml 의 siemens.catsdb.api.username / password).
 * 로그인 세션 없이 서버끼리 부르므로 CSRF 검사에서 뺀다 (SecurityConfig 의 /api/**).
 * 응답은 이 프로젝트의 JsonResponse 형식이다: 성공 200 { result: true, message: "SUCCESS" },
 * 인증 실패 401 { result: false, message: "UNAUTHORIZED", data: 사유 }, 파라미터 오류 400 { result: false, message: "BATCH_PARAM_INVALID", data: 사유 },
 * 처리 오류 500 { result: false, message: "FAIL" }.
 */
@Slf4j
@RestController
@RequestMapping("/api/catsDb")
@RequiredArgsConstructor
public class CatsDbController {

    // 등록자 (배치 로그 / CATSDB created_by)
    private static final String CREATED_BY = "RPA";
    // 검증 오류 필드 경로에서 행 번호를 꺼낸다 (list[2].pernr → 2)
    private static final Pattern ROW_INDEX = Pattern.compile("\\[(\\d+)]");

    private final CatsDbService catsDbService;
    private final BatchLogService batchLogService;

    @Value("${siemens.catsdb.api.username}")
    private String apiUsername;

    @Value("${siemens.catsdb.api.password}")
    private String apiPassword;

    /**
     * CATSDB 수신. 받은 목록의 작업날짜 기간을 지우고 받은 목록을 넣는다 (가공정보 반영은 등록된 CATS_DB 작업을 보는 배치).
     * 인증을 통과한 요청은 결과와 관계없이 배치 로그(siemens_batch_log, CATS_DB)를 남긴다.
     */
    @PostMapping
    public ResponseEntity<JsonResponse<Object>> insert(@RequestHeader(value = "Authorization", required = false) String authorization,
                                                       @Validated @RequestBody(required = false) CatsDbSaveRequest param,
                                                       BindingResult bindingResult) {
        // 1. 인증 (인증 실패는 배치 로그를 남기지 않는다)
        String authError = BasicAuthUtil.check(authorization, apiUsername, apiPassword);
        if (authError != null) return fail(HttpStatus.UNAUTHORIZED, ServiceResult.UNAUTHORIZED.name(), authError);

        List<CatsDb> list = param == null ? null : param.getList();
        BatchLog batchLog = BatchLog.start(BatchType.CATS_DB, CREATED_BY);
        batchLog.setResultSummary("수신: " + (list == null ? 0 : list.size()) + "건");

        ResponseEntity<JsonResponse<Object>> response;
        try {
            // 2. 필수값 검증 실패: 지우거나 넣지 않고 끝낸다 (기존 데이터 유지)
            if (bindingResult.hasErrors()) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, validationMessage(bindingResult.getFieldError()));

            // 3. 받은 기간 삭제 뒤 등록 (서비스의 한 트랜잭션: 실패하면 삭제도 롤백)
            batchLog.success(catsDbService.insert(list, CREATED_BY));
            response = ResponseEntity.ok(new JsonResponse<>(null));

        } catch (BusinessException e) {
            // BusinessException 의 message 는 ErrorCode 이름이다
            batchLog.fail("Parameter Error: " + e.getText());
            response = fail(HttpStatus.BAD_REQUEST, e.getMessage(), e.getText());

        } catch (Exception e) {
            log.error("catsDb insert failed. {}", e.getMessage(), e);
            batchLog.fail(e.getClass().getSimpleName() + ": " + e.getMessage());
            response = fail(HttpStatus.INTERNAL_SERVER_ERROR, ServiceResult.FAIL.name(), null);
        }

        // 4. 배치 로그 (저장 실패는 서버 로그로만 남고 응답에는 영향이 없다)
        batchLogService.insert(batchLog);
        return response;
    }

    // 검증 오류 문구: 행 번호가 있으면 앞에 붙인다 ("[2] PERNR is required")
    private static String validationMessage(FieldError error) {
        if (error == null) return "Invalid request";
        Matcher m = ROW_INDEX.matcher(error.getField());
        return (m.find() ? "[" + m.group(1) + "] " : "") + error.getDefaultMessage();
    }

    private static ResponseEntity<JsonResponse<Object>> fail(HttpStatus status, String message, Object data) {
        return ResponseEntity.status(status).body(new JsonResponse<>(false, message, data));
    }
}
