package com.operation.hub.config.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/** 세션 만료 / 권한 없음 처리: 화면 요청은 로그인 화면으로, ajax 요청은 401 / 403 과 공통 응답(JsonResponse) 모양의 JSON */
@SpringBootTest
@AutoConfigureMockMvc
class SessionExpiredHandlerTest {

    private final SessionExpiredHandler handler = new SessionExpiredHandler("/user/login");

    @Autowired
    MockMvc mvc;

    private static MockHttpServletRequest ajax() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/adm/user/list");
        request.addHeader("x-ajax-call", "true");
        return request;
    }

    @Test
    void 화면_요청은_로그인_화면으로_이동한다() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        handler.commence(new MockHttpServletRequest("GET", "/adm/user"), response, new InsufficientAuthenticationException("x"));

        assertThat(response.getStatus()).isEqualTo(302);
        assertThat(response.getRedirectedUrl()).endsWith("/user/login");
    }

    @Test
    void ajax_요청은_이동하지_않고_401_을_돌려준다() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        handler.commence(ajax(), response, new InsufficientAuthenticationException("x"));

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getRedirectedUrl()).isNull();
        assertThat(response.getContentType()).startsWith("application/json");
        assertThat(response.getContentAsString()).contains("\"result\":false", "\"message\":\"UNAUTHORIZED\"", "세션이 만료되었습니다");
    }

    @Test
    void X_Requested_With_헤더만_있어도_ajax_로_본다() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Requested-With", "XMLHttpRequest");

        assertThat(SessionExpiredHandler.isAjax(request)).isTrue();
        assertThat(SessionExpiredHandler.isAjax(new MockHttpServletRequest())).isFalse();
    }

    @Test
    void ajax_의_권한_부족은_403_이다() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        handler.handle(ajax(), response, new AccessDeniedException("x"));

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentAsString()).contains("\"message\":\"FORBIDDEN\"", "권한이 없습니다");
    }

    @Test
    void 세션은_있는데_CSRF_토큰이_틀린_ajax_는_403_이고_새로고침을_안내한다() throws Exception {
        mvc.perform(post("/sample/data/home").header("x-ajax-call", "true").with(csrf().useInvalidToken()))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.result").value(false))
            .andExpect(jsonPath("$.message").value("FORBIDDEN"))
            .andExpect(jsonPath("$.data").value(org.hamcrest.Matchers.containsString("새로 고친")));
    }

    /** 실제 필터 체인: 세션이 만료되어 CSRF 토큰이 없는 ajax POST 는 403 이 아니라 401 */
    @Test
    void 세션이_없는_ajax_POST_는_401_이다() throws Exception {
        mvc.perform(post("/sample/data/home").header("x-ajax-call", "true"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.result").value(false))
            .andExpect(jsonPath("$.message").value("UNAUTHORIZED"))
            .andExpect(jsonPath("$.data").value("세션이 만료되었습니다. 다시 로그인해 주세요."));
    }

    /** 세션이 살아 있으면(CSRF 토큰이 맞으면) 필터를 그대로 통과한다 */
    @Test
    @WithMockUser(roles = "BASIC")
    void 세션이_있는_ajax_POST_는_막지_않는다() throws Exception {
        int status = mvc.perform(post("/sample/data/home").header("x-ajax-call", "true").with(csrf()))
            .andReturn().getResponse().getStatus();

        assertThat(status).isNotIn(401, 403);
    }
}
