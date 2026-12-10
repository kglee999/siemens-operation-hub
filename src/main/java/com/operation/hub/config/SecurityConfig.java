package com.operation.hub.config;

import com.operation.hub.common.service.LoginService;
import com.operation.hub.config.security.SecurityLoginFailHandler;
import com.operation.hub.config.security.SessionExpiredHandler;
import com.operation.hub.config.security.SiemensAuthenticationProvider;
import com.operation.hub.enums.Role;
import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    public static final String LOGIN_URL = "/user/login";
    public static final String LOGIN_PROCESS_URL = "/user/loginProcess";
    public static final String LOGOUT_SUCCESS_URL = "/user/logout";

    public static final String CONTENT_SECURITY_POLICY = "default-src 'self'; "
            + "script-src 'self' 'unsafe-inline'; "
            + "style-src 'self' 'unsafe-inline'; "
            + "img-src 'self' data:; "
            + "object-src 'none'; "
            + "base-uri 'self'; "
            + "form-action 'self'; "
            + "frame-ancestors 'none'";

    @Value("${server.dev.mode}")
    private String devMode;

    @Autowired
    private LoginService loginService;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            // CSRF 설정
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
            // 인증 설정
            .authorizeHttpRequests(auth -> auth
                    .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.INCLUDE, DispatcherType.ERROR).permitAll()
                    .requestMatchers(LOGIN_URL, LOGOUT_SUCCESS_URL, "/api/**", "/sample/**").permitAll()
                    .requestMatchers("/admin/**").hasRole(Role.ROLE_ADMIN.getRoleName())
                    .anyRequest().hasRole(Role.ROLE_BASIC.getRoleName()))
            // FORM LOGIN
            .formLogin(form -> form
                    .loginPage(LOGIN_URL)
                    .usernameParameter("login_id")
                    .passwordParameter("login_pwd")
                    .loginProcessingUrl(LOGIN_PROCESS_URL)
                    .defaultSuccessUrl("/", true)
                    .failureHandler(new SecurityLoginFailHandler()))
            // LOGOUT
            .logout(logout -> logout
                    .logoutUrl("/logout")
                    .logoutSuccessUrl(LOGOUT_SUCCESS_URL)
                    .deleteCookies("JSESSIONID")
                    .invalidateHttpSession(true))
            // EXCEPTION HANDLING
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(new SessionExpiredHandler(LOGIN_URL))
                .accessDeniedHandler(new SessionExpiredHandler(LOGIN_URL)))
            // SESSION MANAGEMENT
            .sessionManagement(session -> session
                .maximumSessions(1)
                .maxSessionsPreventsLogin(true)
                .expiredUrl(LOGIN_URL))
            // HEADER 설정 ( CSP )
            .headers(headers -> {
                headers
                    .contentSecurityPolicy(csp -> csp.policyDirectives(CONTENT_SECURITY_POLICY))
                    .frameOptions(frame -> frame.deny());

                // HSTS 는 개발 / 운영 서버에서만 (브라우저는 https 응답의 이 헤더만 따른다)
                if ("local".equalsIgnoreCase(devMode)) {
                    headers.httpStrictTransportSecurity(hsts -> hsts.disable());
                } else {
                    headers.httpStrictTransportSecurity(hsts -> hsts.includeSubDomains(true).maxAgeInSeconds(31536000));
                }
            })
            // 로그인 프로바이더 설정
            .authenticationProvider(new SiemensAuthenticationProvider(loginService));
        return http.build();
    }

    // 동시 세션 수 제한이 세션 종료(만료, 로그아웃)를 알 수 있도록 세션 이벤트를 Spring 에 전달한다
    @Bean
    HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    // 로그인 프로바이더
    @Bean
    public AuthenticationProvider siemensAuthenticationProvider() {
        return new SiemensAuthenticationProvider(loginService);
    }

    // 시큐리티 예외 처리
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) ->web.ignoring().requestMatchers("/assets/**", "/favicon.ico", "/error");
    }
}