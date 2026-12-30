package com.operation.hub.enums;

import lombok.Getter;

// 배치 구분 (siemens_batch_log.batch_type). CS Webtool OperationType.BATCH_TYPE 과 같은 값
@Getter
public enum BatchType {
    // Snowflake 장비 정보 수신 (siemens_main_db_source)
    MAIN_DB_SOURCE("MAIN_DB_SOURCE"),
    // 수신 장비 정보를 CFRM 에 반영 (siemens_main_db_cfrm)
    MAIN_DB_CFRM("MAIN_DB_CFRM"),
    // RPA 52시간 CATSDB 원천 데이터 수신 (siemens_catsdb)
    CATS_DB("CATS_DB"),
    // 수신 CATSDB 의 근무시간을 계산해 가공정보에 반영 (siemens_catsdb_stats)
    CATS_DB_STATS("CATS_DB_STATS"),
    // RUH 관련 UI 정보 수신 (siemens_ui_master)
    UI_MASTER("UI_MASTER"),
    // 기존 노티 정보 수신 (siemens_p58_viqmel)
    P58_VIQMEL("P58_VIQMEL");

    private final String code;

    BatchType(String code) {
        this.code = code;
    }
}
