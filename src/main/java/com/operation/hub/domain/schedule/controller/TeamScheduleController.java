package com.operation.hub.domain.schedule.controller;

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
 * Team Schedule: 전체 사용자의 스케쥴 (siemens_schedule).
 * 조회는 Advanced 이상, 등록 / 수정은 Admin.
 * 화면만 있다. 목록은 임시 데이터이고, 조회(DB) / 저장은 이후 구현한다.
 */
@Controller
@RequestMapping("/schedule/team")
@RequiredArgsConstructor
public class TeamScheduleController {

    // 화면
    @GetMapping
    @PreAuthorize("principal.isAdvanced()")
    public String page() {
        return "schedule/team-schedule";
    }

    // 목록: DB 조회를 구현하기 전까지 임시 데이터 (resources/data/team-schedule.json) 를 그대로 준다
    @GetMapping("/list")
    @PreAuthorize("principal.isAdvanced()")
    public ResponseEntity<Resource> list() {
        Resource json = new ClassPathResource("data/team-schedule.json");
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(json);
    }
}
