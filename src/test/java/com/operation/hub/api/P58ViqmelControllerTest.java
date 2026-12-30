package com.operation.hub.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.operation.hub.common.mapper.BatchLogMapper;
import com.operation.hub.api.mapper.P58ViqmelMapper;
import com.operation.hub.model.batch.BatchLog;
import com.operation.hub.model.batch.P58Viqmel;

// 기존 노티 정보(P58 VIQMEL) 수신 API (P58ViqmelApiController): 보내는 쪽과 같은 요청(Basic 인증, CSRF 토큰 없음)으로 확인한다. DB 없이 돌도록 매퍼를 가짜로 바꾼다
@SpringBootTest(properties = { "siemens.p58-viqmel.api.username=p58-viqmel", "siemens.p58-viqmel.api.password=test-pass" })
@AutoConfigureMockMvc
@DisplayName("기존 노티 정보(P58 VIQMEL) 수신 API")
class P58ViqmelControllerTest {

    private static final String URL = "/api/p58-viqmel";
    private static final String ACCOUNT = "p58-viqmel:test-pass";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private P58ViqmelMapper p58ViqmelMapper;

    @MockitoBean
    private BatchLogMapper batchLogMapper;

    private static String row(String notificationNo) {
        return """
            { "QMNUM": "%s", "EQUNR": "000000001037558130", "SERIALNR": "000000000000012030", "QMTXT": "노티 내용", "AUSVN": "20261214" }
            """.formatted(notificationNo);
    }

    private static String body(String... rows) {
        return "{ \"list\": [" + String.join(",", rows) + "] }";
    }

    private static MockHttpServletRequestBuilder request(String credential, String body) {
        String encoded = Base64.getEncoder().encodeToString(credential.getBytes(StandardCharsets.UTF_8));
        return post(URL).contentType(MediaType.APPLICATION_JSON).header("Authorization", "Basic " + encoded).content(body);
    }

    private BatchLog savedBatchLog() {
        ArgumentCaptor<BatchLog> captor = ArgumentCaptor.forClass(BatchLog.class);
        verify(batchLogMapper).insert(captor.capture());
        return captor.getValue();
    }

    @Test
    @DisplayName("성공: 모두 지운 뒤 받은 목록을 넣고 배치 로그를 남긴다 (CSRF 토큰 없이)")
    @SuppressWarnings("unchecked")
    void insert() throws Exception {
        given(p58ViqmelMapper.deleteAll()).willReturn(5);
        given(p58ViqmelMapper.insert(anyList())).willAnswer(inv -> ((List<P58Viqmel>) inv.getArgument(0)).size());

        mockMvc.perform(request(ACCOUNT, body(row(" N1 "), row("N2"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result").value(true))
            .andExpect(jsonPath("$.message").value("SUCCESS"));

        ArgumentCaptor<List<P58Viqmel>> captor = ArgumentCaptor.forClass(List.class);
        InOrder order = inOrder(p58ViqmelMapper);
        order.verify(p58ViqmelMapper).deleteAll();
        order.verify(p58ViqmelMapper).insert(captor.capture());
        List<P58Viqmel> saved = captor.getValue();
        assertThat(saved).hasSize(2);
        assertThat(saved).extracting(P58Viqmel::getNotificationNo).containsExactly("N1", "N2");
        assertThat(saved.get(0).getEquipmentNo()).isEqualTo("1037558130");
        assertThat(saved.get(0).getSerialNo()).isEqualTo("12030");
        assertThat(saved.get(0).getDescription()).isEqualTo("노티 내용");
        assertThat(saved.get(0).getCreationDate()).isEqualTo("20261214");

        BatchLog log = savedBatchLog();
        assertThat(log.getBatchType()).isEqualTo("P58_VIQMEL");
        assertThat(log.getStatus()).isEqualTo("SUCCESS");
        assertThat(log.getResultSummary()).isEqualTo("수신: 2건, 삭제: 5건, 등록: 2건");
        assertThat(log.getCreatedBy()).isEqualTo("P58_VIQMEL");
    }

    @Test
    @DisplayName("정의하지 않은 항목이 더 와도 무시하고 정의한 컬럼만 받는다")
    @SuppressWarnings("unchecked")
    void ignoreUnknownColumns() throws Exception {
        String row = row("N1").replaceFirst("\\{", "{ \"EXTRA\": \"x\", \"EXTRA_OBJECT\": { \"a\": [1, 2] },");
        String body = "{ \"total\": 1, \"list\": [" + row + "] }";

        mockMvc.perform(request(ACCOUNT, body))
            .andExpect(status().isOk());

        ArgumentCaptor<List<P58Viqmel>> captor = ArgumentCaptor.forClass(List.class);
        verify(p58ViqmelMapper).insert(captor.capture());
        assertThat(captor.getValue()).hasSize(1);
        assertThat(captor.getValue().get(0).getSerialNo()).isEqualTo("12030");
    }

    @Test
    @DisplayName("500건씩 나눠 넣고 삭제는 한 번만 한다")
    void insertInChunks() throws Exception {
        String[] rows = IntStream.range(0, 501).mapToObj(i -> row("N" + i)).toArray(String[]::new);

        mockMvc.perform(request(ACCOUNT, body(rows)))
            .andExpect(status().isOk());

        verify(p58ViqmelMapper, times(1)).deleteAll();
        verify(p58ViqmelMapper, times(2)).insert(anyList());
    }

    @Test
    @DisplayName("인증 실패: 401, 지우지 않고 배치 로그도 남기지 않는다 (다른 API 의 계정으로도 안 된다)")
    void unauthorized() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body(row("N1"))))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.message").value("UNAUTHORIZED"));
        mockMvc.perform(request("p58-viqmel:wrong", body(row("N1"))))
            .andExpect(status().isUnauthorized());
        mockMvc.perform(request("snowflake:test-pass", body(row("N1"))))
            .andExpect(status().isUnauthorized());

        verify(p58ViqmelMapper, never()).deleteAll();
        verify(batchLogMapper, never()).insert(any());
    }

    @Test
    @DisplayName("빈 목록 / 필수값 누락 / 중복 키: 400, 기존 데이터를 지우지 않는다")
    void invalid() throws Exception {
        expectInvalid(body(), "Request body is empty");
        expectInvalid("{}", "Request body is empty");
        expectInvalid(body(row("N1"), "null"), "[1] Row is empty");
        expectInvalid(body(row("")), "[0] QMNUM is required");
        expectInvalid(body(row("N1"), row(" ")), "[1] QMNUM is required");
        expectInvalid(body(row("N1"), row("N1 ")), "[1] QMNUM is duplicated: N1");

        verify(p58ViqmelMapper, never()).deleteAll();
        verify(p58ViqmelMapper, never()).insert(any());
    }

    private void expectInvalid(String body, String text) throws Exception {
        mockMvc.perform(request(ACCOUNT, body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("BATCH_PARAM_INVALID"))
            .andExpect(jsonPath("$.data").value(text));
    }

    @Test
    @DisplayName("저장 중 DB 오류: 500 FAIL, 실패 로그를 남긴다")
    void dbError() throws Exception {
        given(p58ViqmelMapper.insert(anyList())).willThrow(new IllegalStateException("Data too long"));

        mockMvc.perform(request(ACCOUNT, body(row("N1"))))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.message").value("FAIL"));

        BatchLog log = savedBatchLog();
        assertThat(log.getStatus()).isEqualTo("FAIL");
        assertThat(log.getErrorMessage()).isEqualTo("IllegalStateException: Data too long");
    }
}
