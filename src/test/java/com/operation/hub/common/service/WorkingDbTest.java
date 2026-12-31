package com.operation.hub.common.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import com.operation.hub.model.batch.WorkingOver;

/**
 * 근무시간 체크의 SQL 을 실제 로컬 DB 로 확인한다. -Dcatsdb.db-test=true 일 때만 돈다.
 * table.sql 의 DDL 로 같은 이름의 임시 테이블(이 연결에서만 보인다)을 만들어 쓰므로 실제 테이블과 데이터는 바뀌지 않는다.
 */
@SpringBootTest(properties = { "siemens.operation.maindb.yn=N", "siemens.operation.dispatch.yn=N", "siemens.operation.catsdb.yn=N", "siemens.operation.working-send.yn=N" })
@Transactional
@EnabledIfSystemProperty(named = "catsdb.db-test", matches = "true")
@DisplayName("근무시간 체크 (실제 DB, 임시 테이블)")
class WorkingDbTest {

    private static final List<String> TABLES = List.of("siemens_hr_data", "siemens_catsdb_stats");

    @Autowired private WorkingService service;
    @Autowired private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() throws Exception {
        String ddl = new ClassPathResource("table.sql").getContentAsString(StandardCharsets.UTF_8);
        for (String table : TABLES) {
            Matcher m = Pattern.compile("CREATE TABLE (?:IF NOT EXISTS )?" + table + " (\\(.*?\\n\\)[^;]*);", Pattern.DOTALL).matcher(ddl);
            assertThat(m.find()).as(table).isTrue();
            jdbcTemplate.execute("CREATE TEMPORARY TABLE " + table + " " + m.group(1));
        }
    }

    @AfterEach
    void tearDown() {
        TABLES.forEach(table -> jdbcTemplate.execute("DROP TEMPORARY TABLE IF EXISTS " + table));
    }

    @Test
    @DisplayName("주의 기준을 넘은 사람만, 먼저 맞는 기준 하나로 나온다")
    void findWorkingSendList() {
        // 1 ~ 4: 기준마다 한 명, 5: 딱 기준 시간, 6: 삭제된 사람, 7: 다른 주를 더해야 초과
        jdbcTemplate.update("insert into siemens_hr_data (idx, pernr, kor_name, email, discarded) values"
            + " (1, 'T1', '가', '1@x.com', 0), (2, 'T2', '나', null, 0), (3, 'T3', '다', '3@x.com', 0), (4, 'T4', '라', '4@x.com', 0),"
            + " (5, 'T5', '마', '5@x.com', 0), (6, 'T6', '바', '6@x.com', 1), (7, 'T7', '사', '7@x.com', 0)");
        jdbcTemplate.update("insert into siemens_catsdb_stats (workdate, hr_idx, bhour, ehour) values"
            + " ('20261219', 1, '30.00', '10.00'), ('20261225', 1, '8.01', '0.00'), ('20261219', 2, '38.00', '9.01'),"
            + " ('20261219', 3, '36.01', '9.00'), ('20261219', 4, '36.00', '6.01'), ('20261219', 5, '36.00', '6.00'), ('20261219', 6, '40.00', '20.00'),"
            + " ('20261218', 7, '8.00', '0.00'), ('20261219', 7, '32.00', '0.00'), ('20261226', 7, '8.00', '0.00')");

        List<WorkingOver> list = service.findWorkingSendList("20261219", "20261225");

        assertThat(list).extracting(v -> v.getPernr() + "/" + v.getStatus()).containsExactly("T1/W1", "T2/W2", "T3/EW1", "T4/EW2");
        assertThat(list.get(0).getHrIdx()).isEqualTo(1L);
        assertThat(list.get(0).getBhour()).isEqualByComparingTo("38.01");
        assertThat(list.get(0).getEhour()).isEqualByComparingTo("10");
    }

    @Test
    @DisplayName("한 주의 근무 + 연장이 52시간을 넘은 사람만 나온다")
    void findWeeklyOverList() {
        // 1: 초과, 2: 딱 52시간, 3: 삭제된 사람, 4: 메일 주소 없음, 5: 다른 주를 더해야 초과
        jdbcTemplate.update("insert into siemens_hr_data (idx, pernr, kor_name, email, team, region, main_modality, discarded) values"
            + " (1, 'T1', '가', '1@x.com', 'CSE', 'SG', 'CT', 0), (2, 'T2', '나', '2@x.com', 'CSE', 'SG', 'CT', 0),"
            + " (3, 'T3', '다', '3@x.com', 'CSE', 'SG', 'CT', 1), (4, 'T4', '라', null, 'CSE', 'SG', 'CT', 0), (5, 'T5', '마', '5@x.com', 'CSE', 'SG', 'CT', 0)");
        jdbcTemplate.update("insert into siemens_catsdb_stats (workdate, hr_idx, bhour, ehour) values"
            + " ('20261219', 1, '30.00', '12.01'), ('20261225', 1, '10.00', '0.00'), ('20261219', 2, '40.00', '12.00'),"
            + " ('20261219', 3, '40.00', '20.00'), ('20261219', 4, '40.00', '20.00'),"
            + " ('20261218', 5, '8.00', '0.00'), ('20261219', 5, '40.00', '10.00'), ('20261226', 5, '8.00', '0.00')");

        List<WorkingOver> list = service.findWeeklyOverList("20261219", "20261225");

        assertThat(list).hasSize(1);
        WorkingOver over = list.get(0);
        assertThat(over.getHrIdx()).isEqualTo(1L);
        assertThat(over.getPernr()).isEqualTo("T1");
        assertThat(over.getKorName()).isEqualTo("가");
        assertThat(over.getEmail()).isEqualTo("1@x.com");
        assertThat(over.getMainModality()).isEqualTo("CT");
        assertThat(over.getBhour()).isEqualByComparingTo("40");
        assertThat(over.getEhour()).isEqualByComparingTo("12.01");
    }
}
