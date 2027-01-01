package com.operation.hub.model;

import java.time.LocalDateTime;

import com.operation.hub.enums.MailStatus;

import lombok.Data;

// 메일 발송 로그 (siemens_mail_log). 보내기 전에 발송전(A)으로 저장하고, 보낸 뒤 success / fail 로 결과를 남긴다
@Data
public class MailLog {

    private Long idx;
    // 메일 종류 (MailType 의 이름)
    private String mailType;
    // 메일을 보낸 업무 데이터의 idx (내 스케쥴: siemens_schedule.idx)
    private Long refIdx;
    private String sender;
    // 실제로 보낸 주소 (참조 포함)
    private String receiver;
    private String subject;
    private String content;
    // 발송 상태 (MailStatus 의 code)
    private String status = MailStatus.READY.getCode();
    private String errorMessage;
    // 발송시간. 실패하면 비어 있다
    private LocalDateTime sentAt;
    private String createdBy;

    public void success() {
        status = MailStatus.SUCCESS.getCode();
        sentAt = LocalDateTime.now();
    }

    public void fail(String errorMessage) {
        status = MailStatus.FAIL.getCode();
        this.errorMessage = errorMessage;
    }
}
