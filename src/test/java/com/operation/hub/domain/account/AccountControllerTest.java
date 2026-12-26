package com.operation.hub.domain.account;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.operation.hub.common.service.CodeService;

// 계정 등록 요청 팝업. DB 없이 돌도록 공통 코드를 가짜로 바꾼다
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("계정 정보 팝업")
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CodeService codeService;

    @Test
    @DisplayName("팝업은 로그인 없이 열린다")
    void form() throws Exception {
        mockMvc.perform(get("/account/form").param("mode", "request").header("x-ajax-call", "true"))
            .andExpect(status().isOk())
            .andExpect(view().name("account/account-form"))
            .andExpect(model().attributeExists("companyCodes", "roleCodes", "teamList", "regionList", "subRegionList", "mainModalityList", "subModalityList"));
    }
}
