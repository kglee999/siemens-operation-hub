package com.operation.hub.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.operation.hub.common.mapper.BatchJobMapper;
import com.operation.hub.common.mapper.BatchLogMapper;
import com.operation.hub.model.batch.BatchLog;
import com.operation.hub.model.batch.CatsDb;
import com.operation.hub.domain.workHours.mapper.CatsDbMapper;

// RPA 52시간 CATSDB 수신 API (CatsDbApiController): RPA 가 보내는 것과 같은 요청(Basic 인증, CSRF 토큰 없음)으로 확인한다.
// DB 없이 돌도록 매퍼를 가짜로 바꾸고, 저장은 매퍼에 넘어간 값으로 확인한다. 인증 계정은 테스트 값으로 바꾼다
@SpringBootTest(properties = { "siemens.catsdb.api.username=catsdb", "siemens.catsdb.api.password=test-pass" })
@AutoConfigureMockMvc
@DisplayName("CATSDB 수신 API")
class CatsDbControllerTest {

    private static final String URL = "/api/cats-db";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CatsDbMapper catsDbMapper;

    @MockitoBean
    private BatchJobMapper batchJobMapper;

    @MockitoBean
    private BatchLogMapper batchLogMapper;

    // CATSDB 한 건 (JSON 키는 RPA 의 입력 파라미터 이름)
    private static String row(String counter, String pernr, String workdate) {
        return """
            { "COUNTER": "%s", "PERNR": "%s", "WORKDATE": "%s", "RAUFNR": "600005730595", "AWART": "800",
              "LAEDA": "20261215", "ERSDA": "20261214", "CATSHOURS": "1.5", "BEGUZ": "090000", "ENDUZ": "103000",
              "CreateType": "R", "CreateDate": "20261215161137", "UpdateDate": "20261215161137" }
            """.formatted(counter, pernr, workdate);
    }

    // 요청 본문. 기간은 목록의 작업날짜보다 넓게 보낸다
    private static String body(String startDate, String endDate, String... rows) {
        return "{ \"start\": \"" + startDate + "\", \"end\": \"" + endDate + "\", \"list\": [" + String.join(",", rows) + "] }";
    }

    private static MockHttpServletRequestBuilder request(String authorization, String body) {
        MockHttpServletRequestBuilder builder = post(URL).contentType(MediaType.APPLICATION_JSON).content(body);
        return authorization == null ? builder : builder.header("Authorization", authorization);
    }

    private static String basic(String credential) {
        return "Basic " + Base64.getEncoder().encodeToString(credential.getBytes(StandardCharsets.UTF_8));
    }

    private BatchLog savedBatchLog() {
        ArgumentCaptor<BatchLog> captor = ArgumentCaptor.forClass(BatchLog.class);
        verify(batchLogMapper).insert(captor.capture());
        return captor.getValue();
    }

    @Test
    @DisplayName("성공: 받은 기간을 지우고 다시 넣은 뒤 반영 작업과 배치 로그를 남긴다 (CSRF 토큰 없이)")
    @SuppressWarnings("unchecked")
    void saveSuccess() throws Exception {
        given(catsDbMapper.deleteByWorkdate(anyString(), anyString())).willReturn(5);
        given(catsDbMapper.deleteByCounter(anyList())).willReturn(1);
        given(catsDbMapper.insert(anyList(), anyString())).willAnswer(inv -> ((List<CatsDb>) inv.getArgument(0)).size());

        String body = body("20261212", "20261218", row(" 0000000002 ", "2025000", "20261216"), row("0000000001", "2025001", "20261214"));
        mockMvc.perform(request(basic("catsdb:test-pass"), body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result").value(true))
            .andExpect(jsonPath("$.message").value("SUCCESS"));

        // 지우는 기간은 목록의 작업날짜가 아니라 요청의 시작일 ~ 종료일
        verify(catsDbMapper).deleteByWorkdate("20261212", "20261218");

        ArgumentCaptor<List<String>> counterCaptor = ArgumentCaptor.forClass(List.class);
        verify(catsDbMapper).deleteByCounter(counterCaptor.capture());
        assertThat(counterCaptor.getValue()).containsExactlyInAnyOrder("0000000001", "0000000002");

        ArgumentCaptor<List<CatsDb>> captor = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<String> createdByCaptor = ArgumentCaptor.forClass(String.class);
        verify(catsDbMapper).insert(captor.capture(), createdByCaptor.capture());
        List<CatsDb> saved = captor.getValue();
        assertThat(saved).extracting(CatsDb::getCounter).containsExactly("0000000002", "0000000001");
        assertThat(createdByCaptor.getValue()).isEqualTo("CATSDB");
        assertThat(saved.get(0).getPernr()).isEqualTo("2025000");
        assertThat(saved.get(0).getRaufnr()).isEqualTo("600005730595");
        assertThat(saved.get(0).getAwart()).isEqualTo("800");
        assertThat(saved.get(0).getCatshours()).isEqualTo("1.5");
        assertThat(saved.get(0).getBeguz()).isEqualTo("090000");
        assertThat(saved.get(0).getEnduz()).isEqualTo("103000");

        verify(batchJobMapper).insert("CATS_DB", "20261212", "20261218", "CATSDB");
        BatchLog log = savedBatchLog();
        assertThat(log.getBatchType()).isEqualTo("CATS_DB");
        assertThat(log.getStatus()).isEqualTo("SUCCESS");
        assertThat(log.getResultSummary()).isEqualTo("수신: 2건 (20261212 ~ 20261218), 삭제: 6건, 등록: 2건");
        assertThat(log.getElapsedMs()).isNotNull();
    }

    @Test
    @DisplayName("원천 값 그대로 저장: Notification 번호가 없으면 null, 0시대 시각은 앞의 0 이 빠진 값(0, 1500)")
    @SuppressWarnings("unchecked")
    void rawValues() throws Exception {
        String row = """
            { "COUNTER": "12592587", "PERNR": "2025000", "WORKDATE": "20261214", "RAUFNR": null, "AWART": "850",
              "LAEDA": "20261215", "ERSDA": "20261215", "CATSHOURS": "0.25", "BEGUZ": "0", "ENDUZ": "1500" }
            """;

        mockMvc.perform(request(basic("catsdb:test-pass"), body("20261212", "20261218", row)))
            .andExpect(status().isOk());

        ArgumentCaptor<List<CatsDb>> captor = ArgumentCaptor.forClass(List.class);
        verify(catsDbMapper).insert(captor.capture(), anyString());
        CatsDb saved = captor.getValue().get(0);
        assertThat(saved.getRaufnr()).isNull();
        assertThat(saved.getCatshours()).isEqualTo("0.25");
        assertThat(saved.getBeguz()).isEqualTo("0");
        assertThat(saved.getEnduz()).isEqualTo("1500");
    }

    @Test
    @DisplayName("인증 실패: 401, 아무것도 저장하지 않고 배치 로그도 남기지 않는다 (Snowflake 계정으로도 안 된다)")
    void unauthorized() throws Exception {
        String body = body("20261212", "20261218", row("1", "2025000", "20261214"));

        mockMvc.perform(request(null, body))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.result").value(false))
            .andExpect(jsonPath("$.message").value("UNAUTHORIZED"))
            .andExpect(jsonPath("$.data").value("Authorization is Null"));
        mockMvc.perform(request("Bearer abc", body))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.data").value("Authorization is Not Basic"));
        mockMvc.perform(request(basic("catsdb:wrong"), body))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.data").value("Authorization is Not Matched"));
        mockMvc.perform(request(basic("snowflake:test-pass"), body))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.data").value("Authorization is Not Matched"));
        mockMvc.perform(request("Basic %%%", body))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.data").value("Authorization is Invalid"));

        verify(catsDbMapper, never()).deleteByWorkdate(any(), any());
        verify(batchLogMapper, never()).insert(any());
    }

    @Test
    @DisplayName("필수값 누락: 400, 기존 데이터를 지우지 않고 실패 로그를 남긴다")
    void requiredMissing() throws Exception {
        String body = body("20261212", "20261218", row("1", "2025000", "20261214"), row("2", "", "20261214"));

        mockMvc.perform(request(basic("catsdb:test-pass"), body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.result").value(false))
            .andExpect(jsonPath("$.message").value("BATCH_PARAM_INVALID"))
            .andExpect(jsonPath("$.data").value("[1] PERNR is required"));

        verify(catsDbMapper, never()).deleteByWorkdate(any(), any());
        verify(batchJobMapper, never()).insert(any(), any(), any(), any());
        BatchLog log = savedBatchLog();
        assertThat(log.getStatus()).isEqualTo("FAIL");
        assertThat(log.getErrorMessage()).isEqualTo("Parameter Error: [1] PERNR is required");
    }

    @Test
    @DisplayName("빈 목록 / 잘못된 작업날짜 / 중복 고유번호: 400, 기존 데이터를 지우지 않는다")
    void emptyOrInvalid() throws Exception {
        mockMvc.perform(request(basic("catsdb:test-pass"), body("20261212", "20261218")))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.data").value("Request body is empty"));
        mockMvc.perform(request(basic("catsdb:test-pass"), body("20261212", "20261218", row("1", "2025000", "20261214"), row("2", "2025000", "2026121"))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.data").value("[1] WORKDATE is invalid: 2026121"));
        mockMvc.perform(request(basic("catsdb:test-pass"), body("20261212", "20261218", row("1", "2025000", "20261214"), row("1 ", "2025001", "20261215"))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.data").value("[1] COUNTER is duplicated: 1"));
        // 본문이 아예 없는 요청
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).header("Authorization", basic("catsdb:test-pass")))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.data").value("Request body is empty"));

        verify(catsDbMapper, never()).deleteByWorkdate(any(), any());
        verify(catsDbMapper, never()).insert(any(), any());
    }

    private void expectInvalid(String body, String text) throws Exception {
        mockMvc.perform(request(basic("catsdb:test-pass"), body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("BATCH_PARAM_INVALID"))
            .andExpect(jsonPath("$.data").value(text));
    }

    @Test
    @DisplayName("기간 누락 / 잘못된 날짜 / 순서 / 최대 2개월 / 기간 밖 작업날짜: 400, 기존 데이터를 지우지 않는다")
    void invalidPeriod() throws Exception {
        String row = row("1", "2025000", "20261214");

        expectInvalid("{ \"end\": \"20261218\", \"list\": [" + row + "] }", "start is required");
        expectInvalid("{ \"start\": \"20261212\", \"list\": [" + row + "] }", "end is required");
        expectInvalid(body("20261131", "20261218", row), "start is invalid: 20261131");
        expectInvalid(body("20261212", "2026-12-18", row), "end is invalid: 2026-12-18");
        expectInvalid(body("20261218", "20261212", row), "start is after end: 20261218 ~ 20261212");
        expectInvalid(body("20261027", "20261227", row), "Period is too long (max 2 months): 20261027 ~ 20261227");
        expectInvalid(body("20261215", "20261218", row), "[0] WORKDATE is out of period: 20261214 (20261215 ~ 20261218)");
        expectInvalid(body("20261207", "20261213", row), "[0] WORKDATE is out of period: 20261214 (20261207 ~ 20261213)");

        verify(catsDbMapper, never()).deleteByWorkdate(any(), any());
        verify(catsDbMapper, never()).insert(any(), any());
        verify(batchJobMapper, never()).insert(any(), any(), any(), any());
    }

    @Test
    @DisplayName("기간 경계: 하루, 2개월은 받는다")
    void periodBoundary() throws Exception {
        mockMvc.perform(request(basic("catsdb:test-pass"), body("20261214", "20261214", row("1", "2025000", "20261214"))))
            .andExpect(status().isOk());
        mockMvc.perform(request(basic("catsdb:test-pass"), body("20261027", "20261226", row("1", "2025000", "20261226"))))
            .andExpect(status().isOk());

        verify(catsDbMapper).deleteByWorkdate("20261214", "20261214");
        verify(catsDbMapper).deleteByWorkdate("20261027", "20261226");
    }

    @Test
    @DisplayName("저장 중 DB 오류: 500 FAIL, 작업은 등록하지 않고 실패 로그를 남긴다")
    void dbError() throws Exception {
        given(catsDbMapper.deleteByWorkdate(anyString(), anyString())).willReturn(1);
        given(catsDbMapper.insert(anyList(), anyString())).willThrow(new IllegalStateException("Data too long"));

        mockMvc.perform(request(basic("catsdb:test-pass"), body("20261212", "20261218", row("1", "2025000", "20261214"))))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.result").value(false))
            .andExpect(jsonPath("$.message").value("FAIL"));

        verify(batchJobMapper, never()).insert(any(), any(), any(), any());
        BatchLog log = savedBatchLog();
        assertThat(log.getStatus()).isEqualTo("FAIL");
        assertThat(log.getResultSummary()).isEqualTo("수신: 1건");
        assertThat(log.getErrorMessage()).isEqualTo("IllegalStateException: Data too long");
    }
}
