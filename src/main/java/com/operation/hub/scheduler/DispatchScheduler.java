package com.operation.hub.scheduler;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.operation.hub.domain.dispatch724.service.CseListService;
import com.operation.hub.util.DateUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 724 CSE List 배정표(타입 / 엔지니어) 날짜 생성 배치 (CS Webtool 의 OpDispatchScheduler).
 * 5분마다 오늘(운영일, 08시 기준)의 배정표가 없으면 앞의 마지막 배정표를 오늘로 복사한다. 이미 있으면 아무것도 하지 않는다.
 * siemens.operation.dispatch.yn 이 Y 인 서버에서만 돈다. 서버가 여러 대면 대마다 돌므로 한 대만 Y 로 둔다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DispatchScheduler {

    private final CseListService cseListService;

    @Value("${siemens.operation.dispatch.yn:N}")
    private String dispatchYn;

    // 5분마다 (08:00 에 서버가 멈춰 있었어도 다음 실행에서 채운다)
    @Scheduled(cron = "0 0/5 * * * *")
    public void run() {
        if (!"Y".equals(dispatchYn)) return;

        try {
            String today = DateUtil.operationDay();


            if (cseListService.copyLatest(today)) log.info("DispatchScheduler: {} 배정표 생성", today);

        } catch (Exception e) {
            // 예외를 삼켜 다음 실행에 영향이 없게 한다
            log.error("DispatchScheduler: {}", e.getMessage(), e);
        }
    }
}
