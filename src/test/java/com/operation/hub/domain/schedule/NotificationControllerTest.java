package com.operation.hub.domain.schedule;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.operation.hub.domain.schedule.mapper.NotificationMapper;
import com.operation.hub.model.Notification;

// 기존 노티 조회 (NotificationController, /schedule/notification). DB 없이 돌도록 매퍼를 가짜로 바꾼다
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "BASIC")
@DisplayName("기존 노티 조회")
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationMapper notificationMapper;

    @Test
    @DisplayName("장비 번호로 찾아 화면(siemens-notification.js)이 읽는 이름으로 돌려준다")
    void list() throws Exception {
        Notification noti = new Notification();
        noti.setNotificationNo("600005817551");
        noti.setDescription("Table Problem");
        noti.setCreationDate("20260415");
        given(notificationMapper.findAllByEquipmentNo("1037558130")).willReturn(List.of(noti));

        mockMvc.perform(get("/schedule/notification/list").param("equipmentNo", " 1037558130 "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].notificationNo").value("600005817551"))
                .andExpect(jsonPath("$.data[0].description").value("Table Problem"))
                .andExpect(jsonPath("$.data[0].creationDateText").value("2026-04-15"));
    }

    @Test
    @DisplayName("장비 번호가 없으면 400")
    void needsEquipmentNo() throws Exception {
        mockMvc.perform(get("/schedule/notification/list")).andExpect(status().isBadRequest());

        verify(notificationMapper, never()).findAllByEquipmentNo(any());
    }

    @Test
    @WithAnonymousUser
    @DisplayName("로그인하지 않은 ajax 요청은 401")
    void needsLogin() throws Exception {
        mockMvc.perform(get("/schedule/notification/list").header("x-ajax-call", "true").param("equipmentNo", "1"))
                .andExpect(status().isUnauthorized());
    }
}
