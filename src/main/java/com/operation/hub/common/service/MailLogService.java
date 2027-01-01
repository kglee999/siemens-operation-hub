package com.operation.hub.common.service;

import org.springframework.stereotype.Service;

import com.operation.hub.common.mapper.MailLogMapper;
import com.operation.hub.model.MailLog;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// 메일 발송 로그 (siemens_mail_log)
@Slf4j
@Service
@RequiredArgsConstructor
public class MailLogService {

    private final MailLogMapper mailLogMapper;

    // 처음이면 등록하고, 이미 등록한 로그면 발송 결과를 저장한다.
    // 로그를 저장하지 못해도 메일 발송은 계속되도록 예외는 서버 로그로만 남긴다.
    // @Transactional 을 붙이지 않는다: 한 문장이라 바로 저장되고, 붙이면 DB 연결 실패가 이 try 밖에서 던져진다
    public void save(MailLog mailLog) {
        try {
            if (mailLog.getIdx() == null) {
                mailLogMapper.insert(mailLog);
            } else {
                mailLogMapper.update(mailLog);
            }
        } catch (Exception e) {
            log.error("mail log save failed. {}", e.getMessage());
        }
    }
}
