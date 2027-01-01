package com.operation.hub.enums;

import lombok.Getter;

// 메일 유형 (제목은 message/messages_ko.properties 의 키, 본문은 HTML 파일 경로)
@Getter
public enum MailType {

    // 사용자 계정 신청
    ACCOUNT_REQUEST("mail.account.request.subject", "mail/mail-account-request.html"),

    // MY SCHEDULE 관련 메일
    // 내 스케쥴 등록: On Call 장비 노티 발행 안내 (CS Sales 승인)
    ON_CALL_NOTI_INFORM("mail.on.call.noti.inform.subject", "mail/mail-schedule-on-call-noti-inform.html"),
    // 위와 같고 APP 의 Service 일 때 (표에 Service 항목이 없다)
    ON_CALL_NOTI_INFORM_APP("mail.on.call.noti.inform.subject", "mail/mail-schedule-on-call-noti-inform-app.html"),
    // 내 스케쥴 등록: On Call 장비 노티 발행 승인 요청 (CS Sales 미승인)
    ON_CALL_NOTI_REQUEST("mail.on.call.noti.request.subject", "mail/mail-schedule-on-call-noti-request.html"),
    // 위와 같고 APP 의 Service 일 때 (표에 Service 항목이 없다)
    ON_CALL_NOTI_REQUEST_APP("mail.on.call.noti.request.subject", "mail/mail-schedule-on-call-noti-request-app.html"),

    // RUH Triggering 요청
    RUH_TRIGGERING_REQUEST("mail.ruh.triggering.request.subject", "mail/mail-ruh-triggering-request.html"),
    // RUH Triggering 완료
    RUH_TRIGGERING_COMPLETE("mail.ruh.triggering.complete.subject", "mail/mail-ruh-triggering-complete.html"),

    // Service Key 신청
    SERVICE_KEY("mail.service.key.request.subject", "mail/mail-service-key-request.html"),

    // 근무시간 초과 (발송 기준 1, 2: 이번 주 근무시간 30 / 38시간 도달)
    WORK_HOURS_OVER("mail.work.hours.over.subject", "mail/mail-work-hours-over.html"),
    // 연장근무시간 초과 (발송 기준 3, 4: 이번 주 연장근무시간 6 / 9시간 도달)
    WORK_HOURS_EXTRA_OVER("mail.work.hours.extra.over.subject", "mail/mail-work-hours-extra-over.html"),
    // 52시간 초과 (발송 기준 5, 6: 이전 주간 / 전월의 총근무시간 52시간 초과)
    WORK_HOURS_LIMIT_OVER("mail.work.hours.limit.over.subject", "mail/mail-work-hours-limit-over.html");

    private final String subjectKey;
    private final String htmlPath;

    MailType(String subjectKey, String htmlPath) {
        this.subjectKey = subjectKey;
        this.htmlPath = htmlPath;
    }
}