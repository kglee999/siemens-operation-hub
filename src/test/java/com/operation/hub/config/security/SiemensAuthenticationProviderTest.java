package com.operation.hub.config.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.operation.hub.common.service.LoginService;
import com.operation.hub.model.LoginVO;

// 로그인 확인 규칙: 사번이 있으면 로그인되고, 권한은 access_level 에서 나온다
class SiemensAuthenticationProviderTest {

    private final LoginService loginService = mock(LoginService.class);
    private final SiemensAuthenticationProvider provider = new SiemensAuthenticationProvider(loginService);

    private static UsernamePasswordAuthenticationToken request(String pernr) {
        return UsernamePasswordAuthenticationToken.unauthenticated(pernr, "x");
    }

    private void givenUser(String pernr, String accessLevel) {
        LoginVO u = new LoginVO();
        u.setPernr(pernr);
        u.setAccessLevel(accessLevel);
        given(loginService.loadUserByUsername(pernr)).willReturn(u);
    }

    private static Object[] authorities(Authentication auth) {
        return auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toArray();
    }

    @Test
    void 있는_사번은_로그인되고_최종_로그인_일시를_남긴다() {
        givenUser("2025001", "BAS");

        Authentication auth = provider.authenticate(request("2025001"));

        assertThat(auth.isAuthenticated()).isTrue();
        assertThat(auth.getName()).isEqualTo("2025001");
        assertThat(authorities(auth)).containsExactly("ROLE_BASIC");
        verify(loginService).updateLastLoginDt("2025001");
    }

    @Test
    void 관리자는_하위_권한을_모두_가진다() {
        givenUser("2025002", "ADM");

        assertThat(authorities(provider.authenticate(request("2025002"))))
            .containsExactlyInAnyOrder("ROLE_BASIC", "ROLE_ADVANCED", "ROLE_ADMIN");
    }

    @Test
    void access_level_이_없으면_Basic_으로_로그인된다() {
        givenUser("2025003", null);

        assertThat(authorities(provider.authenticate(request("2025003")))).containsExactly("ROLE_BASIC");
    }

    @Test
    void 없는_사번은_BadCredentialsException() {
        given(loginService.loadUserByUsername("9999999")).willThrow(new UsernameNotFoundException("NOT_MATCH_ID"));

        assertThatThrownBy(() -> provider.authenticate(request("9999999"))).isInstanceOf(BadCredentialsException.class);
        verify(loginService, never()).updateLastLoginDt("9999999");
    }
}
