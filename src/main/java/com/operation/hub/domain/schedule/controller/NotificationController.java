package com.operation.hub.domain.schedule.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.operation.hub.domain.schedule.service.NotificationService;
import com.operation.hub.model.Notification;
import com.operation.hub.model.response.JsonResponse;

import lombok.RequiredArgsConstructor;

// 기존 노티 조회 공통 (assets/js/siemens-notification.js). 로그인한 사용자(Basic)는 모두 쓸 수 있다
@Controller
@RequestMapping("/schedule/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    // 장비의 기존 노티 (P58 VIQMEL)
    @GetMapping("/list")
    public ResponseEntity<JsonResponse<List<Notification>>> list(@RequestParam String equipmentNo) {

        List<Notification> list = notificationService.findAllByEquipmentNo(equipmentNo);
        return ResponseEntity.ok(new JsonResponse<>(list));
    }
}
