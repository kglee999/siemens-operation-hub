package com.operation.hub.enums;

import lombok.Getter;

// 배치 작업 구분 (siemens_batch_job.type). CS Webtool OperationType.JOB_TYPE 과 같은 값
@Getter
public enum JobType {
    // Snowflake 장비 정보: siemens_main_db_source 수신 뒤 CFRM 반영 대기
    SNOW_FLAKE("SNOW_FLAKE"),
    // 52시간 CATSDB: siemens_catsdb 수신 뒤 가공정보(siemens_catsdb_stats) 반영 대기
    CATS_DB("CATS_DB");

    private final String code;

    JobType(String code) {
        this.code = code;
    }
}
