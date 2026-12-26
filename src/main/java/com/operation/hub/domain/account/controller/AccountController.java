package com.operation.hub.domain.account.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.operation.hub.common.service.CodeService;
import com.operation.hub.enums.HrType;

import lombok.RequiredArgsConstructor;

/**
 * 계정 정보 팝업: 계정 등록 요청 (로그인 화면), My Account (사이드 메뉴).
 * 로그인 화면에서도 열리므로 SecurityConfig 에서 로그인 없이 허용한다.
 * 계정 등록 요청 처리는 메일 서비스가 생기면 구현한다.
 */
@Controller
@RequestMapping("/account")
@RequiredArgsConstructor
public class AccountController {

    private final CodeService codeService;

    // 팝업. mode=request 이면 계정 등록 요청, 없으면 My Account
    @GetMapping("/form")
    public String form(Model model) {

        model.addAttribute("companyCodes", codeService.findCodeList("COMPANY"));
        model.addAttribute("roleCodes", codeService.findCodeList("ROLE"));
        model.addAttribute("teamList", HrType.TEAM.values());
        model.addAttribute("regionList", HrType.REGION.values());
        model.addAttribute("subRegionList", HrType.SUB_REGION.values());
        model.addAttribute("mainModalityList", HrType.MODALITY.mainList());
        model.addAttribute("subModalityList", HrType.MODALITY.subList());
        return "account/account-form";
    }
}