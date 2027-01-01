package com.operation.hub.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

// 메일 발송 상태 (siemens_mail_log.status)
@Getter
@RequiredArgsConstructor
public enum MailStatus {
    READY("A", "발송전"),
    SUCCESS("S", "발송성공"),
    FAIL("F", "발송실패");

    private final String code;
    private final String name;
}
