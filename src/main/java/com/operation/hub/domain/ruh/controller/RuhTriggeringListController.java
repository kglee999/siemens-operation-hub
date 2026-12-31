package com.operation.hub.domain.ruh.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.RequiredArgsConstructor;

/**
 * RUH Triggering List: RUH 요청 목록.
 * 조회와 Admin Check 변경 모두 Advanced 이상.
 * 화면만 있다. 목록은 임시 데이터이고, 조회(DB) / 저장은 이후 구현한다.
 */
@Controller
@RequestMapping("/ruh/triggering-list")
@RequiredArgsConstructor
public class RuhTriggeringListController {

    // 화면
    @GetMapping
    @PreAuthorize("principal.isAdvanced()")
    public String page() {
        return "ruh/triggering-list";
    }

    // 목록: DB 조회를 구현하기 전까지 임시 데이터 (resources/data/ruh-triggering.json) 를 그대로 준다
    @GetMapping("/list")
    @PreAuthorize("principal.isAdvanced()")
    public ResponseEntity<Resource> list() {
        Resource json = new ClassPathResource("data/ruh-triggering.json");
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(json);
    }
}
