package com.operation.hub.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 설정.
 * 지금은 로그인(Entra ID SSO)을 붙이기 전이라 모든 주소를 열어 둔다. 퍼블(샘플) 화면이 로그인 없이 열려야 하기 때문이다.
 * 로그인을 붙일 때 여기서 인증이 필요한 주소와 oauth2Login 을 설정한다.
 * CSRF 보호는 기본값(켜짐) 그대로다: include/head.jsp 의 _csrf 메타 값을 siemens.fetch 가 헤더로 보낸다.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}
