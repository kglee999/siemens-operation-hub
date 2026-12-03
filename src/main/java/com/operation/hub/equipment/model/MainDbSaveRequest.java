package com.operation.hub.equipment.model;

import java.util.List;

import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// Snowflake 장비 정보 수신 요청 (POST /api/snowflake/main-db 의 JSON body: { "list": [ { "Equipment No": ... }, ... ] }). CS Webtool 의 OpMainDbListVO
@Getter
@Setter
@ToString
public class MainDbSaveRequest {

    // 장비 전체 목록 (빈 목록은 서비스가 막는다)
    private List<@Valid MainDb> list;
}
