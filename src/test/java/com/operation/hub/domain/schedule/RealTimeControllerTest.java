package com.operation.hub.domain.schedule;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.operation.hub.common.mapper.LoginMapper;
import com.operation.hub.enums.ScheduleType.EventType;
import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.domain.schedule.mapper.RealTimeMapper;
import com.operation.hub.model.RealTimeSchedule;
import com.operation.hub.model.RealTimeUser;
import com.operation.hub.model.search.RealTimeCondition;
import com.operation.hub.util.DateUtil;

// Real-time 모니터링 (RealTimeController). DB 없이 돌도록 매퍼를 가짜로 바꾸고, 조회 조건은 매퍼에 넘어간 값으로 확인한다
@SpringBootTest
@AutoConfigureMockMvc
@WithUserDetails(value = "2025000", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
@DisplayName("Real-time 모니터링")
class RealTimeControllerTest {

    private static final String URL = "/schedule/real-time";
    private static final String DATE = "20261218";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RealTimeMapper realTimeMapper;

    @MockitoBean
    private LoginMapper loginMapper;

    @BeforeEach
    void setUp() {
        given(loginMapper.findByPernr("2025000")).willReturn(user("2025000", "BAS"));
        given(loginMapper.findByPernr("2025001")).willReturn(user("2025001", "ADM"));
    }

    private static LoginVO user(String pernr, String accessLevel) {
        LoginVO u = new LoginVO();
        u.setPernr(pernr);
        u.setAccessLevel(accessLevel);
        return u;
    }

    private static RealTimeUser person(long idx, String korName, String pmts) {
        RealTimeUser u = new RealTimeUser();
        u.setIdx(idx);
        u.setKorName(korName);
        u.setTeam("CSE");
        u.setRegion("SG");
        u.setPmts(pmts);
        return u;
    }

    // 하루짜리 스케쥴 (DATE)
    private static RealTimeSchedule schedule(long hrIdx, String team, String workType, String startTime, String endTime) {
        RealTimeSchedule s = new RealTimeSchedule();
        s.setHrIdx(hrIdx);
        s.setTeam(team);
        s.setWorkType(workType);
        s.setStartDate(DATE);
        s.setEndDate(DATE);
        s.setStartTime(startTime);
        s.setEndTime(endTime);
        s.setUpdatedAt(LocalDateTime.of(2026, 12, 17, 9, 30, 5));
        return s;
    }

    private RealTimeCondition captured() {
        ArgumentCaptor<RealTimeCondition> captor = ArgumentCaptor.forClass(RealTimeCondition.class);
        verify(realTimeMapper).findScheduleList(captor.capture());
        return captor.getValue();
    }

    @Test
    @DisplayName("화면: 날짜의 기본값은 오늘이고 조직설정 목록이 있다")
    void page() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(view().name("schedule/real-time"))
                .andExpect(model().attribute("today", DateUtil.toInputDate(DateUtil.today())))
                .andExpect(model().attributeExists("teamList", "regionList", "mainModalityList"));
    }

    @Test
    @DisplayName("목록: 검색 조건을 넘기고 사람과 일정을 돌려준다")
    void list() throws Exception {
        RealTimeSchedule service = schedule(1L, "CSE", "01", "1000", "1230");
        service.setService("C01");
        service.setHospitalName("성남시의료원");
        service.setEquipmentName("SOMATOM");
        service.setDescription("점검");
        service.setAdminName("김관리");

        given(realTimeMapper.findUserList(any())).willReturn(List.of(person(1L, "홍길동", "TS"), person(2L, "이순신", null)));
        given(realTimeMapper.findScheduleList(any())).willReturn(List.of(service));

        mockMvc.perform(get(URL + "/list").param("date", "2026-12-18").param("team", "CSE").param("region", "SG").param("mainModality", "CT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(true))
                .andExpect(jsonPath("$.data.date").value("2026-12-18"))
                .andExpect(jsonPath("$.data.resources", hasSize(2)))
                .andExpect(jsonPath("$.data.resources[0].idx").value(1))
                .andExpect(jsonPath("$.data.resources[0].title").value("CSE / SG / TS / 홍길동"))
                .andExpect(jsonPath("$.data.resources[0].pmts").value("TS"))
                .andExpect(jsonPath("$.data.resources[1].title").value("CSE / SG / 이순신"))
                .andExpect(jsonPath("$.data.events", hasSize(1)))
                .andExpect(jsonPath("$.data.events[0].resourceId").value(1))
                .andExpect(jsonPath("$.data.events[0].eventType").value("OSR"))
                .andExpect(jsonPath("$.data.events[0].title").value("Service, OSR, Repair, 성남시의료원, SOMATOM, 점검 [김관리]"))
                .andExpect(jsonPath("$.data.events[0].start").value("10:00"))
                .andExpect(jsonPath("$.data.events[0].end").value("12:30"))
                // Admin 이 아니면 최종 수정 시각은 내려주지 않는다
                .andExpect(jsonPath("$.data.events[0].updatedAt").doesNotExist());

        RealTimeCondition search = captured();
        assertThat(search.getDate()).isEqualTo(DATE);
        assertThat(search.getTeam()).isEqualTo("CSE");
        assertThat(search.getRegion()).isEqualTo("SG");
        assertThat(search.getMainModality()).isEqualTo("CT");
    }

    @Test
    @DisplayName("목록: 날짜가 없거나 날짜가 아니면 오늘")
    void listDefaultDate() throws Exception {
        mockMvc.perform(get(URL + "/list").param("date", "2026-13-45")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.date").value(DateUtil.toInputDate(DateUtil.today())))
                .andExpect(jsonPath("$.data.events", hasSize(0)));

        assertThat(captured().getDate()).isEqualTo(DateUtil.today());
    }

    @Test
    @WithUserDetails(value = "2025001", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("목록: Admin 에게는 최종 수정 시각을 내려준다")
    void listAdmin() throws Exception {
        given(realTimeMapper.findScheduleList(any())).willReturn(List.of(schedule(1L, "APP", "01", "0900", "1800")));

        mockMvc.perform(get(URL + "/list").param("date", DATE)).andExpect(status().isOk())
                // CSE / RSC 가 아닌 팀의 Service 는 Working
                .andExpect(jsonPath("$.data.events[0].eventType").value("WORKING"))
                .andExpect(jsonPath("$.data.events[0].title").value("Service"))
                .andExpect(jsonPath("$.data.events[0].updatedAt").value("2026-12-17 09:30:05"));
    }

    @Test
    @DisplayName("목록: Travel to 시간이 있는 Service 는 이동 구간이 따로 나온다 (0시이면 나오지 않는다)")
    void listTravel() throws Exception {
        RealTimeSchedule travel = schedule(1L, "CSE", "01", "1000", "1200");
        travel.setTravelTo("0830");
        travel.setArrivalTo("0950");
        RealTimeSchedule noTravel = schedule(2L, "CSE", "01", "1000", "1200");
        noTravel.setTravelTo("0000");
        noTravel.setArrivalTo("0950");
        // Service 가 아니면 Travel to 가 있어도 나오지 않는다
        RealTimeSchedule office = schedule(3L, "CSE", "04", "0900", "1800");
        office.setTravelTo("0830");
        office.setArrivalTo("0850");

        given(realTimeMapper.findScheduleList(any())).willReturn(List.of(travel, noTravel, office));

        mockMvc.perform(get(URL + "/list").param("date", DATE)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.events", hasSize(4)))
                .andExpect(jsonPath("$.data.events[0].eventType").value("OSR"))
                .andExpect(jsonPath("$.data.events[1].eventType").value("TRAV_TO"))
                .andExpect(jsonPath("$.data.events[1].resourceId").value(1))
                .andExpect(jsonPath("$.data.events[1].title").value("Service, Travel to"))
                .andExpect(jsonPath("$.data.events[1].start").value("08:30"))
                .andExpect(jsonPath("$.data.events[1].end").value("09:50"))
                .andExpect(jsonPath("$.data.events[2].resourceId").value(2))
                .andExpect(jsonPath("$.data.events[3].eventType").value("OFFICE_STANDBY"));
    }

    @Test
    @DisplayName("목록: 여러 날 스케쥴은 그 날에 걸치는 시간만, 시간이 없으면 하루 종일")
    void listLongTerm() throws Exception {
        // 앞날에 시작해 오늘 끝난다 → 00:00 ~ 종료시간
        RealTimeSchedule ending = schedule(1L, "CSE", "02", "0900", "1500");
        ending.setStartDate("20261216");
        // 오늘 시작해 다음 날로 이어진다 → 시작시간 ~ 24:00
        RealTimeSchedule starting = schedule(2L, "CSE", "06", "1300", "1800");
        starting.setEndDate("20261220");
        // 시간이 없다 → 00:00 ~ 24:00
        RealTimeSchedule allDay = schedule(3L, "CSE", "03", null, null);
        // 시작이 종료보다 늦은 것은 그릴 수 없어 뺀다
        RealTimeSchedule wrong = schedule(4L, "CSE", "04", "1800", "0900");

        given(realTimeMapper.findScheduleList(any())).willReturn(List.of(ending, starting, allDay, wrong));

        mockMvc.perform(get(URL + "/list").param("date", DATE)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.events", hasSize(3)))
                .andExpect(jsonPath("$.data.events[0].title").value("Leave"))
                .andExpect(jsonPath("$.data.events[0].eventType").value("LEAVE"))
                .andExpect(jsonPath("$.data.events[0].start").value("00:00"))
                .andExpect(jsonPath("$.data.events[0].end").value("15:00"))
                .andExpect(jsonPath("$.data.events[1].title").value("Training"))
                .andExpect(jsonPath("$.data.events[1].start").value("13:00"))
                .andExpect(jsonPath("$.data.events[1].end").value("24:00"))
                .andExpect(jsonPath("$.data.events[2].eventType").value("COMPEN"))
                .andExpect(jsonPath("$.data.events[2].start").value("00:00"))
                .andExpect(jsonPath("$.data.events[2].end").value("24:00"));
    }

    @Test
    @DisplayName("일정 종류: Work Type / 팀 / Standby 로 정한다")
    void eventType() {
        assertThat(EventType.of("01", "CSE", 0)).isEqualTo(EventType.OSR);
        assertThat(EventType.of("01", "RSC", null)).isEqualTo(EventType.OSR);
        assertThat(EventType.of("01", "APP", 0)).isEqualTo(EventType.WORKING);
        assertThat(EventType.of("02", "CSE", 0)).isEqualTo(EventType.LEAVE);
        assertThat(EventType.of("03", "CSE", 0)).isEqualTo(EventType.COMPEN);
        assertThat(EventType.of("04", "CSE", 1)).isEqualTo(EventType.OFFICE_STANDBY);
        assertThat(EventType.of("04", "CSE", 0)).isEqualTo(EventType.OFFICE_STANDBY);
        assertThat(EventType.of("04", "CSE", 2)).isEqualTo(EventType.OFFICE_NOT_STANDBY);
        assertThat(EventType.of("05", "APP", 2)).isEqualTo(EventType.OFFICE_NOT_STANDBY);
        assertThat(EventType.of("06", "CSE", 0)).isEqualTo(EventType.LEAVE);
        assertThat(EventType.of("07", "CSE", 0)).isEqualTo(EventType.LEAVE);
    }

    @Test
    @DisplayName("팝업: 준 날짜와 사번만 본다 (724 CSE Dispatch 의 Real-time Monitor)")
    void popup() throws Exception {
        mockMvc.perform(get(URL + "/popup").param("date", DATE).param("pernrList", "P1,P2"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("popup", true))
                .andExpect(model().attribute("today", "2026-12-18"))
                .andExpect(model().attribute("pernrList", "P1,P2"));

        mockMvc.perform(get(URL + "/list").param("date", "2026-12-18").param("pernrList", "P1,P2")).andExpect(status().isOk());
        ArgumentCaptor<RealTimeCondition> search = ArgumentCaptor.forClass(RealTimeCondition.class);
        verify(realTimeMapper).findUserList(search.capture());
        assertThat(search.getValue().getPernrList()).containsExactly("P1", "P2");
    }

    @Test
    @DisplayName("팝업: 날짜가 없거나 날짜가 아니면 오늘, 사번 목록이 없으면 400. 일반 화면은 팝업이 아니다")
    void popupInvalidInput() throws Exception {
        String today = DateUtil.toInputDate(DateUtil.today());
        mockMvc.perform(get(URL + "/popup").param("pernrList", "P1")).andExpect(model().attribute("today", today));
        mockMvc.perform(get(URL + "/popup").param("pernrList", "P1").param("date", "20261131")).andExpect(model().attribute("today", today));
        mockMvc.perform(get(URL + "/popup")).andExpect(status().isBadRequest());
        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(model().attributeDoesNotExist("popup", "pernrList"));
    }
}
