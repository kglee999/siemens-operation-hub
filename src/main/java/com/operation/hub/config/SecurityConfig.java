package com.operation.hub.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import com.operation.hub.config.security.SessionExpiredHandler;

/**
 * Spring Security 설정.
 * 지금은 로그인(Entra ID SSO)을 붙이기 전이라 모든 주소를 열어 둔다. 퍼블(샘플) 화면이 로그인 없이 열려야 하기 때문이다.
 * 로그인을 붙일 때 여기서 인증이 필요한 주소와 oauth2Login 을 설정한다.
 * CSRF 보호는 기본값(켜짐) 그대로다: include/head.jsp 의 _csrf 메타 값을 siemens.fetch 가 헤더로 보낸다.
 * <p>
 * 세션 만료: 세션 유지 시간은 application.yml 의 server.servlet.session.timeout.
 * 만료된 뒤의 요청은 {@link SessionExpiredHandler} 가 처리한다 (화면 요청은 로그인 화면으로 이동, ajax 요청은 401).
 */
@Configuration
public class SecurityConfig {

    /** 로그인 화면 주소 (contextPath 제외). siemens.js 의 siemens.config.loginUrl 과 같아야 한다 */
    public static final String LOGIN_URL = "/login";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        SessionExpiredHandler sessionExpired = new SessionExpiredHandler(LOGIN_URL);

        http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            // 외부 시스템이 세션 없이 부르는 API 는 CSRF 검사에서 뺀다 (CS Webtool 과 같다). 각 API 가 자체 인증을 한다 (SnowflakeController)
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(sessionExpired)
                .accessDeniedHandler(sessionExpired));
        return http.build();
    }
}
