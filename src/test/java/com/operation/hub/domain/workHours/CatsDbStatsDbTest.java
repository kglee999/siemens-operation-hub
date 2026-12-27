package com.operation.hub.domain.workHours;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.operation.hub.common.service.BatchJobService;
import com.operation.hub.common.service.BatchLogService;
import com.operation.hub.domain.workHours.service.CatsDbService;
import com.operation.hub.model.batch.BatchLog;
import com.operation.hub.model.batch.CatsDb;
import com.operation.hub.model.batch.CatsDbSaveRequest;
import com.operation.hub.scheduler.CatsDbScheduler;

/**
 * CATSDB 수신 → CatsDbScheduler.run → siemens_catsdb_stats 를 실제 로컬 DB 의 SQL 로 확인한다. -Dcatsdb.db-test=true 일 때만 돈다.
 * table.sql 의 DDL 로 같은 이름의 임시 테이블(이 연결에서만 보인다)을 만들어 쓰므로 실제 테이블과 데이터는 바뀌지 않는다.
 */
@SpringBootTest(properties = { "siemens.catsdb.api.username=catsdb", "siemens.catsdb.api.password=test-pass",
    "siemens.operation.maindb.yn=N", "siemens.operation.dispatch.yn=N", "siemens.operation.catsdb.yn=N" })
@AutoConfigureMockMvc
@Transactional
@EnabledIfSystemProperty(named = "catsdb.db-test", matches = "true")
@DisplayName("근무시간 계산 (실제 DB, 임시 테이블)")
class CatsDbStatsDbTest {

    private static final List<String> TABLES = List.of("siemens_hr_data", "siemens_catsdb", "siemens_catsdb_stats", "siemens_batch_job");

    @Autowired private MockMvc mockMvc;
    @Autowired private BatchJobService batchJobService;
    @Autowired private CatsDbService catsDbService;
    @Autowired private CatsDbScheduler scheduler;
    @Autowired private JdbcTemplate jdbcTemplate;
    @MockitoBean private BatchLogService batchLogService;

    private int counter;

    @BeforeEach
    void setUp() throws Exception {
        String ddl = new ClassPathResource("table.sql").getContentAsString(StandardCharsets.UTF_8);
        for (String table : TABLES) {
            Matcher m = Pattern.compile("CREATE TABLE IF NOT EXISTS " + table + " (\\(.*?\\) ENGINE=[^;]*);", Pattern.DOTALL).matcher(ddl);
            assertThat(m.find()).as(table).isTrue();
            jdbcTemplate.execute("CREATE TEMPORARY TABLE " + table + " " + m.group(1));
        }
        // T1 은 삭제된 옛 행이 있어도 재직 중인 행을 쓴다. T3 은 삭제된 행만 있다
        jdbcTemplate.update("insert into siemens_hr_data (idx, pernr, discarded) values (1, 'T1', 0), (2, 'T2', 0), (3, 'T3', 1), (4, 'T1', 1)");
        ReflectionTestUtils.setField(scheduler, "catsDbYn", "Y");
    }

    @AfterEach
    void tearDown() {
        ReflectionTestUtils.setField(scheduler, "catsDbYn", "N");
        TABLES.forEach(table -> jdbcTemplate.execute("DROP TEMPORARY TABLE IF EXISTS " + table));
    }

    private CatsDb row(String pernr, String workdate, String raufnr, String awart, String hours, String beguz, String enduz) {
        CatsDb row = new CatsDb();
        row.setCounter(String.valueOf(++counter));
        row.setPernr(pernr);
        row.setWorkdate(workdate);
        row.setRaufnr(raufnr);
        row.setAwart(awart);
        row.setCatshours(hours);
        row.setBeguz(beguz);
        row.setEnduz(enduz);
        return row;
    }

    private void receive(String start, String end, CatsDb... rows) {
        CatsDbSaveRequest param = new CatsDbSaveRequest();
        param.setStart(start);
        param.setEnd(end);
        param.setList(List.of(rows));
        catsDbService.insert(param, "CATSDB");
    }

    // 사람idx/날짜/총/원래/전날로/다음날에서/근무/연장
    private List<String> stats() {
        return jdbcTemplate.queryForList("select concat_ws('/', hr_idx, workdate, whour, wohour, wphour, wnhour, bhour, ehour)"
                + " from siemens_catsdb_stats order by hr_idx, workdate", String.class);
    }

    private BatchLog lastLog() {
        ArgumentCaptor<BatchLog> captor = ArgumentCaptor.forClass(BatchLog.class);
        verify(batchLogService, atLeastOnce()).insert(captor.capture());
        return captor.getValue();
    }

    @Test
    @DisplayName("하루 8시간 / 한 주 40시간을 넘으면 연장근무, 작업 완료와 배치 로그")
    void limits() {
        CatsDb[] rows = new CatsDb[8];
        for (int i = 0; i < 6; i++) rows[i] = row("T1", "2026121" + (2 + i), "N1", "800", i == 0 ? "10" : "7.5", "80000", "180000");
        rows[6] = row("T3", "20261214", null, "850", "1", "120000", "130000");
        rows[7] = row("X9", "20261214", null, "800", "1", "120000", "130000");
        receive("20261212", "20261218", rows);

        scheduler.run();

        assertThat(stats()).containsExactly(
            "1/20261212/10.00/10.00/0.00/0.00/8.00/2.00",
            "1/20261213/7.50/7.50/0.00/0.00/7.50/0.00",
            "1/20261214/7.50/7.50/0.00/0.00/7.50/0.00",
            "1/20261215/7.50/7.50/0.00/0.00/7.50/0.00",
            "1/20261216/7.50/7.50/0.00/0.00/7.50/0.00",
            "1/20261217/7.50/7.50/0.00/0.00/2.00/5.50",
            "3/20261214/0.00/0.00/0.00/0.00/0.00/0.00");
        assertThat(jdbcTemplate.queryForList("select breaktime from siemens_catsdb_stats where hr_idx = 3", String.class)).containsExactly("1.00");
        assertThat(lastLog().getBatchType()).isEqualTo("CATS_DB_STATS");
        assertThat(lastLog().getStatus()).isEqualTo("SUCCESS");
        assertThat(lastLog().getResultSummary()).isEqualTo("20261212 ~ 20261218: 7건");
        assertThat(jdbcTemplate.queryForObject("select processed from siemens_batch_job", String.class)).isEqualTo("1");
    }

    @Test
    @DisplayName("자정을 넘긴 작업은 시작한 날로 옮긴다: 휴식을 건너 이어지고, 귀가 뒤와 다른 Noti 는 옮기지 않는다")
    void midnight() {
        receive("20261212", "20261218",
            // T1: 14일 20시 ~ 자정, 15일 0시 ~ 2시(같은 Noti) + 휴식 + 귀가 1시간 → 14일. 귀가 뒤 4시 작업과 다른 Noti 는 15일
            row("T1", "20261214", "N1", "800", "4", "200000", "0"),
            row("T1", "20261215", "N1", "800", "2", "0", "20000"),
            row("T1", "20261215", null, "850", "0.5", "20000", "23000"),
            row("T1", "20261215", "N1", "422", "1", "23000", "33000"),
            row("T1", "20261215", "N1", "800", "0.5", "33000", "40000"),
            row("T1", "20261215", "N2", "800", "3", "90000", "120000"),
            // T2: 휴식으로 자정이 되면 앞 작업의 Noti 를 따른다
            row("T2", "20261216", "N5", "800", "3", "200000", "230000"),
            row("T2", "20261216", null, "850", "1", "230000", "0"),
            row("T2", "20261217", "N5", "800", "2", "0", "20000"),
            row("T2", "20261217", "N6", "800", "1", "0", "10000"));

        scheduler.run();

        assertThat(stats()).containsExactly(
            "1/20261214/7.00/4.00/0.00/3.00/7.00/0.00",
            "1/20261215/3.50/6.50/3.00/0.00/3.50/0.00",
            "2/20261216/5.00/3.00/0.00/2.00/5.00/0.00",
            "2/20261217/1.00/3.00/2.00/0.00/1.00/0.00");
    }

    @Test
    @DisplayName("기간이 걸친 모든 주를 다시 계산하고, 없어진 날의 이전 결과는 지운다. 금요일 밤 작업은 다음 주 토요일에서 빠진다")
    void recalc() {
        receive("20261212", "20261218",
            row("T1", "20261214", "N1", "800", "5", "90000", "140000"),
            row("T1", "20261218", "N1", "800", "4", "200000", "000000"));
        receive("20261218", "20261221",
            row("T1", "20261218", "N1", "800", "4", "200000", "000000"),
            row("T1", "20261219", "N1", "800", "2", "000000", "020000"));
        scheduler.run();
        assertThat(stats()).containsExactly(
            "1/20261214/5.00/5.00/0.00/0.00/5.00/0.00",
            "1/20261218/6.00/4.00/0.00/2.00/6.00/0.00",
            "1/20261219/0.00/2.00/2.00/0.00/0.00/0.00");
        assertThat(lastLog().getResultSummary()).isEqualTo("20261212 ~ 20261218: 2건, 20261219 ~ 20261225: 1건");

        receive("20261212", "20261218", row("T1", "20261215", "N1", "800", "5", "90000", "140000"));
        scheduler.run();
        assertThat(stats()).containsExactly(
            "1/20261215/5.00/5.00/0.00/0.00/5.00/0.00",
            "1/20261219/0.00/2.00/2.00/0.00/0.00/0.00");
        assertThat(jdbcTemplate.queryForObject("select count(*) from siemens_batch_job where processed = 0", Integer.class)).isZero();
    }

    @Test
    @DisplayName("API 수신 → 작업 등록 → 스케줄러 → 가공정보. 장비(SNOW_FLAKE) 작업은 건드리지 않고, 끈 서버에서는 돌지 않는다")
    void endToEnd() throws Exception {
        jdbcTemplate.update("insert into siemens_batch_job (type, processed) values ('SNOW_FLAKE', 0)");
        String auth = Base64.getEncoder().encodeToString("catsdb:test-pass".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(post("/api/cats-db").contentType(MediaType.APPLICATION_JSON).header("Authorization", "Basic " + auth).content("""
                { "start": "20261212", "end": "20261218", "list": [
                  { "COUNTER": "1", "PERNR": "T1", "WORKDATE": "20261214", "RAUFNR": "N1", "AWART": "800", "CATSHOURS": 9.255, "BEGUZ": "80000", "ENDUZ": "171500" },
                  { "COUNTER": "2", "PERNR": "T1", "WORKDATE": "20261214", "AWART": "850", "CATSHOURS": "1", "BEGUZ": "120000", "ENDUZ": "130000" },
                  { "COUNTER": "3", "PERNR": "T2", "WORKDATE": "20261215", "AWART": "803", "CATSHOURS": "", "BEGUZ": "90000", "ENDUZ": "90000" } ] }
                """))
            .andExpect(status().isOk()).andExpect(jsonPath("$.result").value(true));

        assertThat(batchJobService.findJobListByType("CATS_DB")).singleElement().satisfies(job -> {
            assertThat(job.getStartDate()).isEqualTo("20261212");
            assertThat(job.getEndDate()).isEqualTo("20261218");
        });
        assertThat(batchJobService.findJobListByType("SNOW_FLAKE")).singleElement().satisfies(job -> {
            assertThat(job.getIdx()).isNotNull();
            assertThat(job.getStartDate()).isNull();
        });

        ReflectionTestUtils.setField(scheduler, "catsDbYn", "N");
        scheduler.run();
        assertThat(stats()).isEmpty();

        ReflectionTestUtils.setField(scheduler, "catsDbYn", "Y");
        scheduler.run();
        assertThat(stats()).containsExactly("1/20261214/9.26/9.26/0.00/0.00/8.00/1.26", "2/20261215/0.00/0.00/0.00/0.00/0.00/0.00");
        assertThat(batchJobService.findJobListByType("CATS_DB")).isEmpty();
        assertThat(batchJobService.findJobListByType("SNOW_FLAKE")).hasSize(1);
    }

    @Test
    @DisplayName("시간이 null 인 행은 0 으로 계산하고, 같은 주의 다른 사람도 그대로 저장한다")
    void nullHours() {
        receive("20261212", "20261218",
            row("T1", "20261214", "N1", "800", null, "90000", "140000"),
            row("T2", "20261214", "N2", "800", "4", "200000", "0"),
            // 자정을 넘겨 이어진 작업의 시간이 null
            row("T2", "20261215", "N2", "800", null, "0", "20000"));

        scheduler.run();

        assertThat(lastLog().getStatus()).isEqualTo("SUCCESS");
        assertThat(stats()).containsExactly(
            "1/20261214/0.00/0.00/0.00/0.00/0.00/0.00",
            "2/20261214/4.00/4.00/0.00/0.00/4.00/0.00",
            "2/20261215/0.00/0.00/0.00/0.00/0.00/0.00");
        assertThat(jdbcTemplate.queryForObject("select processed from siemens_batch_job", String.class)).isEqualTo("1");
    }
}
