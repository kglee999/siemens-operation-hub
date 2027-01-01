package com.operation.hub.domain.schedule.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.operation.hub.model.Notification;

// 기존 노티 매퍼: siemens_p58_viqmel 조회 (SQL: mybatis/mapper/schedule/NotificationMapper.xml)
@Mapper
public interface NotificationMapper {

    // 장비의 노티 (최근 생성일 순서, 최대 100건)
    List<Notification> findAllByEquipmentNo(String equipmentNo);

    // 노티 번호로 한 건 (스케쥴에 저장할 노티 정보). 없으면 null
    Notification findByNotificationNo(String notificationNo);
}
