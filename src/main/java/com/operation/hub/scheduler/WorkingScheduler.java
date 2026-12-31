package com.operation.hub.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// 근무시간 체크해서 메일 발송
@Slf4j
@Component
@RequiredArgsConstructor
public class WorkingScheduler {

    @Value("${siemens.operation.working-send.yn:N}")
    private String workingSendYn;

    // 매일 아침 9시에 근무시간이 많을 경우 warning 메세지 매니저와 함께 전송
    @Scheduled(cron = "0 0 9 * * *")
    public void sendWorkingMessage() {
        if (!"Y".equals(workingSendYn)) return;

        try {

        } catch(Exception e) {
            // 예외를 삼켜 다음 실행에 영향이 없게 한다.
            log.error("WorkingScheduler: {}", e.getMessage(), e);
        }
    }

    // 매달 1일, 2일 아침 9시에 근무시간이 많을 경우 warning 메세지 매니저와 함께 전송
    @Scheduled(cron = "0 0 9 1,2,3 * *")
    public void sendWorkingMessageMonth() {
        if (!"Y".equals(workingSendYn)) return;

        try {

        } catch(Exception e) {
            // 예외를 삼켜 다음 실행에 영향이 없게 한다.
            log.error("WorkingScheduler: {}", e.getMessage(), e);
        }
    }
}
