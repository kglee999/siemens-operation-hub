package com.operation.hub.domain.schedule.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.operation.hub.domain.schedule.mapper.NotificationMapper;
import com.operation.hub.model.Notification;
import com.operation.hub.util.StringUtil;

import lombok.RequiredArgsConstructor;

// 기존 노티 조회 (siemens_p58_viqmel)
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationMapper notificationMapper;

    @Transactional(readOnly = true)
    public List<Notification> findAllByEquipmentNo(String equipmentNo) {
        String trimmedNo = StringUtil.trim(equipmentNo);
        return notificationMapper.findAllByEquipmentNo(trimmedNo);
    }
}
