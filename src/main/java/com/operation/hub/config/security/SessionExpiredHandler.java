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
import org.springframework.security.web.csrf.InvalidCsrfTokenException;
import org.springframework.security.web.csrf.MissingCsrfTokenException;

import com.operation.hub.enums.ServiceResult;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 세션 만료(로그인 안 됨) / 권한 없음 처리.
 * <ul>
 *   <li>일반 화면 요청: 로그인 화면으로 이동한다 (Spring Security 기본 동작).</li>
 *   <li>ajax 요청: 이동시키지 않고 <b>401</b> 과 JSON 을 돌려준다.
 *       로그인 화면으로 이동시키면 ajax 는 그 HTML 을 정상 응답으로 받아 버리기 때문이다.
 *       화면 쪽은 siemens.js 가 401 을 받으면 "세션이 만료되었습니다" 알림 후 로그인 화면으로 보낸다.</li>
 *   <li>ajax 요청의 권한 없음: <b>403</b> 과 JSON. siemens.js 가 응답의 안내 문구를 알림으로 띄운다.</li>
 * </ul>
 * ajax 요청은 siemens.js 가 모든 호출에 붙이는 헤더(x-ajax-call: true, X-Requested-With: XMLHttpRequest)로 구분한다.
 * <p>
 * 세션이 만료된 뒤의 POST 는 CSRF 토큰이 함께 사라져 403(권한 없음)으로 떨어지는데, 이것도 세션 만료이므로 401 로 알린다.
 * 세션은 살아 있는데 CSRF 토큰이 맞지 않는 경우(다른 탭에서 다시 로그인한 뒤의 오래된 화면)는 403 이고, 화면을 새로 고치라고 안내한다.
 * 그 밖의 403(권한 부족)은 그대로 403 이다.
 * <p>
 * JSON 은 공통 응답(JsonResponse)과 같은 모양이다: { "result": false, "message": "UNAUTHORIZED" | "FORBIDDEN", "data": 안내 문구 }
 */
public class SessionExpiredHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    public static final String AJAX_HEADER = "x-ajax-call";

    private static final String SESSION_EXPIRED = "세션이 만료되었습니다. 다시 로그인해 주세요.";
    private static final String FORBIDDEN = "권한이 없습니다.";
    private static final String INVALID_CSRF = "화면이 오래되어 요청을 처리할 수 없습니다. 화면을 새로 고친 뒤 다시 시도해 주세요.";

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

    public static boolean isAjax(HttpServletRequest request) {
        return "true".equalsIgnoreCase(request.getHeader(AJAX_HEADER))
                || "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"));
    }

    // 공통 응답(JsonResponse) 모양의 JSON 을 쓴다. 문구는 이 클래스의 고정 문구만 넣으므로 따로 이스케이프하지 않는다
    private static void write(HttpServletResponse response, HttpStatus status, ServiceResult result, String text) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"result\":false,\"message\":\"" + result.name() + "\",\"data\":\"" + text + "\"}");
    }
}
