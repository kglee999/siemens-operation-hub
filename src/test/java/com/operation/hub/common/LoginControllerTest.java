package com.operation.hub.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.FormLoginRequestBuilder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.operation.hub.common.mapper.LoginMapper;
import com.operation.hub.config.SecurityConfig;
import com.operation.hub.enums.ErrorCode;
import com.operation.hub.model.principal.LoginVO;

// 로그인 / 로그아웃 / 주소별 권한 (SecurityConfig, SiemensAuthenticationProvider, LoginController).
// 사번만 확인한다 (비밀번호는 쓰지 않는다). DB 없이 돌도록 로그인 매퍼를 가짜로 바꾼다
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("로그인 (Spring Security)")
class LoginControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoginMapper loginMapper;

    private static LoginVO user(String pernr, String accessLevel) {
        LoginVO u = new LoginVO();
        u.setPernr(pernr);
        u.setKorName("홍길동");
        u.setAccessLevel(accessLevel);
        return u;
    }

    private static UsernamePasswordAuthenticationToken login(LoginVO u) {
        return UsernamePasswordAuthenticationToken.authenticated(u, null, u.getAuthorities());
    }

    // 로그인 화면이 보내는 폼 (login_id / login_pwd, CSRF 토큰 포함)
    private static FormLoginRequestBuilder loginForm(String pernr, String password) {
        return formLogin("/user/loginProcess").userParameter("login_id").passwordParam("login_pwd").user(pernr).password(password);
    }

    @Test
    @DisplayName("로그인 화면은 로그인 없이 열리고, 실패 코드면 ErrorCode 문구를 보여 준다")
    void loginPage() throws Exception {
        mockMvc.perform(get("/user/login"))
            .andExpect(status().isOk())
            .andExpect(view().name("user/login"))
            .andExpect(model().attribute("devMode", "local"))
            .andExpect(model().attributeDoesNotExist("errorMessage"));

        mockMvc.perform(get("/user/login").param("error", "LOGIN_NOT_MATCH"))
            .andExpect(model().attribute("errorMessage", ErrorCode.LOGIN_NOT_MATCH.getText()));

        // 정해진 코드가 아니면 문구를 보여 주지 않는다
        mockMvc.perform(get("/user/login").param("error", "<script>"))
            .andExpect(model().attributeDoesNotExist("errorMessage"));
    }

    @Test
    @DisplayName("로그인 없이 화면을 열면 로그인 화면으로, ajax 는 401")
    void notLoggedIn() throws Exception {
        mockMvc.perform(get("/admin/hr-table"))
            .andExpect(status().isFound())
            .andExpect(redirectedUrl("/user/login"));

        mockMvc.perform(get("/admin/hr-table/list").header("x-ajax-call", "true"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.message").value("UNAUTHORIZED"));
    }

    @Test
    @DisplayName("있는 사번이면 로그인되어 첫 화면으로 가고 최종 로그인 일시를 남긴다. 관리자(ADM)는 BASIC / ADVANCED / ADMIN")
    void login() throws Exception {
        given(loginMapper.findByPernr("2025001")).willReturn(user("2025001", "ADM"));

        mockMvc.perform(loginForm("2025001", "any"))
            .andExpect(redirectedUrl("/"))
            .andExpect(authenticated().withUsername("2025001").withRoles("BASIC", "ADVANCED", "ADMIN"));

        verify(loginMapper).updateLastLoginDt("2025001");
    }

    @Test
    @DisplayName("없는 사번이면 ?error=LOGIN_NOT_MATCH")
    void loginFailed() throws Exception {
        mockMvc.perform(loginForm("9999999", "any"))
            .andExpect(redirectedUrl("/user/login?error=LOGIN_NOT_MATCH"))
            .andExpect(unauthenticated());

        verify(loginMapper, never()).updateLastLoginDt(anyString());
    }

    // 세션 목록은 테스트끼리 공유되므로 다른 테스트가 쓰지 않는 사번으로 확인한다
    @Test
    @DisplayName("한 사번은 한 곳에서만 로그인된다: 다른 곳에서 로그인하면 먼저 로그인한 세션이 끊긴다 (화면은 로그인 화면으로, ajax 는 401)")
    void secondLoginExpiresFirst() throws Exception {
        given(loginMapper.findByPernr("2025009")).willReturn(user("2025009", "BAS"));

        MockHttpSession first = loginSession("2025009");
        MockHttpSession second = loginSession("2025009");

        mockMvc.perform(get("/user/login").session(first))
            .andExpect(redirectedUrl("/user/login"));
        assertThat(first.isInvalid()).isTrue();

        // 나중에 로그인한 세션은 그대로다 (로그인한 사용자가 로그인 화면을 열면 첫 화면으로 간다)
        mockMvc.perform(get("/user/login").session(second))
            .andExpect(redirectedUrl("/"));

        loginSession("2025009");
        mockMvc.perform(get("/admin/hr-table/list").header("x-ajax-call", "true").session(second))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.message").value("UNAUTHORIZED"));
    }

    // 로그인하고 그 세션을 돌려준다
    private MockHttpSession loginSession(String pernr) throws Exception {
        MvcResult result = mockMvc.perform(loginForm(pernr, "any"))
            .andExpect(redirectedUrl("/"))
            .andExpect(authenticated())
            .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    @Test
    @DisplayName("일반 사용자는 /admin/** 을 열 수 없다 (ajax 는 403 JSON)")
    void userCannotOpenAdmin() throws Exception {
        LoginVO u = user("2025001", "BAS");

        mockMvc.perform(get("/admin/hr-table").with(authentication(login(u))))
            .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/hr-table/list").header("x-ajax-call", "true").with(authentication(login(u))))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.message").value("FORBIDDEN"));
    }

    @Test
    @WithMockUser(roles = "BASIC")
    @DisplayName("로그아웃: POST /logout → /user/logout → 로그인 화면. CSP / iframe 금지 헤더")
    void logoutAndHeaders() throws Exception {
        mockMvc.perform(logout("/logout"))
            .andExpect(redirectedUrl("/user/logout"))
            .andExpect(unauthenticated());

        mockMvc.perform(get("/user/logout"))
            .andExpect(redirectedUrl("/user/login"));

        mockMvc.perform(get("/user/login"))
            .andExpect(header().string("X-Frame-Options", "DENY"))
            .andExpect(header().string("Content-Security-Policy", SecurityConfig.CONTENT_SECURITY_POLICY));
    }
}
