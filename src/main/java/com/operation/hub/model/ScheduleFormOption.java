package com.operation.hub.model;

import com.operation.hub.enums.ScheduleType;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

/**
 * Service 하나의 스케쥴 등록 항목 (ScheduleType.CseService / AppService 의 formOption).
 * 등록 팝업(my-schedule-form.jsp)의 항목 하나가 필드 하나이고, 순서와 이름도 화면의 항목(data-show)과 같다.
 * 적지 않은(null / false) 항목은 그 Service 에서 받지 않는다.
 */
@Getter
@ToString
@Builder
public class ScheduleFormOption {

    // ----- Standby -----
    // Standby / Non-Standby 선택 (CSE 팀만)
    private final boolean standBy;

    // ----- Time Selection -----
    // Travel to / Arrival 시간 (CSE 팀만)
    private final boolean travel;

    // ----- System Information -----
    // 장비 검색. 값은 고른 장비의 계약 상태 규칙 이름 (내용은 my-schedule-form.jsp 의 contractRules)
    private final ScheduleType.ContractRule contractRule;
    // 장비를 찾지 못하면 병원명 / 장비명을 직접 입력 (Dummy)
    private final boolean dummy;
    // On Call 장비를 고르면 CS Sales 승인
    private final boolean csSales;

    // ----- Mail Check -----
    // 승인 메일을 전달했는지. 값은 문구의 승인 대상 ("CCC로 {mail} 승인 메일을 전달했습니까?")
    private final String mail;

    // ----- Notification Request -----
    // 노티있음 / 노티요청 선택, 노티있음이면 노티 번호
    private final boolean noti;
    // 노티요청이면 신규노티 / 기존노티 선택
    private final boolean notiReq;
    // 기존노티를 노티 목록에서 고른다 (notiReq 가 없으면 노티요청에서 바로 목록). 없으면 노티 번호를 바로 입력
    private final boolean notiList;
    // 노티 번호를 모르면 확인불가를 고를 수 있다
    private final boolean notiUnknown;
    // 신규노티면 노티 제목 + Priority
    private final boolean notiTitle;
    // 신규노티면 BL
    private final boolean notiBl;
    // 노티 선택 없이 바로 노티 제목(ESCA_) + Priority
    private final boolean escalation;
    // UI Number
    private final boolean uiNumber;
    // Project No
    private final boolean projectNo;
    // 노티 번호의 첫 자리 (UI 는 9, 그 밖에는 6)
    @Builder.Default
    private final String notiPrefix = "6";

    // ----- Customer Information -----
    private final boolean customer;
}
