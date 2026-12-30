package com.operation.hub.model;

import com.operation.hub.util.DateUtil;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// 기존 노티 한 건 (siemens_p58_viqmel 조회용). API 로 받는 값은 model/batch/P58Viqmel
@Getter
@Setter
@ToString
public class Notification {

    private String notificationNo;
    private String equipmentNo;
    private String serialNo;
    private String description;
    // 생성일 (yyyyMMdd)
    private String creationDate;

    // 화면에 보이는 생성일 (yyyy-MM-dd)
    public String getCreationDateText() {
        return DateUtil.toInputDate(creationDate);
    }
}
