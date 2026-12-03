package com.operation.hub.equipment.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

// 장비 정보 변경 이력 (siemens_main_db_change_log, 컬럼 단위). CS Webtool 의 OpMainDbChangeLogVO
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class MainDbChangeLog {

    // 변경된 장비번호
    private String equipmentNo;
    // 변경 컬럼 (DB 컬럼명: cse1_no)
    private String columnName;
    // 이전 값 (CFRM)
    private String oldValue;
    // 신규 값 (SOURCE)
    private String newValue;
    // 변경 경로 (JobType 의 code: SNOW_FLAKE)
    private String source;
    // 등록자
    private String createdBy;
}
