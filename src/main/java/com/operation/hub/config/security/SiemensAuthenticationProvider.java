package com.operation.hub.config.security;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.operation.hub.common.service.LoginService;
import com.operation.hub.model.principal.LoginVO;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SiemensAuthenticationProvider implements AuthenticationProvider {

    private final LoginService loginService;

    public SiemensAuthenticationProvider(LoginService loginService) {
        this.loginService = loginService;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String pernr = String.valueOf(authentication.getPrincipal());

        LoginVO loginVO;
        try {
            loginVO = loginService.loadUserByUsername(pernr);
        } catch (UsernameNotFoundException e) {
            log.error("Username not found");
            throw new BadCredentialsException("NOT_MATCH_ID");
        }

        loginService.updateLastLoginDt(loginVO.getPernr());
        return UsernamePasswordAuthenticationToken.authenticated(loginVO, null, loginVO.getAuthorities());
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
