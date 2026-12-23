package com.operation.hub.model.batch;

import java.util.List;

import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// 52시간 CATSDB 수신 요청 (POST /api/catsDb 의 JSON body: { "list": [ { "COUNTER": ... }, ... ] })
@Getter
@Setter
@ToString
public class CatsDbSaveRequest {

    // 받은 기간의 CATSDB 목록 (빈 목록은 서비스가 막는다)
    private List<@Valid CatsDb> list;
}
