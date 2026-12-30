package com.operation.hub.model.batch;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// 기존 노티 정보(P58 VIQMEL) 수신 요청 (POST /api/p58-viqmel 의 JSON body: { "list": [ { "QMNUM": ... }, ... ] })
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
public class P58ViqmelSaveRequest {

    // 전체 목록 (빈 목록은 서비스가 막는다)
    private List<@Valid P58Viqmel> list;
}
