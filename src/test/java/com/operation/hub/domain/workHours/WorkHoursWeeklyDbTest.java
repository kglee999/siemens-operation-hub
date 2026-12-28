package com.operation.hub.domain.workHours;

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

import com.operation.hub.domain.workHours.service.WorkHoursWeeklyService;
import com.operation.hub.model.WorkHoursWeekly;
import com.operation.hub.model.search.WorkHoursWeeklyCondition;

/**
 * CSE/Apps 업무현황의 SQL 을 실제 로컬 DB 로 확인한다. -Dcatsdb.db-test=true 일 때만 돈다.
 * table.sql 의 DDL 로 같은 이름의 임시 테이블(이 연결에서만 보인다)을 만들어 쓰므로 실제 테이블과 데이터는 바뀌지 않는다.
 */
@SpringBootTest(properties = { "siemens.operation.maindb.yn=N", "siemens.operation.dispatch.yn=N", "siemens.operation.catsdb.yn=N" })
@Transactional
@EnabledIfSystemProperty(named = "catsdb.db-test", matches = "true")
@DisplayName("CSE/Apps 업무현황 (실제 DB, 임시 테이블)")
class WorkHoursWeeklyDbTest {

    private static final List<String> TABLES = List.of("siemens_hr_data", "siemens_catsdb_stats");

    @Autowired private WorkHoursWeeklyService service;
    @Autowired private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() throws Exception {
        String ddl = new ClassPathResource("table.sql").getContentAsString(StandardCharsets.UTF_8);
        for (String table : TABLES) {
            Matcher m = Pattern.compile("CREATE TABLE IF NOT EXISTS " + table + " (\\(.*?\\) ENGINE=[^;]*);", Pattern.DOTALL).matcher(ddl);
            assertThat(m.find()).as(table).isTrue();
            jdbcTemplate.execute("CREATE TEMPORARY TABLE " + table + " " + m.group(1));
        }
        // 4: 삭제된 사람, 5: 한글 이름 없음, 6: 팀 없음 → 나오지 않는다. 3 은 근무시간이 없다
        jdbcTemplate.update("insert into siemens_hr_data (idx, pernr, kor_name, team, region, main_modality, discarded) values"
            + " (1, 'T1', '나', 'CSE', 'SG', 'CT', 0), (2, 'T2', '가', 'CSE', 'SG', 'D&A', 0), (3, 'T3', '다', 'APP', 'RE', 'CT', 0),"
            + " (4, 'T4', '라', 'CSE', 'SG', 'CT', 1), (5, 'T5', null, 'CSE', 'SG', 'CT', 0), (6, 'T6', '바', null, 'SG', 'CT', 0)");
        // 앞 주 금요일과 다음 주 토요일은 더하지 않는다
        jdbcTemplate.update("insert into siemens_catsdb_stats (workdate, hr_idx, whour, bhour, ehour, work, breaktime) values"
            + " ('20261218', 1, '5.00', '5.00', '0.00', '5.00', '1.00'), ('20261219', 1, '9.26', '8.00', '1.26', '9.26', '1.00'),"
            + " ('20261225', 1, '7.10', '7.10', '0.00', '7.10', '0.50'), ('20261226', 1, '3.00', '3.00', '0.00', '3.00', '1.00')");
    }

    @AfterEach
    void tearDown() {
        TABLES.forEach(table -> jdbcTemplate.execute("DROP TEMPORARY TABLE IF EXISTS " + table));
    }

    private List<String> find(String region, String mainModality) {
        WorkHoursWeeklyCondition search = new WorkHoursWeeklyCondition();
        search.setStartDate("20261219");
        search.setEndDate("20261225");
        search.setRegion(region);
        search.setMainModality(mainModality);
        return service.findAll(search).stream().map(WorkHoursWeeklyDbTest::text).toList();
    }

    private static String text(WorkHoursWeekly v) {
        return String.join("/", v.getTeam(), v.getKorName(), v.getWhour().toPlainString(), v.getBhour().toPlainString(), v.getEhour().toPlainString(), v.getBreaktime().toPlainString());
    }

    @Test
    @DisplayName("한 주만 더하고, 근무시간이 없는 사람은 0 으로 나오며 팀평균에 들어간다")
    void findAll() {
        assertThat(find(null, null)).containsExactly(
            "APP/다/0.00/0.00/0.00/0.00", "APP/팀평균/0.00/0.00/0.00/0.00",
            "CSE/가/0.00/0.00/0.00/0.00", "CSE/나/16.36/15.10/1.26/1.50", "CSE/팀평균/8.18/7.55/0.63/0.75");
        assertThat(find("RE", null)).hasSize(2);
        assertThat(find("", "D&A")).containsExactly("CSE/가/0.00/0.00/0.00/0.00", "CSE/팀평균/0.00/0.00/0.00/0.00");
    }
}
