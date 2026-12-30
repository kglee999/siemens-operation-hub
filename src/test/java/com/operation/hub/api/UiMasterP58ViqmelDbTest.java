package com.operation.hub.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.operation.hub.common.service.BatchLogService;
import com.operation.hub.model.batch.BatchLog;

/**
 * UI 정보 / 기존 노티 수신을 API 요청부터 실제 로컬 DB 저장까지 확인한다. -Dmaindb.db-test=true 일 때만 돈다.
 * table.sql 의 DDL 로 같은 이름의 임시 테이블을 만들어 쓰므로 실제 테이블과 데이터는 바뀌지 않는다.
 * 임시 테이블은 만든 연결에서만 보이므로 연결을 하나로 고정하고, 요청을 보내기 전마다 임시 테이블인지 확인한다.
 * 롤백을 확인하려고 테스트에는 @Transactional 을 붙이지 않는다. 배치 로그는 실제 테이블에 남지 않게 가짜로 바꾼다.
 */
@SpringBootTest(properties = {
    "siemens.operation.maindb.yn=N", "siemens.operation.dispatch.yn=N", "siemens.operation.catsdb.yn=N",
    "spring.datasource.hikari.maximum-pool-size=1", "spring.datasource.hikari.minimum-idle=1",
    "spring.datasource.hikari.max-lifetime=0", "spring.datasource.hikari.idle-timeout=0" })
@AutoConfigureMockMvc
@EnabledIfSystemProperty(named = "maindb.db-test", matches = "true")
@DisplayName("UI 정보 / 기존 노티 수신 (실제 DB, 임시 테이블)")
class UiMasterP58ViqmelDbTest {

    // 두 API 의 다른 점: 주소와 설정 이름, 테이블, 키 / 긴 문자 컬럼, 한 행의 JSON
    enum Api {
        UI_MASTER("ui-master", "siemens_ui_master", "ui_number", "ui_title",
            "{ \"UI Number / Project Info\": \"%s\", \"Serial Number\": \"S1\", \"Project Title\": \"%s\" }"),
        P58_VIQMEL("p58-viqmel", "siemens_p58_viqmel", "notification_no", "description",
            "{ \"QMNUM\": \"%s\", \"SERIALNR\": \"S1\", \"QMTXT\": \"%s\" }");

        final String name;
        final String table;
        final String keyColumn;
        final String textColumn;
        final String json;

        Api(String name, String table, String keyColumn, String textColumn, String json) {
            this.name = name;
            this.table = table;
            this.keyColumn = keyColumn;
            this.textColumn = textColumn;
            this.json = json;
        }

        String row(String key, String text) {
            return json.formatted(key, text);
        }
    }

    @Autowired private MockMvc mockMvc;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private Environment environment;
    @MockitoBean private BatchLogService batchLogService;

    @BeforeEach
    void setUp() throws Exception {
        String ddl = new ClassPathResource("table.sql").getContentAsString(StandardCharsets.UTF_8);
        for (Api api : Api.values()) {
            Matcher m = Pattern.compile("CREATE TABLE (?:IF NOT EXISTS )?" + api.table + " (\\(.*?\\n\\)[^;]*);", Pattern.DOTALL).matcher(ddl);
            assertThat(m.find()).isTrue();
            jdbcTemplate.execute("CREATE TEMPORARY TABLE " + api.table + " " + m.group(1));
        }
    }

    @AfterEach
    void tearDown() {
        for (Api api : Api.values()) {
            jdbcTemplate.execute("DROP TEMPORARY TABLE IF EXISTS " + api.table);
        }
    }

    // application.yml 에 설정된 계정 (ENC 값을 복호화한 것)
    private String account(Api api) {
        String prefix = "siemens." + api.name + ".api.";
        return environment.getProperty(prefix + "username") + ":" + environment.getProperty(prefix + "password");
    }

    private ResultActions send(Api api, String account, List<String> rows) throws Exception {
        // 실제 테이블이면 여기서 멈춘다 (전체 삭제가 실제 데이터에 닿지 않게)
        String create = jdbcTemplate.queryForObject("show create table " + api.table, (rs, i) -> rs.getString(2));
        assertThat(create).startsWith("CREATE TEMPORARY TABLE");

        String encoded = Base64.getEncoder().encodeToString(account.getBytes(StandardCharsets.UTF_8));
        return mockMvc.perform(post("/api/" + api.name).contentType(MediaType.APPLICATION_JSON)
            .header("Authorization", "Basic " + encoded)
            .content("{ \"list\": [" + String.join(",", rows) + "] }"));
    }

    private void send(Api api, int expectedStatus, String... rows) throws Exception {
        send(api, account(api), List.of(rows)).andExpect(status().is(expectedStatus));
    }

    private List<String> keys(Api api) {
        return jdbcTemplate.queryForList("select " + api.keyColumn + " from " + api.table + " order by 1", String.class);
    }

    private String text(Api api, String key) {
        return jdbcTemplate.queryForObject("select " + api.textColumn + " from " + api.table + " where " + api.keyColumn + " = ?", String.class, key);
    }

    private BatchLog lastBatchLog() {
        ArgumentCaptor<BatchLog> captor = ArgumentCaptor.forClass(BatchLog.class);
        verify(batchLogService, atLeastOnce()).insert(captor.capture());
        return captor.getValue();
    }

    @ParameterizedTest
    @EnumSource(Api.class)
    @DisplayName("다시 받으면 앞의 데이터는 모두 지워지고 받은 목록만 남는다 (501건 → 2건)")
    void replaceAll(Api api) throws Exception {
        String[] first = IntStream.range(0, 501).mapToObj(i -> api.row("N" + i, "제목")).toArray(String[]::new);
        send(api, 200, first);
        assertThat(keys(api)).hasSize(501);
        assertThat(lastBatchLog().getResultSummary()).isEqualTo("수신: 501건, 삭제: 0건, 등록: 501건");

        send(api, 200, api.row("N1", "바뀐 제목"), api.row("NEW", "새 제목"));
        assertThat(keys(api)).containsExactly("N1", "NEW");
        assertThat(text(api, "N1")).isEqualTo("바뀐 제목");
        assertThat(lastBatchLog().getBatchType()).isEqualTo(api.name());
        assertThat(lastBatchLog().getResultSummary()).isEqualTo("수신: 2건, 삭제: 501건, 등록: 2건");
    }

    @ParameterizedTest
    @EnumSource(Api.class)
    @DisplayName("둘째 묶음에서 DB 오류가 나면(길이 초과) 삭제와 첫 묶음까지 롤백되어 기존 데이터가 남는다")
    void rollback(Api api) throws Exception {
        send(api, 200, api.row("OLD", "기존"));

        List<String> rows = new ArrayList<>(IntStream.range(0, 500).mapToObj(i -> api.row("N" + i, "제목")).toList());
        rows.add(api.row("LONG", "가".repeat(501)));
        send(api, account(api), rows).andExpect(status().isInternalServerError()).andExpect(jsonPath("$.message").value("FAIL"));

        assertThat(keys(api)).containsExactly("OLD");
        assertThat(lastBatchLog().getStatus()).isEqualTo("FAIL");
    }

    @ParameterizedTest
    @EnumSource(Api.class)
    @DisplayName("DB 가 같은 키로 보는 값(대소문자만 다름)이 오면 500 이고 기존 데이터가 남는다")
    void duplicatedInDb(Api api) throws Exception {
        send(api, 200, api.row("OLD", "기존"));
        send(api, 500, api.row("abc", "1"), api.row("ABC", "2"));
        assertThat(keys(api)).containsExactly("OLD");
    }

    @ParameterizedTest
    @EnumSource(Api.class)
    @DisplayName("400 (빈 목록 / 키 누락 / 키 중복) 이면 기존 데이터가 남는다")
    void invalidKeepsData(Api api) throws Exception {
        send(api, 200, api.row("OLD", "기존"));
        send(api, 400);
        send(api, 400, api.row("N1", "1"), api.row("", "2"));
        send(api, 400, api.row("N1", "1"), api.row("N1", "2"));
        assertThat(keys(api)).containsExactly("OLD");
    }

    @ParameterizedTest
    @EnumSource(Api.class)
    @DisplayName("최대 길이(500자)의 한글과 특수문자는 받은 그대로 저장된다")
    void rawText(Api api) throws Exception {
        String special = "<b>A & B</b> 'x' #{y} 😀";
        send(api, 200, api.row("N1", "가".repeat(500)), api.row("N2", special));
        assertThat(text(api, "N1")).isEqualTo("가".repeat(500));
        assertThat(text(api, "N2")).isEqualTo(special);
    }

    @ParameterizedTest
    @EnumSource(Api.class)
    @DisplayName("설정(application.yml)의 자기 계정으로만 된다: 다른 API 의 계정은 401 이고 기존 데이터가 남는다")
    void separateAccounts(Api api) throws Exception {
        Api other = api == Api.UI_MASTER ? Api.P58_VIQMEL : Api.UI_MASTER;
        send(api, account(other), List.of(api.row("N1", "1"))).andExpect(status().isUnauthorized());
        assertThat(keys(api)).isEmpty();
        verify(batchLogService, never()).insert(any());

        send(api, 200, api.row("N1", "1"));
        assertThat(keys(api)).containsExactly("N1");
    }

    @Test
    @DisplayName("UI 정보: 모든 컬럼이 제 자리에 저장되고, 안 온 값은 null, 정의하지 않은 항목은 무시, 숫자도 받는다")
    void uiMasterColumns() throws Exception {
        send(Api.UI_MASTER, 200, """
            { "UI Number / Project Info": "U1", "Serial Number": 12345, "CI Number": "1037558130", "Descr of UI/CI Status": "Open",
              "Notification": 400012345678, "Project Title": "UI 제목", "Country": "KR" }
            """, "{ \"UI Number / Project Info\": \"U2\", \"Serial Number\": \"S2\" }");

        Map<String, Object> saved = jdbcTemplate.queryForMap("select * from siemens_ui_master where ui_number = 'U1'");
        assertThat(saved).containsEntry("serial_no", "12345").containsEntry("equipment_no", "1037558130").containsEntry("ui_status", "Open")
            .containsEntry("notification_no", "400012345678").containsEntry("ui_title", "UI 제목");
        Map<String, Object> empty = jdbcTemplate.queryForMap("select * from siemens_ui_master where ui_number = 'U2'");
        assertThat(empty).containsEntry("equipment_no", null).containsEntry("ui_status", null).containsEntry("notification_no", null).containsEntry("ui_title", null);
    }

    @Test
    @DisplayName("기존 노티: 모든 컬럼이 제 자리에 저장되고, 안 온 값은 null, 정의하지 않은 항목은 무시, 숫자도 받는다")
    void p58ViqmelColumns() throws Exception {
        send(Api.P58_VIQMEL, 200, """
            { "QMNUM": 400012345678, "EQUNR": "000000001037558130", "SERIALNR": "000000000000012030", "QMTXT": "노티 내용", "AUSVN": 20261214, "QMART": "Z1" }
            """, "{ \"QMNUM\": \"N2\" }");

        Map<String, Object> saved = jdbcTemplate.queryForMap("select * from siemens_p58_viqmel where notification_no = '400012345678'");
        assertThat(saved).containsEntry("equipment_no", "1037558130").containsEntry("serial_no", "12030")
            .containsEntry("description", "노티 내용").containsEntry("creation_date", "20261214");
        Map<String, Object> empty = jdbcTemplate.queryForMap("select * from siemens_p58_viqmel where notification_no = 'N2'");
        assertThat(empty).containsEntry("equipment_no", null).containsEntry("serial_no", null).containsEntry("description", null).containsEntry("creation_date", null);
    }
}
