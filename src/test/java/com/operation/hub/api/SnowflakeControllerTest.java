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
import com.operation.hub.api.mapper.MainDbMapper;
import com.operation.hub.model.batch.MainDb;
import com.operation.hub.model.batch.BatchLog;

// Snowflake 장비 정보 수신 API (SnowflakeApiController): Snowflake 가 보내는 것과 같은 요청(Basic 인증, CSRF 토큰 없음)으로 확인한다.
// DB 없이 돌도록 매퍼를 가짜로 바꾸고, 저장은 매퍼에 넘어간 값으로 확인한다. 인증 계정은 테스트 값으로 바꾼다
@SpringBootTest(properties = { "siemens.snowflake.api.username=snowflake", "siemens.snowflake.api.password=test-pass" })
@AutoConfigureMockMvc
@DisplayName("Snowflake 장비 API")
class SnowflakeControllerTest {

    private static final String URL = "/api/snowflake/main-db";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MainDbMapper mainDbMapper;

    @MockitoBean
    private BatchJobMapper batchJobMapper;

    @MockitoBean
    private BatchLogMapper batchLogMapper;

    // 장비 한 건 (JSON 키는 Snowflake 표시명)
    private static String row(String equipmentNo, String serialNo) {
        return """
            { "Equipment No": "%s", "Equipment Name": "SOMATOM Force", "Serial No": "%s", "Material No": "10430000",
              "1st CSE": "홍길동", "BL": "D&A", "Maint Start Date": "20260101", "Warr Start Date": "20250101",
              "SRS Connection Level": "Level 1" }
            """.formatted(equipmentNo, serialNo);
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
    @DisplayName("성공: SOURCE 를 지우고 다시 넣은 뒤 반영 작업과 배치 로그를 남긴다 (CSRF 토큰 없이)")
    @SuppressWarnings("unchecked")
    void saveSuccess() throws Exception {
        given(mainDbMapper.deleteSourceAll()).willReturn(5);
        given(mainDbMapper.insertSource(anyList())).willAnswer(inv -> ((List<MainDb>) inv.getArgument(0)).size());

        mockMvc.perform(request(basic("snowflake:test-pass"), "{ \"list\": [" + row(" E001 ", "S1") + "," + row("E002", "S2") + "] }"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result").value(true))
            .andExpect(jsonPath("$.message").value("SUCCESS"));

        ArgumentCaptor<List<MainDb>> captor = ArgumentCaptor.forClass(List.class);
        verify(mainDbMapper).insertSource(captor.capture());
        List<MainDb> saved = captor.getValue();
        assertThat(saved).extracting(MainDb::getEquipmentNo).containsExactly("E001", "E002");
        assertThat(saved).extracting(MainDb::getCreatedBy).containsOnly("SNOWFLAKE");
        // 키와 컬럼의 짝은 CS Webtool 과 같다 ("Maint Start Date" → warr_start_date)
        assertThat(saved.get(0).getWarrStartDate()).isEqualTo("20260101");
        assertThat(saved.get(0).getMaintStartDate()).isEqualTo("20250101");
        assertThat(saved.get(0).getCse1()).isEqualTo("홍길동");
        assertThat(saved.get(0).getSrsConnectionLevel()).isEqualTo("Level 1");
        // 보낸 글자 그대로 저장한다
        assertThat(saved.get(0).getBl()).isEqualTo("D&A");

        verify(batchJobMapper).insert("SNOW_FLAKE", null, null, "SNOWFLAKE");
        BatchLog log = savedBatchLog();
        assertThat(log.getBatchType()).isEqualTo("MAIN_DB_SOURCE");
        assertThat(log.getStatus()).isEqualTo("SUCCESS");
        assertThat(log.getResultSummary()).isEqualTo("수신: 2건, 삭제: 5건, 등록: 2건");
        assertThat(log.getElapsedMs()).isNotNull();
    }

    @Test
    @DisplayName("인증 실패: 401, 아무것도 저장하지 않고 배치 로그도 남기지 않는다")
    void unauthorized() throws Exception {
        String body = "{ \"list\": [" + row("E001", "S1") + "] }";

        mockMvc.perform(request(null, body))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.result").value(false))
            .andExpect(jsonPath("$.message").value("UNAUTHORIZED"))
            .andExpect(jsonPath("$.data").value("Authorization is Null"));
        mockMvc.perform(request("Bearer abc", body))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.data").value("Authorization is Not Basic"));
        mockMvc.perform(request(basic("snowflake:wrong"), body))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.data").value("Authorization is Not Matched"));

        verify(mainDbMapper, never()).deleteSourceAll();
        verify(batchLogMapper, never()).insert(any());
    }

    @Test
    @DisplayName("필수값 누락: 400, 기존 SOURCE 를 지우지 않고 실패 로그를 남긴다")
    void requiredMissing() throws Exception {
        mockMvc.perform(request(basic("snowflake:test-pass"), "{ \"list\": [" + row("E001", "S1") + "," + row("E002", "") + "] }"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.result").value(false))
            .andExpect(jsonPath("$.message").value("BATCH_PARAM_INVALID"))
            .andExpect(jsonPath("$.data").value("[1] Serial No is required"));

        verify(mainDbMapper, never()).deleteSourceAll();
        verify(batchJobMapper, never()).insert(any(), any(), any(), any());
        BatchLog log = savedBatchLog();
        assertThat(log.getStatus()).isEqualTo("FAIL");
        assertThat(log.getErrorMessage()).isEqualTo("Parameter Error: [1] Serial No is required");
    }

    @Test
    @DisplayName("빈 목록 / 중복 장비: 400, 기존 SOURCE 를 지우지 않는다")
    void emptyOrDuplicated() throws Exception {
        mockMvc.perform(request(basic("snowflake:test-pass"), "{ \"list\": [] }"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.data").value("Request body is empty"));
        mockMvc.perform(request(basic("snowflake:test-pass"), "{ \"list\": [" + row("E001", "S1") + "," + row("E001 ", "S2") + "] }"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.data").value("[1] Equipment No is duplicated: E001"));

        verify(mainDbMapper, never()).deleteSourceAll();
    }

    @Test
    @DisplayName("Basic 값이 base64 가 아니거나 ':' 가 없으면 401 Authorization is Invalid")
    void invalidBasic() throws Exception {
        String body = "{ \"list\": [" + row("E001", "S1") + "] }";

        mockMvc.perform(request("Basic %%%", body))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.data").value("Authorization is Invalid"));
        mockMvc.perform(request(basic("snowflake"), body))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.data").value("Authorization is Invalid"));

        verify(mainDbMapper, never()).deleteSourceAll();
    }

    @Test
    @DisplayName("저장 중 DB 오류: 500 FAIL, 작업은 등록하지 않고 실패 로그를 남긴다")
    void dbError() throws Exception {
        given(mainDbMapper.deleteSourceAll()).willReturn(1);
        given(mainDbMapper.insertSource(anyList())).willThrow(new IllegalStateException("Data too long"));

        mockMvc.perform(request(basic("snowflake:test-pass"), "{ \"list\": [" + row("E001", "S1") + "] }"))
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
