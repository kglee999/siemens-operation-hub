package com.operation.hub.domain.ruh.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.RequiredArgsConstructor;

/**
 * RUH Triggering: RUH 요청.
 * 화면만 있다. 조회(DB) / 저장은 이후 구현한다.
 */
@Controller
@RequestMapping("/ruh/triggering")
@RequiredArgsConstructor
public class RuhTriggeringController {

    // 화면
    @GetMapping
    public String page() {
        return "ruh/triggering";
    }
}
