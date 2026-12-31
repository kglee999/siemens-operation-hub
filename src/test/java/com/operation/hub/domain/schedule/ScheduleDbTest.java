package com.operation.hub.domain.schedule;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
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

import com.operation.hub.domain.schedule.mapper.RealTimeMapper;
import com.operation.hub.domain.schedule.service.ScheduleService;
import com.operation.hub.model.Schedule;
import com.operation.hub.model.ScheduleList;
import com.operation.hub.model.RealTimeSchedule;
import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.model.search.RealTimeCondition;

/**
 * 스케쥴 등록의 SQL 을 실제 로컬 DB 로 확인한다. -Dschedule.db-test=true 일 때만 돈다.
 * table.sql 의 DDL 로 같은 이름의 임시 테이블(이 연결에서만 보인다)을 만들어 쓰므로 실제 테이블과 데이터는 바뀌지 않는다.
 */
@SpringBootTest(properties = { "siemens.operation.maindb.yn=N", "siemens.operation.dispatch.yn=N", "siemens.operation.catsdb.yn=N" })
@Transactional
@EnabledIfSystemProperty(named = "schedule.db-test", matches = "true")
@DisplayName("스케쥴 등록 (실제 DB, 임시 테이블)")
class ScheduleDbTest {

    private static final String TABLE = "siemens_schedule";

    @Autowired private ScheduleService service;
    @Autowired private RealTimeMapper realTimeMapper;
    @Autowired private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() throws Exception {
        String ddl = new ClassPathResource("table.sql").getContentAsString(StandardCharsets.UTF_8);
        Matcher m = Pattern.compile("CREATE TABLE (?:IF NOT EXISTS )?" + TABLE + " (\\(.*?\\n\\)[^;]*);", Pattern.DOTALL).matcher(ddl);
        assertThat(m.find()).isTrue();
        jdbcTemplate.execute("CREATE TEMPORARY TABLE " + TABLE + " " + m.group(1));
    }

    @AfterEach
    void tearDown() {
        jdbcTemplate.execute("DROP TEMPORARY TABLE IF EXISTS " + TABLE);
    }

    private static LoginVO loginUser() {
        LoginVO u = new LoginVO();
        u.setIdx(10L);
        u.setPernr("2025001");
        u.setTeam("CSE");
        return u;
    }

    private static Schedule schedule(String workType, String service) {
        Schedule s = new Schedule();
        s.setDateType(0);
        s.setStartDate("20261231");
        s.setStartTime("0900");
        s.setEndTime("1800");
        s.setWorkType(workType);
        s.setService(service);
        s.setStatus(1);
        s.setStandBy(1);
        s.setCallAvailable(1);
        return s;
    }

    @Test
    @DisplayName("등록한 값이 컬럼에 맞게 들어가고 그 달 목록에 나온다")
    void insertMy() {
        Schedule param = schedule("01", "C01");
        param.setTravelTo("0800");
        param.setArrivalTo("0830");
        param.setSearchType("SERIAL_NO");
        param.setSearchKey("106399");
        param.setContractStatus("Contract");
        param.setEquipmentNo("1000325649");
        param.setEquipmentName("SOMATOM");
        param.setHospitalName("성남시의료원");
        param.setNotiRelease(1);
        param.setNotiNo("600005817551");
        service.insertMy(param, loginUser());
        assertThat(param.getIdx()).isNotNull();

        Map<String, Object> row = jdbcTemplate.queryForMap("select * from " + TABLE + " where idx = ?", param.getIdx());
        assertThat(row).containsEntry("hr_idx", 10L).containsEntry("team", "CSE").containsEntry("end_date", "20261231")
                .containsEntry("status", 1).containsEntry("create_type", 1).containsEntry("noti_no", "600005817551")
                .containsEntry("noti_type", "MS").containsEntry("code", "RESR").containsEntry("discarded", 0)
                .containsEntry("admin_check_yn", 0).containsEntry("created_by", "2025001");
        assertThat(row.get("created_at")).isNotNull();

        List<ScheduleList> list = service.findAllByMonth("2026", "12", loginUser());
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getServiceNm()).isEqualTo("Repair");
        assertThat(list.get(0).getHospitalName()).isEqualTo("성남시의료원");
    }

    @Test
    @DisplayName("Service / 장비가 없는 스케쥴(Leave)도 저장된다")
    void insertLeave() {
        service.insertMy(schedule("02", null), loginUser());

        List<ScheduleList> list = service.findAllByMonth("2026", "12", loginUser());
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getWorkTypeNm()).isEqualTo("Leave");
        assertThat(list.get(0).getServiceNm()).isNull();
    }

    @Test
    @DisplayName("Real-time 모니터링에는 등록(0)만 나오고 숨김(1)과 취소(2)는 나오지 않는다")
    void realTimeStatus() {
        // 사람은 실제 siemens_hr_data 에서 읽기만 한다
        Long hrIdx = jdbcTemplate.queryForObject("select min(idx) from siemens_hr_data where discarded = 0", Long.class);
        LoginVO user = loginUser();
        user.setIdx(hrIdx);
        for (int status : new int[] { 0, 1, 2 }) {
            Schedule param = schedule("02", null);
            param.setStatus(status);
            service.insertMy(param, user);
        }
        List<Integer> saved = jdbcTemplate.queryForList("select status from " + TABLE + " order by status", Integer.class);
        assertThat(saved).containsExactly(0, 1, 2);

        RealTimeCondition search = new RealTimeCondition();
        search.setDate("20261231");
        List<RealTimeSchedule> list = realTimeMapper.findScheduleList(search);
        assertThat(list).hasSize(1);
        Integer shown = jdbcTemplate.queryForObject("select status from " + TABLE + " where idx = ?", Integer.class, list.get(0).getIdx());
        assertThat(shown).isZero();
    }
}
