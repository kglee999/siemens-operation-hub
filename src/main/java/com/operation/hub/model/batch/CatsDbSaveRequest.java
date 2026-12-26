package com.operation.hub.model.batch;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// 52시간 CATSDB 수신 요청 (POST /api/cats-db 의 JSON body: { "start": "20261219", "end": "20261225", "list": [ { "COUNTER": ... }, ... ] })
@Getter
@Setter
@ToString
public class CatsDbSaveRequest {

    // RPA 가 조회한 기간의 시작일 / 종료일 yyyyMMdd. 이 기간의 기존 데이터를 지우고 목록을 넣는다
    @NotEmpty(message = "start is required")
    private String start;

    @NotEmpty(message = "end is required")
    private String end;

    // 받은 기간의 CATSDB 목록 (빈 목록은 서비스가 막는다)
    private List<@Valid CatsDb> list;
}
