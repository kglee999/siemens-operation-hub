/*
package com.operation.hub.schedule;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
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

import com.operation.hub.common.mapper.LoginMapper;
import com.operation.hub.model.LoginVO;
import com.operation.hub.model.Schedule;
import com.operation.hub.schedule.mapper.ScheduleMapper;

// My Schedule (MyScheduleController, /schedule/my): 화면, 등록 / 수정 팝업, 등록, 수정.
// DB 없이 돌도록 매퍼를 가짜로 바꾸고, 저장은 매퍼에 넘어간 값으로 확인한다.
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
        s.setStatus("등록");
        s.setAdminCheckYn(adminCheckYn);
        return s;
    }

    private static String body(String extra) {
        return "{\"dateType\":0,\"startDate\":\"20261215\",\"startTime\":\"0900\",\"endTime\":\"1800\","
                + "\"workType\":\"01\",\"service\":\"C01\",\"status\":\"등록\"" + extra + "}";
    }

    @Test
    @DisplayName("화면")
    void page() throws Exception {
        mockMvc.perform(get("/schedule/my"))
                .andExpect(status().isOk())
                .andExpect(view().name("schedule/my-schedule"));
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
    @DisplayName("등록 팝업: Work Type / Service 목록을 넘긴다")
    void formNew() throws Exception {
        mockMvc.perform(get("/schedule/my/form"))
                .andExpect(status().isOk())
                .andExpect(view().name("schedule/my-schedule-form"))
                .andExpect(model().attributeExists("workTypeList", "cseServiceList", "appServiceList"))
                .andExpect(model().attributeDoesNotExist("schedule"));
    }

    @Test
    @DisplayName("수정 팝업: 본인의 스케쥴")
    void formModify() throws Exception {
        given(scheduleMapper.findByIdx(5L)).willReturn(saved(5L, MY_IDX, 0));

        mockMvc.perform(get("/schedule/my/form").param("idx", "5"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("schedule"));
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
    @DisplayName("등록: 담당자 / 팀 / 등록 타입은 로그인 사용자로, One Day 는 종료일 = 시작일")
    void insert() throws Exception {
        given(scheduleMapper.insert(any())).willAnswer(inv -> {
            inv.<Schedule>getArgument(0).setIdx(7L);
            return 1;
        });

        mockMvc.perform(post("/schedule/my/insert").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body(",\"hrIdx\":99,\"team\":\"APP\"")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.idx").value(7));

        ArgumentCaptor<Schedule> captor = ArgumentCaptor.forClass(Schedule.class);
        verify(scheduleMapper).insert(captor.capture());
        Schedule s = captor.getValue();
        assertThat(s.getHrIdx()).isEqualTo(MY_IDX);
        assertThat(s.getTeam()).isEqualTo("CSE");
        assertThat(s.getCreateType()).isEqualTo("my schedule");
        assertThat(s.getEndDate()).isEqualTo("20261215");
        assertThat(s.getStandBy()).isZero();
        assertThat(s.getEquipmentName()).isEmpty();
        assertThat(s.getCreatedBy()).isEqualTo("2025001");
    }

    @Test
    @DisplayName("등록: 필수 값이 없으면 INVALID_PARAM")
    void insertRequired() throws Exception {
        mockMvc.perform(post("/schedule/my/insert").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"dateType\":0,\"startDate\":\"20261215\",\"service\":\"C01\",\"status\":\"등록\"}"))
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
    @DisplayName("수정: 본인의 스케쥴")
    void update() throws Exception {
        given(scheduleMapper.findByIdx(5L)).willReturn(saved(5L, MY_IDX, 0));
        given(scheduleMapper.update(any())).willReturn(1);

        mockMvc.perform(post("/schedule/my/update").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body(",\"idx\":5")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.idx").value(5));

        ArgumentCaptor<Schedule> captor = ArgumentCaptor.forClass(Schedule.class);
        verify(scheduleMapper).update(captor.capture());
        assertThat(captor.getValue().getUpdatedBy()).isEqualTo("2025001");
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
}
*/
