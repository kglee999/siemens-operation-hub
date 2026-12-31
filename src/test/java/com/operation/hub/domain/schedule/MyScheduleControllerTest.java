package com.operation.hub.domain.schedule;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import com.operation.hub.common.mapper.LoginMapper;
import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.domain.schedule.mapper.ScheduleMapper;
import com.operation.hub.domain.snowflake.mapper.EquipmentMapper;
import com.operation.hub.model.Schedule;
import com.operation.hub.model.ScheduleList;

// My Schedule (MyScheduleController, /schedule/my): 화면, 목록 조회, 등록 / 수정 팝업, 등록, 수정.
// DB 없이 돌도록 매퍼를 가짜로 바꾼다.
// 로그인 사용자는 Basic 의 CSE 사용자 (사번 2025001, siemens_hr_data.idx 10)
@SpringBootTest
@AutoConfigureMockMvc
@WithUserDetails(value = "2025001", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
@DisplayName("My Schedule")
class MyScheduleControllerTest {

    private static final long MY_IDX = 10L;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ScheduleMapper scheduleMapper;

    @MockitoBean
    private EquipmentMapper equipmentMapper;

    @MockitoBean
    private LoginMapper loginMapper;

    @BeforeEach
    void setUp() {
        LoginVO u = new LoginVO();
        u.setIdx(MY_IDX);
        u.setPernr("2025001");
        u.setTeam("CSE");
        u.setAccessLevel("BAS");
        given(loginMapper.findByPernr("2025001")).willReturn(u);
    }

    @Test
    @DisplayName("화면")
    void page() throws Exception {
        mockMvc.perform(get("/schedule/my"))
                .andExpect(status().isOk())
                .andExpect(view().name("schedule/my-schedule"))
                .andExpect(model().attribute("registrable", true));
    }

    @Test
    @WithAnonymousUser
    @DisplayName("권한: 로그인하지 않으면 로그인 화면으로")
    void pageNeedsLogin() throws Exception {
        mockMvc.perform(get("/schedule/my"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/user/login"));
    }

    @Test
    @DisplayName("등록 팝업: Work Type / Service 목록을 넘기고 Work Type 기본값은 Service")
    void formNew() throws Exception {
        mockMvc.perform(get("/schedule/my/form"))
                .andExpect(status().isOk())
                .andExpect(view().name("schedule/my-schedule-form"))
                .andExpect(model().attributeExists("workTypeList", "serviceList", "rulesJson"))
                .andExpect(model().attribute("schedule", org.hamcrest.Matchers.hasProperty("workType", org.hamcrest.Matchers.is("01"))));
    }

    @Test
    @DisplayName("등록 팝업: CS Sales 담당자 목록(Main DB 의 SSM)을 넘긴다")
    void formCsSalesList() throws Exception {
        given(equipmentMapper.findSsmList()).willReturn(List.of("김영업", "이영업"));

        mockMvc.perform(get("/schedule/my/form"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("csSalesList", List.of("김영업", "이영업")));
    }

    @Test
    @DisplayName("RSC 는 CSE 화면으로 등록하고, 저장하는 팀은 본인 팀 그대로다")
    void rscIsCseForm() throws Exception {
        LoginVO rsc = new LoginVO();
        rsc.setIdx(MY_IDX);
        rsc.setPernr("2025001");
        rsc.setTeam("RSC");
        rsc.setAccessLevel("BAS");
        given(scheduleMapper.insert(any())).willAnswer(inv -> {
            inv.<Schedule>getArgument(0).setIdx(7L);
            return 1;
        });

        MvcResult result = mockMvc.perform(get("/schedule/my/form").with(user(rsc))).andExpect(status().isOk()).andReturn();
        String rulesJson = (String) result.getModelAndView().getModel().get("rulesJson");
        JsonNode rules = JsonMapper.builder().build().readTree(rulesJson);
        assertThat(rules.get("team").asString()).isEqualTo("CSE");
        assertThat(rules.get("services").has("C01")).isTrue();
        assertThat(rules.get("services").has("A01")).isFalse();

        mockMvc.perform(post("/schedule/my/insert").with(user(rsc)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body("")))
                .andExpect(status().isOk());
        ArgumentCaptor<Schedule> captor = ArgumentCaptor.forClass(Schedule.class);
        verify(scheduleMapper).insert(captor.capture());
        assertThat(captor.getValue().getTeam()).isEqualTo("RSC");
        assertThat(captor.getValue().getTravelTo()).isEqualTo("0800");
    }

    @ParameterizedTest
    @CsvSource({ "CCC", "Others", "''" })
    @DisplayName("CSE / RSC / APP 가 아닌 팀은 등록할 수 없다")
    void otherTeamCannotRegister(String team) throws Exception {
        LoginVO other = new LoginVO();
        other.setIdx(MY_IDX);
        other.setPernr("2025001");
        other.setTeam(team);
        other.setAccessLevel("BAS");

        mockMvc.perform(get("/schedule/my").with(user(other)))
                .andExpect(status().isOk())
                .andExpect(model().attribute("registrable", false));
        mockMvc.perform(get("/schedule/my/form").with(user(other)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("SCHEDULE_TEAM_NOT_ALLOWED"));
        mockMvc.perform(post("/schedule/my/insert").with(user(other)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body("")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("SCHEDULE_TEAM_NOT_ALLOWED"));
        verify(scheduleMapper, never()).insert(any());
    }

    @Test
    @DisplayName("등록 팝업: 로그인 사용자 팀의 Service 별 등록 항목(ScheduleFormOption)을 JSON 으로 넘긴다")
    void formRules() throws Exception {
        MvcResult result = mockMvc.perform(get("/schedule/my/form"))
                .andExpect(status().isOk())
                .andReturn();

        String rulesJson = (String) result.getModelAndView().getModel().get("rulesJson");
        JsonNode rules = JsonMapper.builder().build().readTree(rulesJson);
        JsonNode services = rules.get("services");
        assertThat(rules.get("team").asString()).isEqualTo("CSE");
        // CSE 의 Service 만 (C01 ~ C11)
        assertThat(services.size()).isEqualTo(11);
        assertThat(services.has("A01")).isFalse();
        // Repair: 노티 제목은 받고 Project No 는 받지 않는다
        assertThat(services.get("C01").get("notiTitle").asBoolean()).isTrue();
        assertThat(services.get("C01").get("projectNo").asBoolean()).isFalse();
        // Installation: Project No, UI: 노티 번호는 9 로 시작
        assertThat(services.get("C02").get("projectNo").asBoolean()).isTrue();
        assertThat(services.get("C03").get("notiPrefix").asString()).isEqualTo("9");
        // Location 은 Mobile Work(05) 를 골랐을 때만 화면에 보인다
        assertThat(rules.get("workMobileWork").asString()).isEqualTo("05");
        assertThat(services.get("C01").has("location")).isFalse();
    }

    // 목록 한 줄 (2026-04-30 ~ 2026-05-02, 달을 넘기는 스케쥴)
    private static ScheduleList row() {
        ScheduleList r = new ScheduleList();
        r.setIdx(5L);
        r.setHrIdx(MY_IDX);
        r.setStartDate("20260430");
        r.setEndDate("20260502");
        r.setStartTime("0900");
        r.setEndTime("1800");
        r.setWorkType("01");
        r.setService("C01");
        r.setNotiRelease(1);
        r.setStatus(2);
        r.setAdminCheckYn(1);
        return r;
    }

    @Test
    @DisplayName("목록: 로그인 사용자 본인의 그 달 스케쥴을 화면이 쓰는 값으로 돌려준다")
    void list() throws Exception {
        given(scheduleMapper.findAllByMonth(MY_IDX, "2026", "04")).willReturn(List.of(row()));

        mockMvc.perform(get("/schedule/my/list").param("year", "2026").param("month", "04"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recordsTotal").value(1))
                .andExpect(jsonPath("$.recordsFiltered").value(1))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].idx").value(5))
                .andExpect(jsonPath("$.data[0].startDate").value("20260430"))
                .andExpect(jsonPath("$.data[0].startDateInput").value("2026-04-30"))
                .andExpect(jsonPath("$.data[0].endDateInput").value("2026-05-02"))
                .andExpect(jsonPath("$.data[0].startTime").value("0900"))
                .andExpect(jsonPath("$.data[0].workTypeNm").value("Service"))
                .andExpect(jsonPath("$.data[0].serviceNm").value("Repair"))
                .andExpect(jsonPath("$.data[0].notiReleaseNm").value("네 ( 노티있음 )"))
                .andExpect(jsonPath("$.data[0].statusNm").value("취소"))
                .andExpect(jsonPath("$.data[0].locked").value(true));
    }

    @Test
    @DisplayName("목록: 스케쥴이 없으면 빈 목록")
    void listEmpty() throws Exception {
        given(scheduleMapper.findAllByMonth(MY_IDX, "2026", "05")).willReturn(List.of());

        mockMvc.perform(get("/schedule/my/list").param("year", "2026").param("month", "05"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recordsTotal").value(0))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("목록: 다른 사람의 hrIdx 를 보내도 본인의 것만 조회한다")
    void listOnlyMine() throws Exception {
        mockMvc.perform(get("/schedule/my/list").param("year", "2026").param("month", "04").param("hrIdx", "99"))
                .andExpect(status().isOk());

        verify(scheduleMapper).findAllByMonth(MY_IDX, "2026", "04");
        verifyNoMoreInteractions(scheduleMapper);
    }

    @ParameterizedTest
    @CsvSource({"'',04,year", "26,04,year", "2026,'',month", "2026,4,month", "2026,00,month", "2026,13,month"})
    @DisplayName("목록: 연월이 없거나 형식이 다르면 INVALID_PARAM")
    void listInvalid(String year, String month, String field) throws Exception {
        mockMvc.perform(get("/schedule/my/list").param("year", year).param("month", month))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("INVALID_PARAM"))
                .andExpect(jsonPath("$.data." + field).exists());
        verify(scheduleMapper, never()).findAllByMonth(any(), any(), any());
    }

    @Test
    @WithAnonymousUser
    @DisplayName("목록: 로그인하지 않은 ajax 요청은 401")
    void listNeedsLogin() throws Exception {
        mockMvc.perform(get("/schedule/my/list").param("year", "2026").param("month", "04").header("x-ajax-call", "true"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("UNAUTHORIZED"));
        verify(scheduleMapper, never()).findAllByMonth(any(), any(), any());
    }

    private static String body(String extra) {
        return "{\"dateType\":0,\"startDate\":\"20261215\",\"startTime\":\"0900\",\"endTime\":\"1800\","
                + "\"workType\":\"01\",\"service\":\"C01\",\"status\":0,"
                + "\"standBy\":1,\"callAvailable\":1,\"travelTo\":\"0800\",\"arrivalTo\":\"0830\","
                + "\"searchType\":\"SERIAL_NO\",\"searchKey\":\"106399\",\"equipmentNo\":\"1041930809\",\"equipmentName\":\"Artis Q\","
                + "\"contractStatus\":\"Contract\",\"notiRelease\":1,\"notiNo\":\"600005817551\"" + extra + "}";
    }

    @Test
    @DisplayName("등록: 담당자 / 팀 / 등록 타입은 로그인 사용자로, One Day 는 종료일 = 시작일")
    void insert() throws Exception {
        given(scheduleMapper.insert(any())).willAnswer(inv -> {
            inv.<Schedule>getArgument(0).setIdx(7L);
            return 1;
        });

        mockMvc.perform(post("/schedule/my/insert").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body(",\"hrIdx\":99,\"team\":\"APP\",\"csSalesApprovalYn\":null,\"notiCheckType\":null")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.idx").value(7));

        ArgumentCaptor<Schedule> captor = ArgumentCaptor.forClass(Schedule.class);
        verify(scheduleMapper).insert(captor.capture());
        Schedule s = captor.getValue();
        assertThat(s.getHrIdx()).isEqualTo(MY_IDX);
        assertThat(s.getTeam()).isEqualTo("CSE");
        assertThat(s.getCreateType()).isEqualTo(1);
        assertThat(s.getEndDate()).isEqualTo("20261215");
        assertThat(s.getStandBy()).isEqualTo(1);
        // 구분 값은 null 을 보내도 기본값 0 (미선택)
        assertThat(s.getCsSalesApprovalYn()).isZero();
        assertThat(s.getNotiCheckType()).isZero();
        assertThat(s.getEquipmentName()).isEqualTo("Artis Q");
        assertThat(s.getCreatedBy()).isEqualTo("2025001");
        // 노티 타입 / 코드는 Service(Repair)로 정해진다
        assertThat(s.getNotiType()).isEqualTo("MS");
        assertThat(s.getCode()).isEqualTo("RESR");
    }

    @Test
    @DisplayName("등록: 필수 값이 없으면 INVALID_PARAM")
    void insertRequired() throws Exception {
        mockMvc.perform(post("/schedule/my/insert").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"dateType\":0,\"startDate\":\"20261215\",\"service\":\"C01\",\"status\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("INVALID_PARAM"))
                .andExpect(jsonPath("$.data.workType").exists());
        verify(scheduleMapper, never()).insert(any());
    }

    @Test
    @DisplayName("등록: Long-term 의 종료일이 시작일보다 빠르면 저장하지 않는다")
    void insertPeriod() throws Exception {
        mockMvc.perform(post("/schedule/my/insert").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(",\"endDate\":\"20261214\"").replace("\"dateType\":0", "\"dateType\":1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("SCHEDULE_PERIOD_INVALID"));
        verify(scheduleMapper, never()).insert(any());
    }

    @Test
    @DisplayName("등록: CSE 사용자가 APP 의 Service 를 고르면 저장하지 않는다")
    void insertService() throws Exception {
        mockMvc.perform(post("/schedule/my/insert").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body("").replace("C01", "A01")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("SCHEDULE_SERVICE_INVALID"));
        verify(scheduleMapper, never()).insert(any());
    }

    @Test
    @DisplayName("등록: 없는 시각은 저장하지 않는다")
    void insertTime() throws Exception {
        mockMvc.perform(post("/schedule/my/insert").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body("").replace("1800", "2460")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("SCHEDULE_TIME_INVALID"));
        verify(scheduleMapper, never()).insert(any());
    }

    @Test
    @DisplayName("등록: Service 가 아닌 Work Type 은 Service 없이 저장한다")
    void insertLeave() throws Exception {
        given(scheduleMapper.insert(any())).willAnswer(inv -> {
            inv.<Schedule>getArgument(0).setIdx(8L);
            return 1;
        });

        mockMvc.perform(post("/schedule/my/insert").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body("").replace("\"workType\":\"01\"", "\"workType\":\"02\"")))
                .andExpect(status().isOk());

        ArgumentCaptor<Schedule> captor = ArgumentCaptor.forClass(Schedule.class);
        verify(scheduleMapper).insert(captor.capture());
        assertThat(captor.getValue().getService()).isEmpty();
        assertThat(captor.getValue().getNotiType()).isNull();
        // Service 의 항목(장비, 노티)은 보내도 저장하지 않는다
        assertThat(captor.getValue().getEquipmentName()).isEmpty();
        assertThat(captor.getValue().getEquipmentNo()).isNull();
        assertThat(captor.getValue().getNotiNo()).isNull();
        assertThat(captor.getValue().getNotiRelease()).isZero();
    }

    @Test
    @DisplayName("등록: Work Type 이 Service 인데 Service 가 없으면 저장하지 않는다")
    void insertNoService() throws Exception {
        mockMvc.perform(post("/schedule/my/insert").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body("").replace("\"service\":\"C01\",", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("SCHEDULE_SERVICE_INVALID"));
        verify(scheduleMapper, never()).insert(any());
    }

    @Test
    @DisplayName("등록: One Day 의 종료시간이 시작시간보다 늦지 않으면 저장하지 않는다")
    void insertTimePeriod() throws Exception {
        mockMvc.perform(post("/schedule/my/insert").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body("").replace("1800", "0900")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("SCHEDULE_TIME_PERIOD_INVALID"));
        verify(scheduleMapper, never()).insert(any());
    }

    @Test
    @DisplayName("등록: 저장된 행이 없으면 SERVER_DB_UPDATE_ERROR")
    void insertFail() throws Exception {
        given(scheduleMapper.insert(any())).willReturn(0);

        mockMvc.perform(post("/schedule/my/insert").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body("")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("SERVER_DB_UPDATE_ERROR"));
    }

    @Test
    @DisplayName("등록: 서버가 정하는 값(idx, 등록 타입, 등록자, 노티 타입)은 보내도 쓰지 않는다")
    void insertServerValues() throws Exception {
        given(scheduleMapper.insert(any())).willAnswer(inv -> {
            assertThat(inv.<Schedule>getArgument(0).getIdx()).isNull();
            inv.<Schedule>getArgument(0).setIdx(9L);
            return 1;
        });

        mockMvc.perform(post("/schedule/my/insert").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(body(",\"idx\":1,\"adminHrIdx\":3,\"createType\":2,\"createdBy\":\"x\",\"notiType\":\"ZZ\",\"code\":\"ZZZZ\"")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.idx").value(9));

        ArgumentCaptor<Schedule> captor = ArgumentCaptor.forClass(Schedule.class);
        verify(scheduleMapper).insert(captor.capture());
        Schedule s = captor.getValue();
        assertThat(s.getAdminHrIdx()).isNull();
        assertThat(s.getCreateType()).isEqualTo(1);
        assertThat(s.getCreatedBy()).isEqualTo("2025001");
        assertThat(s.getUpdatedBy()).isEqualTo("2025001");
        assertThat(s.getNotiType()).isEqualTo("MS");
        assertThat(s.getCode()).isEqualTo("RESR");
    }

    @Test
    @WithAnonymousUser
    @DisplayName("등록: 로그인하지 않은 ajax 요청은 401")
    void insertNeedsLogin() throws Exception {
        mockMvc.perform(post("/schedule/my/insert").with(csrf()).header("x-ajax-call", "true")
                        .contentType(MediaType.APPLICATION_JSON).content(body("")))
                .andExpect(status().isUnauthorized());
        verify(scheduleMapper, never()).insert(any());
    }

    @Test
    @DisplayName("등록: CSRF 토큰이 없으면 저장하지 않는다 (세션이 없는 ajax 는 만료로 보고 401)")
    void insertNeedsCsrf() throws Exception {
        mockMvc.perform(post("/schedule/my/insert").header("x-ajax-call", "true")
                        .contentType(MediaType.APPLICATION_JSON).content(body("")))
                .andExpect(status().isUnauthorized());
        verify(scheduleMapper, never()).insert(any());
    }

    // 바꿀 값, 바꾼 값, 오류 코드
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "\"startTime\":\"0900\", | '' | SCHEDULE_TIME_INVALID",
            "\"endTime\":\"1800\", | '' | SCHEDULE_TIME_INVALID",
            "20261215 | 20261131 | SCHEDULE_DATE_INVALID",
            "\"dateType\":0 | \"dateType\":1 | SCHEDULE_DATE_INVALID",
            "\"equipmentNo\":\"1041930809\", | '' | SCHEDULE_EQUIPMENT_REQUIRED",
            "600005817551 | 900005817551 | SCHEDULE_NOTI_NO_INVALID",
            "C01 | C03 | SCHEDULE_NOTI_NO_INVALID"
    })
    @DisplayName("등록: 꼭 필요한 값이 없거나 맞지 않으면 저장하지 않는다")
    void insertRequiredValue(String from, String to, String errorCode) throws Exception {
        assertThat(body("")).contains(from);

        mockMvc.perform(post("/schedule/my/insert").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body("").replace(from, to)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(errorCode));
        verify(scheduleMapper, never()).insert(any());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "\"status\":0 | \"status\":3 | status",
            "\"dateType\":0 | \"dateType\":2 | dateType",
            "\"standBy\":1 | \"standBy\":9 | standBy",
            "\"notiRelease\":1 | \"notiRelease\":5 | notiRelease",
            "SERIAL_NO | ETC | searchType"
    })
    @DisplayName("등록: ScheduleType 에 없는 코드 값은 INVALID_PARAM")
    void insertInvalidCode(String from, String to, String field) throws Exception {
        mockMvc.perform(post("/schedule/my/insert").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body("").replace(from, to)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("INVALID_PARAM"))
                .andExpect(jsonPath("$.data." + field).exists());
        verify(scheduleMapper, never()).insert(any());
    }

    // 저장된 스케쥴 한 건
    private static Schedule saved(long idx, long hrIdx, int adminCheckYn) {
        Schedule s = new Schedule();
        s.setIdx(idx);
        s.setHrIdx(hrIdx);
        s.setTeam("CSE");
        s.setDateType(0);
        s.setStartDate("20261215");
        s.setEndDate("20261215");
        s.setWorkType("01");
        s.setService("C01");
        s.setStatus(0);
        s.setAdminCheckYn(adminCheckYn);
        return s;
    }

    @Test
    @DisplayName("수정 팝업: 본인의 스케쥴")
    void formModify() throws Exception {
        given(scheduleMapper.findByIdx(5L)).willReturn(saved(5L, MY_IDX, 0));

        mockMvc.perform(get("/schedule/my/form").param("idx", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("schedule/my-schedule-form"))
                .andExpect(model().attributeExists("schedule", "scheduleJson", "rulesJson"));
    }

    @Test
    @DisplayName("수정 팝업: 없거나 삭제된 스케쥴은 열 수 없다")
    void formNotFound() throws Exception {
        mockMvc.perform(get("/schedule/my/form").param("idx", "5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("DATA_NOT_FOUND"));
    }

    @Test
    @DisplayName("수정 팝업: 잠금 처리된 스케쥴은 열 수 없다")
    void formLocked() throws Exception {
        given(scheduleMapper.findByIdx(5L)).willReturn(saved(5L, MY_IDX, 1));

        mockMvc.perform(get("/schedule/my/form").param("idx", "5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("SCHEDULE_LOCKED"));
    }

    @Test
    @DisplayName("수정 팝업: 다른 사람의 스케쥴은 열 수 없다")
    void formOthers() throws Exception {
        given(scheduleMapper.findByIdx(5L)).willReturn(saved(5L, 99L, 0));

        mockMvc.perform(get("/schedule/my/form").param("idx", "5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("DATA_NOT_FOUND"));
    }

    @Test
    @DisplayName("수정: 본인의 스케쥴")
    void update() throws Exception {
        given(scheduleMapper.findByIdx(5L)).willReturn(saved(5L, MY_IDX, 0));
        given(scheduleMapper.update(any())).willReturn(1);

        mockMvc.perform(post("/schedule/my/update").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body(",\"idx\":5,\"hrIdx\":99,\"team\":\"APP\"")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.idx").value(5));

        ArgumentCaptor<Schedule> captor = ArgumentCaptor.forClass(Schedule.class);
        verify(scheduleMapper).update(captor.capture());
        assertThat(captor.getValue().getUpdatedBy()).isEqualTo("2025001");
        // 담당자 / 팀은 저장된 값 그대로, One Day 는 종료일 = 시작일, 노티 타입은 Service 로
        assertThat(captor.getValue().getHrIdx()).isEqualTo(MY_IDX);
        assertThat(captor.getValue().getTeam()).isEqualTo("CSE");
        assertThat(captor.getValue().getEndDate()).isEqualTo("20261215");
        assertThat(captor.getValue().getNotiType()).isEqualTo("MS");
        verify(scheduleMapper, never()).insert(any());
    }

    @Test
    @DisplayName("수정: 입력값은 등록과 같이 확인한다")
    void updateInvalid() throws Exception {
        given(scheduleMapper.findByIdx(5L)).willReturn(saved(5L, MY_IDX, 0));

        mockMvc.perform(post("/schedule/my/update").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body(",\"idx\":5").replace("1800", "0900")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("SCHEDULE_TIME_PERIOD_INVALID"));
        verify(scheduleMapper, never()).update(any());
    }

    @Test
    @DisplayName("수정: 그 사이 잠기거나 삭제되어 바뀐 행이 없으면 SERVER_DB_UPDATE_ERROR")
    void updateNoRow() throws Exception {
        given(scheduleMapper.findByIdx(5L)).willReturn(saved(5L, MY_IDX, 0));

        mockMvc.perform(post("/schedule/my/update").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body(",\"idx\":5")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("SERVER_DB_UPDATE_ERROR"));
    }

    @Test
    @DisplayName("수정: idx 가 없으면 INVALID_PARAM")
    void updateNoIdx() throws Exception {
        mockMvc.perform(post("/schedule/my/update").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body("")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("INVALID_PARAM"));
        verify(scheduleMapper, never()).update(any());
    }

    @Test
    @DisplayName("수정: 다른 사람의 스케쥴은 수정할 수 없다")
    void updateOthers() throws Exception {
        given(scheduleMapper.findByIdx(5L)).willReturn(saved(5L, 99L, 0));

        mockMvc.perform(post("/schedule/my/update").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body(",\"idx\":5")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("DATA_NOT_FOUND"));
        verify(scheduleMapper, never()).update(any());
    }

    @Test
    @DisplayName("수정: 잠금 처리된 스케쥴은 수정할 수 없다")
    void updateLocked() throws Exception {
        given(scheduleMapper.findByIdx(5L)).willReturn(saved(5L, MY_IDX, 1));

        mockMvc.perform(post("/schedule/my/update").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body(",\"idx\":5")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("SCHEDULE_LOCKED"));
        verify(scheduleMapper, never()).update(any());
    }

    @Test
    @DisplayName("삭제: 본인의 스케쥴")
    void deleteMine() throws Exception {
        given(scheduleMapper.findByIdx(5L)).willReturn(saved(5L, MY_IDX, 0));
        given(scheduleMapper.delete(5L, MY_IDX, "2025001")).willReturn(1);

        mockMvc.perform(post("/schedule/my/delete").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"idx\":5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(true));
        verify(scheduleMapper).delete(5L, MY_IDX, "2025001");
    }

    // 담당자, 잠금 여부, 보낸 본문, 오류 코드
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "99 | 0 | {\"idx\":5} | DATA_NOT_FOUND",
            "10 | 1 | {\"idx\":5} | SCHEDULE_LOCKED",
            "10 | 0 | {\"idx\":6} | DATA_NOT_FOUND",
            "10 | 0 | {} | DATA_NOT_FOUND"
    })
    @DisplayName("삭제: 다른 사람의 것, 잠긴 것, 없는 것은 삭제할 수 없다")
    void deleteNotAllowed(long hrIdx, int adminCheckYn, String content, String errorCode) throws Exception {
        given(scheduleMapper.findByIdx(5L)).willReturn(saved(5L, hrIdx, adminCheckYn));

        mockMvc.perform(post("/schedule/my/delete").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(errorCode));
        verify(scheduleMapper, never()).delete(any(), any(), any());
    }
}
