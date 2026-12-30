package com.operation.hub.model.batch;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// RUH 관련 UI 정보 수신 요청 (POST /api/ui-master 의 JSON body: { "list": [ { "UI Number / Project Info": ... }, ... ] })
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
public class UiMasterSaveRequest {

    // 전체 목록 (빈 목록은 서비스가 막는다)
    private List<@Valid UiMaster> list;
}
