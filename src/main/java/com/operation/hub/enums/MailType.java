package com.operation.hub.enums;

import lombok.Getter;

import java.util.Locale;

// 메일 유형 (제목은 message/messages_ko.properties 의 키, 본문은 HTML 파일 경로)
@Getter
public enum MailType {

    // 사용자 계정 신청
    ACCOUNT_REQUEST("mail.account.request.subject", "mail/mail-account-request.html"),
    // 내 스케쥴 관리 NOTI 신청
    ON_CALL_NOTI_REQUEST("mail.on.call.noti.request.subject", "mail/mail-on-call-noti-request.html"),
    // RUH Triggering 요청
    RUH_TRIGGERING_REQUEST("mail.ruh.triggering.request.subject", "mail/mail-ruh-triggering-request.html"),
    // RUH Triggering 완료
    RUH_TRIGGERING_COMPLETE("mail.ruh.triggering.complete.subject", "mail/mail-ruh-triggering-complete.html"),
    // Service Key 신청
    SERVICE_KEY("mail.service.key.request.subject", "mail/mail-service-key-request.html");
    // 근무현황 체크해서 메일 발송

    private final String subjectKey;
    private final String htmlPath;

    MailType(String subjectKey, String htmlPath) {
        this.subjectKey = subjectKey;
        this.htmlPath = htmlPath;
    }
}