package com.operation.hub.domain.dispatch.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.RequiredArgsConstructor;

/**
 * CSE Dispatch History.
 * 화면만 있다. 목록은 임시 데이터이고, 조회(DB) / 저장은 이후 구현한다.
 */
@Controller
@RequestMapping("/dispatch/history")
@RequiredArgsConstructor
public class DispatchHistoryController {

    // 화면
    @GetMapping
    public String page() {
        return "dispatch/history";
    }

    // 목록: DB 조회를 구현하기 전까지 임시 데이터 (resources/data/dispatch-history.json) 를 그대로 준다
    @GetMapping("/list")
    public ResponseEntity<Resource> list() {
        Resource json = new ClassPathResource("data/dispatch-history.json");
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(json);
    }
}
