package com.operation.hub.config.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.csrf.MissingCsrfTokenException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 세션 만료(로그인 안 됨) 처리.
 * <ul>
 *   <li>일반 화면 요청: 로그인 화면으로 이동한다 (Spring Security 기본 동작).</li>
 *   <li>ajax 요청: 이동시키지 않고 <b>401</b> 과 JSON 을 돌려준다.
 *       로그인 화면으로 이동시키면 ajax 는 그 HTML 을 정상 응답으로 받아 버리기 때문이다.
 *       화면 쪽은 siemens.js 가 401 을 받으면 "세션이 만료되었습니다" 알림 후 로그인 화면으로 보낸다.</li>
 * </ul>
 * ajax 요청은 siemens.js 가 모든 호출에 붙이는 헤더(x-ajax-call: true, X-Requested-With: XMLHttpRequest)로 구분한다.
 * <p>
 * 세션이 만료된 뒤의 POST 는 CSRF 토큰이 함께 사라져 403(권한 없음)으로 떨어지는데, 이것도 세션 만료이므로 401 로 알린다.
 * 그 밖의 403(권한 부족)은 그대로 403 이다.
 */
public class SessionExpiredHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    public static final String AJAX_HEADER = "x-ajax-call";

    private static final String SESSION_EXPIRED = "세션이 만료되었습니다. 다시 로그인해 주세요.";
    private static final String FORBIDDEN = "권한이 없습니다.";

    private final AuthenticationEntryPoint loginRedirect;
    private final AccessDeniedHandler defaultDenied = new AccessDeniedHandlerImpl();

    /** @param loginUrl 로그인 화면 주소 (contextPath 제외). siemens.js 의 siemens.config.loginUrl 과 같아야 한다 */
    public SessionExpiredHandler(String loginUrl) {
        this.loginRedirect = new LoginUrlAuthenticationEntryPoint(loginUrl);
    }

    /** 로그인이 필요한 주소를 로그인 없이(세션 만료 포함) 불렀을 때 */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException e)
            throws IOException, ServletException {
        if (isAjax(request)) {
            write(response, HttpStatus.UNAUTHORIZED, SESSION_EXPIRED);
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
            write(response, HttpStatus.UNAUTHORIZED, SESSION_EXPIRED);
        } else {
            write(response, HttpStatus.FORBIDDEN, FORBIDDEN);
        }
    }

    public static boolean isAjax(HttpServletRequest request) {
        return "true".equalsIgnoreCase(request.getHeader(AJAX_HEADER))
                || "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"));
    }

    private static void write(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"result\":\"N\",\"message\":\"" + message + "\"}");
    }
}
