package com.operation.hub.config.security;

import com.operation.hub.config.SecurityConfig;
import com.operation.hub.enums.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import java.io.IOException;

@Slf4j
public class SecurityLoginFailHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {

        log.warn("[인증] 로그인 실패 - type={}", exception.getClass().getSimpleName());
        response.sendRedirect(request.getContextPath() + SecurityConfig.LOGIN_URL + "?error=" + ErrorCode.LOGIN_NOT_MATCH.name());
    }
}
