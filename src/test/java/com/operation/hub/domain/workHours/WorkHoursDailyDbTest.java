package com.operation.hub.domain.workHours;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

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

import com.operation.hub.domain.workHours.service.WorkHoursDailyService;
import com.operation.hub.model.WorkHoursDaily;
import com.operation.hub.model.search.WorkHoursDailyCondition;

/**
 * CSE/Apps 일별현황의 SQL 을 실제 로컬 DB 로 확인한다. -Dcatsdb.db-test=true 일 때만 돈다.
 * table.sql 의 DDL 로 같은 이름의 임시 테이블(이 연결에서만 보인다)을 만들어 쓰므로 실제 테이블과 데이터는 바뀌지 않는다.
 */
@SpringBootTest(properties = { "siemens.operation.maindb.yn=N", "siemens.operation.dispatch.yn=N", "siemens.operation.catsdb.yn=N" })
@Transactional
@EnabledIfSystemProperty(named = "catsdb.db-test", matches = "true")
@DisplayName("CSE/Apps 일별현황 (실제 DB, 임시 테이블)")
class WorkHoursDailyDbTest {

    private static final List<String> TABLES = List.of("siemens_hr_data", "siemens_catsdb_stats");

    @Autowired private WorkHoursDailyService service;
    @Autowired private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() throws Exception {
        String ddl = new ClassPathResource("table.sql").getContentAsString(StandardCharsets.UTF_8);
        for (String table : TABLES) {
            Matcher m = Pattern.compile("CREATE TABLE (?:IF NOT EXISTS )?" + table + " (\\(.*?\\n\\)[^;]*);", Pattern.DOTALL).matcher(ddl);
            assertThat(m.find()).as(table).isTrue();
            jdbcTemplate.execute("CREATE TEMPORARY TABLE " + table + " " + m.group(1));
        }
        // 4: 삭제된 사람, 5: 한글 이름 없음 → 나오지 않는다. 3 은 근무시간이 없다
        jdbcTemplate.update("insert into siemens_hr_data (idx, pernr, name, kor_name, team, region, main_modality, discarded) values"
            + " (1, 'T2', 'Kim', '나', 'CSE', 'SG', 'CT', 0), (2, 'T1', 'Lee', '가', 'APP', 'SG', 'D&A', 0), (3, 'T3', 'Park', '다', 'CSE', 'RE', 'CT', 0),"
            + " (4, 'T4', 'Choi', '라', 'CSE', 'SG', 'CT', 1), (5, 'T5', 'Jung', null, 'CSE', 'SG', 'CT', 0)");
        // 기간(12/18 ~ 12/20) 밖의 12/17, 12/21 은 나오지 않는다
        jdbcTemplate.update("insert into siemens_catsdb_stats (workdate, hr_idx, whour, bhour, ehour) values"
            + " ('20261217', 1, '5.00', '5.00', '0.00'), ('20261218', 1, '9.26', '8.00', '1.26'), ('20261220', 1, '3.10', '0.00', '3.10'),"
            + " ('20261221', 1, '4.00', '4.00', '0.00'), ('20261219', 2, '7.5', '7.5', '0')");
    }

    @AfterEach
    void tearDown() {
        TABLES.forEach(table -> jdbcTemplate.execute("DROP TEMPORARY TABLE IF EXISTS " + table));
    }

    private List<String> find(String team, String region, String mainModality, String korName) {
        WorkHoursDailyCondition search = new WorkHoursDailyCondition();
        search.setFirstDate("2026-12-18");
        search.setLastDate("2026-12-20");
        search.setTeam(team);
        search.setRegion(region);
        search.setMainModality(mainModality);
        search.setKorName(korName);
        return service.findAll(search).list().stream().map(WorkHoursDailyDbTest::text).toList();
    }

    // "사번/이름 정상+연장 ..." (날짜 순서)
    private static String text(WorkHoursDaily.Person p) {
        return p.pernr() + "/" + p.korName() + p.hourList().stream().map(h -> " " + h.bhour().toPlainString() + "+" + h.ehour().toPlainString()).collect(Collectors.joining());
    }

    @Test
    @DisplayName("사번 순서로 모든 날짜가 나오고, 근무시간이 없는 날과 사람은 0")
    void findAll() {
        String t1 = "T1/가 0.00+0.00 7.50+0.00 0.00+0.00";
        String t2 = "T2/나 8.00+1.26 0.00+0.00 0.00+3.10";
        String t3 = "T3/다 0.00+0.00 0.00+0.00 0.00+0.00";

        assertThat(find(null, null, null, null)).containsExactly(t1, t2, t3);
        assertThat(find("CSE", "", "", "")).containsExactly(t2, t3);
        assertThat(find("", "SG", "", "")).containsExactly(t1, t2);
        assertThat(find("", "", "D&A", "")).containsExactly(t1);
        assertThat(find("", "", "", "나")).containsExactly(t2);
        assertThat(find("", "", "", "park")).containsExactly(t3);
        // 조건은 모두 맞아야 한다
        assertThat(find("CSE", "SG", "CT", "Kim")).containsExactly(t2);
        assertThat(find("APP", "RE", "", "")).isEmpty();
        assertThat(find("", "", "", "없는이름")).isEmpty();
        // 삭제된 사람과 한글 이름이 없는 사람은 이름으로 찾아도 나오지 않는다
        assertThat(find("", "", "", "Choi")).isEmpty();
        assertThat(find("", "", "", "Jung")).isEmpty();
    }

    @Test
    @DisplayName("달이 바뀌는 기간도 날짜 순서대로 나오고, 팀이나 근무시간 값이 없어도(null) 0 으로 나온다")
    void findAllOverMonth() {
        jdbcTemplate.update("insert into siemens_hr_data (idx, pernr, name, kor_name, team, discarded) values (6, 'T6', 'Han', '바', null, 0)");
        jdbcTemplate.update("insert into siemens_catsdb_stats (workdate, hr_idx, bhour, ehour) values"
            + " ('20261130', 6, '8.00', '0.00'), ('20261201', 6, null, null), ('20261202', 6, '7.00', '2.50')");

        WorkHoursDailyCondition search = new WorkHoursDailyCondition();
        search.setFirstDate("20261130");
        search.setLastDate("20261202");
        search.setKorName("바");
        WorkHoursDaily.ListResponse listResponse = service.findAll(search);

        assertThat(listResponse.dateList()).containsExactly("20261130", "20261201", "20261202");
        assertThat(listResponse.list()).extracting(WorkHoursDailyDbTest::text).containsExactly("T6/바 8.00+0.00 0.00+0.00 7.00+2.50");
    }
}
