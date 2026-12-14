package com.operation.hub.dispatch724.model;

import java.util.List;

import lombok.Data;

/**
 * 724 CSE List 저장 요청 (JSON 본문 { date, list }). 그 날짜의 배정표(타입 + 엔지니어)를 화면의 행들로 바꾼다.
 * 행의 값(Region, Sub Region, Modality, Dispatch, 이름)은 서비스가 확인한다.
 */
@Data
public class CseListSaveRequest {

    // 배정 날짜 (yyyyMMdd). 운영일 당일만 저장할 수 있다. 비었거나 형식이 다르면 오늘 (CseListService.normalizeDate)
    private String date;

    private List<CseListRow> list;

    // 저장 응답 (JsonResponse 의 data): 배정한 엔지니어들의 idx (siemens_hr_data.idx). siemens_dispatch 에는 자체 idx 가 없다 (DutySaveRequest.Response 와 같은 방식)
    public record Response(List<Long> idxList) {}
}
