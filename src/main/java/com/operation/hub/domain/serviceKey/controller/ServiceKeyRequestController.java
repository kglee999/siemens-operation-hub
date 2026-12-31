package com.operation.hub.domain.serviceKey.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.RequiredArgsConstructor;

/**
 * SK Request: Service Key 요청.
 * 화면만 있다. 목록은 임시 데이터이고, 조회(DB) / 저장은 이후 구현한다.
 */
@Controller
@RequestMapping("/service-key/request")
@RequiredArgsConstructor
public class ServiceKeyRequestController {

    // 화면
    @GetMapping
    public String page() {
        return "service-key/request";
    }

    // 목록: DB 조회를 구현하기 전까지 임시 데이터 (resources/data/service-key-request.json) 를 그대로 준다
    @GetMapping("/list")
    public ResponseEntity<Resource> list() {
        Resource json = new ClassPathResource("data/service-key-request.json");
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(json);
    }
}
