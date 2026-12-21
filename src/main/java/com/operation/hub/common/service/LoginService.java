package com.operation.hub.common.service;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.operation.hub.common.mapper.LoginMapper;
import com.operation.hub.model.principal.LoginVO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LoginService implements UserDetailsService {

    private final LoginMapper loginMapper;

    // 사번으로 로그인 사용자. 없으면 UsernameNotFoundException("NOT_MATCH_ID")
    @Override
    @Transactional(readOnly = true)
    public LoginVO loadUserByUsername(String pernr) throws UsernameNotFoundException {
        LoginVO loginVO = loginMapper.findByPernr(pernr);

        if (loginVO == null) {
            throw new UsernameNotFoundException("NOT_MATCH_ID");
        }
        return loginVO;
    }

    // 최종 로그인 일시
    @Transactional
    public void updateLastLoginDt(String pernr) {
        loginMapper.updateLastLoginDt(pernr);
    }
}
