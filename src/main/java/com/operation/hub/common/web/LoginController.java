package com.operation.hub.common.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.operation.hub.config.SecurityConfig;
import com.operation.hub.enums.ErrorCode;
import com.operation.hub.model.principal.LoginVO;

@Controller
public class LoginController {

    @Value("${server.dev.mode}")
    private String devMode;

    // 첫 화면: My Schedule 로
    @GetMapping("/")
    public String home() {
        return "redirect:/schedule/my";
    }

    // 로그인 화면. 이미 로그인했으면 첫 화면으로. 사번 / 비밀번호 입력은 local 에서만 보인다 (CS Webtool 과 같다)
    // 로그인 실패면 ?error=LOGIN_NOT_MATCH (SecurityLoginFailHandler) 로 와서 그 ErrorCode 의 문구를 보여 준다
    @GetMapping(SecurityConfig.LOGIN_URL)
    public String login(@RequestParam(required = false) String error, @AuthenticationPrincipal LoginVO loginVO, Model model) {

        if (loginVO != null) {
            return "redirect:/";
        }
        if (ErrorCode.LOGIN_NOT_MATCH.name().equals(error)) {
            model.addAttribute("errorMessage", ErrorCode.LOGIN_NOT_MATCH.getText());
        }

        model.addAttribute("devMode", devMode);
        return "user/login";
    }

    // 로그아웃 뒤: 로그인 화면으로
    @GetMapping(SecurityConfig.LOGOUT_SUCCESS_URL)
    public String logout() {
        return "redirect:" + SecurityConfig.LOGIN_URL;
    }
}
