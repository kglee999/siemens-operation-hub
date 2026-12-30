package com.operation.hub.config.security;

import com.operation.hub.enums.ServiceResult;
import com.operation.hub.model.response.JsonResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.csrf.InvalidCsrfTokenException;
import org.springframework.security.web.csrf.MissingCsrfTokenException;
import org.springframework.security.web.session.SessionInformationExpiredEvent;
import org.springframework.security.web.session.SessionInformationExpiredStrategy;

import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

// 세션 만료 처리
public class SessionExpiredHandler implements AuthenticationEntryPoint, AccessDeniedHandler, SessionInformationExpiredStrategy {

    public static final String AJAX_HEADER = "x-ajax-call";

    private static final String SESSION_EXPIRED = "세션이 만료되었습니다. 다시 로그인해 주세요.";
    private static final String FORBIDDEN = "권한이 없습니다.";
    private static final String INVALID_CSRF = "화면이 오래되어 요청을 처리할 수 없습니다. 화면을 새로 고친 뒤 다시 시도해 주세요.";

    private static final ObjectMapper mapper = new ObjectMapper();

    private final String loginUrl;
    private final AuthenticationEntryPoint loginRedirect;
    private final AccessDeniedHandler defaultDenied = new AccessDeniedHandlerImpl();

    public SessionExpiredHandler(String loginUrl) {
        this.loginUrl = loginUrl;
        this.loginRedirect = new LoginUrlAuthenticationEntryPoint(loginUrl);
    }

    /** 로그인이 필요한 주소를 로그인 없이(세션 만료 포함) 불렀을 때 */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException e)
            throws IOException, ServletException {
        if (isAjax(request)) {
            write(response, HttpStatus.UNAUTHORIZED, ServiceResult.UNAUTHORIZED, SESSION_EXPIRED);
        } else {
            loginRedirect.commence(request, response, e);
        }
    }

    /** 접근이 거부됐을 때 (권한 부족, CSRF 토큰 오류) */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException e)
            throws IOException, ServletException {
        if (!isAjax(request)) {
            defaultDenied.handle(request, response, e);
        } else if (e instanceof MissingCsrfTokenException) {
            write(response, HttpStatus.UNAUTHORIZED, ServiceResult.UNAUTHORIZED, SESSION_EXPIRED);
        } else if (e instanceof InvalidCsrfTokenException) {
            write(response, HttpStatus.FORBIDDEN, ServiceResult.FORBIDDEN, INVALID_CSRF);
        } else {
            write(response, HttpStatus.FORBIDDEN, ServiceResult.FORBIDDEN, FORBIDDEN);
        }
    }

    // 같은 사번이 다른 곳에서 로그인해 끊긴 세션으로 요청했을 때
    @Override
    public void onExpiredSessionDetected(SessionInformationExpiredEvent event) throws IOException {
        HttpServletRequest request = event.getRequest();
        HttpServletResponse response = event.getResponse();

        if (isAjax(request)) {
            write(response, HttpStatus.UNAUTHORIZED, ServiceResult.UNAUTHORIZED, SESSION_EXPIRED);
        } else {
            response.sendRedirect(request.getContextPath() + loginUrl);
        }
    }

    // AJAX 요청인지 확인
    public static boolean isAjax(HttpServletRequest request) {
        return "true".equalsIgnoreCase(request.getHeader(AJAX_HEADER)) || "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"));
    }

    // 공통 응답(JsonResponse)을 JSON 으로 쓴다 (showcle 의 RestAuthenticationFailuerHandler 와 같은 방식)
    private static void write(HttpServletResponse response, HttpStatus status, ServiceResult result, String text) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        JsonResponse<String> res = new JsonResponse<>(false, result.name(), text);
        response.getWriter().write(mapper.writeValueAsString(res));
    }
}
