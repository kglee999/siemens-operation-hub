package com.operation.hub.model;

import java.util.List;

import lombok.Data;

/**
 * 724 CSE Dispatch 의 Available CSE List 한 행 (연락할 사람).
 */
@Data
public class DispatchEngineer {

    // 사번
    private String pernr;
    // 이름 (영문)
    private String name;
    // 이름 (한글)
    private String korName;
    // 공통 코드 ROLE 의 이름 (Staff / Manager)
    private String roleNm;
    private String mobile;
    // 이번 주(토 ~ 금)의 근무시간 / 연장근무시간 합계 (siemens_catsdb_stats). 자료가 없으면 0
    private double workHour;
    private double extraHour;
    // 첫 번째 CSE 의 Manager 인지 (목록의 마지막 행, Escalation 대상)
    private boolean manager;

    // 조회 응답 (JsonResponse 의 data). dispatchType: Dispatch 방법의 이름 (Rotation / Responsible CSE / 1st CSE). 배정표에 없으면 빈 문자열
    public record ListResponse(String dispatchType, List<DispatchEngineer> list) {}
}
