package com.operation.hub.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.operation.hub.common.service.BatchLogService;

/**
 * CATSDB 수신을 실제 로컬 DB 로 돌려 본다: POST /api/cats-db → siemens_catsdb 기간 교체 → siemens_batch_job 등록.
 * DB 가 필요하므로 평소 ./mvnw test 에서는 건너뛰고, -Dcatsdb.db-test=true 일 때만 돈다.
 * 실제 데이터와 겹치지 않게 1999년 날짜와 ZZ 고유번호를 쓰고, 테스트 트랜잭션이 끝나면 롤백된다.
 * 배치 로그는 REQUIRES_NEW 라 롤백되지 않으므로 가짜로 바꾸고, 스케줄러는 끈다.
 */
@SpringBootTest(properties = {
    "siemens.catsdb.api.username=catsdb", "siemens.catsdb.api.password=test-pass",
    "siemens.operation.maindb.yn=N", "siemens.operation.dispatch.yn=N", "siemens.operation.catsdb.yn=N" })
@AutoConfigureMockMvc
@Transactional
@EnabledIfSystemProperty(named = "catsdb.db-test", matches = "true")
@DisplayName("CATSDB 수신 (실제 DB)")
class CatsDbDbTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private JdbcTemplate jdbcTemplate;
    @MockitoBean private BatchLogService batchLogService;

    private static String row(int no, String workdate, String catshours) {
        return """
            { "COUNTER": "ZZ%08d", "PERNR": "ZZ1", "WORKDATE": "%s", "RAUFNR": "400012345", "AWART": "800",
              "LAEDA": "19990110", "ERSDA": "19990110", "CATSHOURS": "%s", "BEGUZ": "090000", "ENDUZ": "103000" }
            """.formatted(no, workdate, catshours);
    }

    private void send(int expectedStatus, String startDate, String endDate, List<String> rows) throws Exception {
        String auth = Base64.getEncoder().encodeToString("catsdb:test-pass".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(post("/api/cats-db").contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Basic " + auth)
                .content("{ \"start\": \"" + startDate + "\", \"end\": \"" + endDate + "\", \"list\": [" + String.join(",", rows) + "] }"))
            .andExpect(status().is(expectedStatus));
    }

    private int count(String where) {
        return jdbcTemplate.queryForObject("select count(*) from " + where, Integer.class);
    }

    private int jobCount() {
        return count("siemens_batch_job where type = 'CATS_DB' and processed = 0");
    }

    @Test
    @DisplayName("500건이 넘는 목록을 나눠 저장하고, 다시 받으면 받은 기간만 바뀐다")
    void replacePeriod() throws Exception {
        int others = count("siemens_catsdb where counter not like 'ZZ%'");
        int jobs = jobCount();

        // 1차: 1/2 ~ 1/8 에 1,200건 + 기간 밖 확인용 1/20 두 건
        List<String> first = IntStream.rangeClosed(1, 1200)
            .mapToObj(i -> row(i, "1999010" + (2 + i % 7), "1.5")).collect(Collectors.toList());
        send(200, "19990102", "19990108", first);
        send(200, "19990120", "19990120", List.of(row(2001, "19990120", "2"), row(2002, "19990120", "3")));

        assertThat(count("siemens_catsdb where counter like 'ZZ%'")).isEqualTo(1202);
        assertThat(jobCount()).isEqualTo(jobs + 2);
        assertThat(jdbcTemplate.queryForList(
            "select concat(start_date, '~', end_date) from siemens_batch_job where type = 'CATS_DB' order by idx desc limit 2", String.class))
            .containsExactly("19990120~19990120", "19990102~19990108");
        Map<String, Object> saved = jdbcTemplate.queryForMap("select * from siemens_catsdb where counter = 'ZZ00000001'");
        assertThat(saved).containsEntry("pernr", "ZZ1").containsEntry("workdate", "19990103").containsEntry("raufnr", "400012345")
            .containsEntry("awart", "800").containsEntry("laeda", "19990110").containsEntry("ersda", "19990110")
            .containsEntry("catshours", "1.5").containsEntry("beguz", "090000").containsEntry("enduz", "103000")
            .containsEntry("created_by", "CATSDB");
        assertThat(saved.get("created_at")).isNotNull();

        // 2차: 같은 주를 3건으로 다시 받는다. 2001 은 작업날짜가 1/20 → 1/7 로 바뀐 건. 목록에 없는 마지막 날(1/8)의 기존 행도 지워진다
        send(200, "19990102", "19990108", List.of(row(1, "19990102", "4"), row(3000, "19990105", "5"), row(2001, "19990107", "6")));

        assertThat(jdbcTemplate.queryForList(
            "select concat(counter, '/', workdate, '/', catshours) from siemens_catsdb where counter like 'ZZ%' order by counter", String.class))
            .containsExactly("ZZ00000001/19990102/4", "ZZ00002001/19990107/6", "ZZ00002002/19990120/3", "ZZ00003000/19990105/5");
        assertThat(jobCount()).isEqualTo(jobs + 3);
        assertThat(count("siemens_catsdb where counter not like 'ZZ%'")).isEqualTo(others);
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    @DisplayName("둘째 묶음에서 DB 오류가 나면 첫 묶음과 작업 등록까지 모두 롤백된다")
    void rollback() throws Exception {
        int jobs = jobCount();
        try {
            List<String> rows = IntStream.rangeClosed(1, 501)
                .mapToObj(i -> row(i, "19990102", i == 501 ? "9".repeat(21) : "1")).collect(Collectors.toList());
            send(500, "19990102", "19990102", rows);

            assertThat(count("siemens_catsdb where counter like 'ZZ%'")).isZero();
            assertThat(jobCount()).isEqualTo(jobs);
        } finally {
            // 롤백이 안 된 경우에만 남는 테스트 행 정리
            jdbcTemplate.update("delete from siemens_catsdb where counter like 'ZZ%' and pernr = 'ZZ1' and workdate like '1999%'");
        }
    }
}
