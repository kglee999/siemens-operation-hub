package com.operation.hub.model;

import com.operation.hub.enums.ScheduleType;
import lombok.Getter;
import lombok.ToString;

/**
 * Service 하나의 스케쥴 등록 규칙 (ScheduleType.CseService / AppService 의 formOption).
 * 등록 팝업은 이 값을 JSON 으로 받아 항목(data-show)을 보이고 숨기며, 저장할 때 서버도 같은 규칙으로 확인한다.
 * 값이 없는(null / false) 항목은 그 Service 에서 받지 않는다.
 */
@Getter
@ToString
public class ScheduleFormOption {

    // 장비 검색 (System Information) 과 고른 장비의 Contract Status 규칙
    private final ScheduleType.ContractRule equip;
    // 장비를 찾지 못하면 Dummy 로 병원명 / 장비명을 직접 입력할 수 있는지
    private final boolean dummy;
    // Notification Request 단계 (FULL: 노티있음 / 노티요청 → 신규노티 / 기존노티, SIMPLE: 노티있음 / 노티요청만)
    private final ScheduleType.NotiStep noti;
    // 노티 번호의 첫 자리 (UI 는 9, 그 밖에는 6)
    private final String notiPrefix;
    // 신규노티일 때 더 받는 값 (TITLE: 노티 제목 + Priority, BL: BL)
    private final ScheduleType.NewNoti newNoti;
    // Service 에 따라 더 받는 값 (PROJECT: Project No, UI: UI Number, ESCALATION: 노티 제목(ESCA_) + Priority)
    private final ScheduleType.DescMode desc;
    // Mail Check 문구의 승인 대상 ("CCC로 {mail} 승인 메일을 전달했습니까?"). 없으면 Mail Check 를 받지 않는다
    private final String mail;
    // Customer Information
    private final boolean customer;
    // Travel to / Arrival 시간 (CSE 팀만)
    private final boolean travel;

    public ScheduleFormOption(
            ScheduleType.ContractRule equip,
            boolean dummy,
            ScheduleType.NotiStep noti,
            String notiPrefix,
            ScheduleType.NewNoti newNoti,
            ScheduleType.DescMode desc,
            String mail,
            boolean customer,
            boolean travel) {

        this.equip = equip;
        this.dummy = dummy;
        this.noti = noti;
        this.notiPrefix = notiPrefix;
        this.newNoti = newNoti;
        this.desc = desc;
        this.mail = mail;
        this.customer = customer;
        this.travel = travel;
    }
}
