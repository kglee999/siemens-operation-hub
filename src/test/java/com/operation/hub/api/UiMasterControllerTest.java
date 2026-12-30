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
import com.operation.hub.api.mapper.UiMasterMapper;
import com.operation.hub.model.batch.BatchLog;
import com.operation.hub.model.batch.UiMaster;

// RUH 관련 UI 정보 수신 API (UiMasterApiController): 보내는 쪽과 같은 요청(Basic 인증, CSRF 토큰 없음)으로 확인한다. DB 없이 돌도록 매퍼를 가짜로 바꾼다
@SpringBootTest(properties = { "siemens.ui-master.api.username=ui-master", "siemens.ui-master.api.password=test-pass" })
@AutoConfigureMockMvc
@DisplayName("RUH 관련 UI 정보 수신 API")
class UiMasterControllerTest {

    private static final String URL = "/api/ui-master";
    private static final String ACCOUNT = "ui-master:test-pass";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UiMasterMapper uiMasterMapper;

    @MockitoBean
    private BatchLogMapper batchLogMapper;

    private static String row(String uiNumber) {
        return row(uiNumber, "S1");
    }

    private static String row(String uiNumber, String serialNo) {
        return """
            { "UI Number / Project Info": "%s", "Serial Number": "%s", "CI Number": "1037558130",
              "Descr of UI/CI Status": "Open", "Notification": "400012345678", "Project Title": "UI 제목" }
            """.formatted(uiNumber, serialNo);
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
        given(uiMasterMapper.deleteAll()).willReturn(5);
        given(uiMasterMapper.insert(anyList())).willAnswer(inv -> ((List<UiMaster>) inv.getArgument(0)).size());

        mockMvc.perform(request(ACCOUNT, body(row(" N1 "), row("N1", "S2"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result").value(true))
            .andExpect(jsonPath("$.message").value("SUCCESS"));

        ArgumentCaptor<List<UiMaster>> captor = ArgumentCaptor.forClass(List.class);
        InOrder order = inOrder(uiMasterMapper);
        order.verify(uiMasterMapper).deleteAll();
        order.verify(uiMasterMapper).insert(captor.capture());
        List<UiMaster> saved = captor.getValue();
        assertThat(saved).hasSize(2);
        // UI Number 가 같아도 Serial Number 가 다르면 다른 행이다
        assertThat(saved).extracting(UiMaster::getUiNumber).containsExactly("N1", "N1");
        assertThat(saved).extracting(UiMaster::getSerialNo).containsExactly("S1", "S2");
        assertThat(saved.get(0).getEquipmentNo()).isEqualTo("1037558130");
        assertThat(saved.get(0).getUiStatus()).isEqualTo("Open");
        assertThat(saved.get(0).getNotificationNo()).isEqualTo("400012345678");
        assertThat(saved.get(0).getUiTitle()).isEqualTo("UI 제목");

        BatchLog log = savedBatchLog();
        assertThat(log.getBatchType()).isEqualTo("UI_MASTER");
        assertThat(log.getStatus()).isEqualTo("SUCCESS");
        assertThat(log.getResultSummary()).isEqualTo("수신: 2건, 삭제: 5건, 등록: 2건");
        assertThat(log.getCreatedBy()).isEqualTo("UI_MASTER");
    }

    @Test
    @DisplayName("정의하지 않은 항목이 더 와도 무시하고 정의한 컬럼만 받는다")
    @SuppressWarnings("unchecked")
    void ignoreUnknownColumns() throws Exception {
        String row = row("N1").replaceFirst("\\{", "{ \"EXTRA\": \"x\", \"EXTRA_OBJECT\": { \"a\": [1, 2] },");
        String body = "{ \"total\": 1, \"list\": [" + row + "] }";

        mockMvc.perform(request(ACCOUNT, body))
            .andExpect(status().isOk());

        ArgumentCaptor<List<UiMaster>> captor = ArgumentCaptor.forClass(List.class);
        verify(uiMasterMapper).insert(captor.capture());
        assertThat(captor.getValue()).hasSize(1);
        assertThat(captor.getValue().get(0).getSerialNo()).isEqualTo("S1");
    }

    @Test
    @DisplayName("500건씩 나눠 넣고 삭제는 한 번만 한다")
    void insertInChunks() throws Exception {
        String[] rows = IntStream.range(0, 501).mapToObj(i -> row("N" + i)).toArray(String[]::new);

        mockMvc.perform(request(ACCOUNT, body(rows)))
            .andExpect(status().isOk());

        verify(uiMasterMapper, times(1)).deleteAll();
        verify(uiMasterMapper, times(2)).insert(anyList());
    }

    @Test
    @DisplayName("인증 실패: 401, 지우지 않고 배치 로그도 남기지 않는다 (다른 API 의 계정으로도 안 된다)")
    void unauthorized() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body(row("N1"))))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.message").value("UNAUTHORIZED"));
        mockMvc.perform(request("ui-master:wrong", body(row("N1"))))
            .andExpect(status().isUnauthorized());
        mockMvc.perform(request("snowflake:test-pass", body(row("N1"))))
            .andExpect(status().isUnauthorized());

        verify(uiMasterMapper, never()).deleteAll();
        verify(batchLogMapper, never()).insert(any());
    }

    @Test
    @DisplayName("빈 목록 / 필수값 누락 / 중복 키: 400, 기존 데이터를 지우지 않는다")
    void invalid() throws Exception {
        expectInvalid(body(), "Request body is empty");
        expectInvalid("{}", "Request body is empty");
        expectInvalid(body(row("N1"), "null"), "[1] Row is empty");
        expectInvalid(body(row("")), "[0] UI Number / Project Info is required");
        expectInvalid(body(row("N1", "")), "[0] Serial Number is required");
        expectInvalid(body(row("N1"), row(" ")), "[1] UI Number / Project Info is required");
        expectInvalid(body(row("N1"), row("N1 ")), "[1] UI Number / Serial Number is duplicated: N1 / S1");

        verify(uiMasterMapper, never()).deleteAll();
        verify(uiMasterMapper, never()).insert(any());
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
        given(uiMasterMapper.insert(anyList())).willThrow(new IllegalStateException("Data too long"));

        mockMvc.perform(request(ACCOUNT, body(row("N1"))))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.message").value("FAIL"));

        BatchLog log = savedBatchLog();
        assertThat(log.getStatus()).isEqualTo("FAIL");
        assertThat(log.getErrorMessage()).isEqualTo("IllegalStateException: Data too long");
    }
}
