package com.operation.hub.scheduler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.test.util.ReflectionTestUtils;

import com.operation.hub.common.service.BatchJobService;
import com.operation.hub.common.service.BatchLogService;
import com.operation.hub.enums.BatchType;
import com.operation.hub.enums.JobType;
import com.operation.hub.domain.workHours.service.CatsDbStatsService;
import com.operation.hub.model.batch.BatchJob;
import com.operation.hub.model.batch.BatchLog;

// 근무시간 계산 스케줄러 (CatsDbScheduler): 작업 확인 → 반영 → 완료 기록 / 배치 로그 순서와 실패 처리를 확인한다 (DB 없이)
@DisplayName("근무시간 계산 스케줄러")
class CatsDbSchedulerTest {

    private final BatchJobService batchJobService = mock(BatchJobService.class);
    private final CatsDbStatsService catsDbStatsService = mock(CatsDbStatsService.class);
    private final BatchLogService batchLogService = mock(BatchLogService.class);
    private final CatsDbScheduler scheduler = new CatsDbScheduler(batchJobService, catsDbStatsService, batchLogService);

    private static BatchJob job(Long idx, String startDate, String endDate) {
        BatchJob job = new BatchJob();
        job.setIdx(idx);
        job.setStartDate(startDate);
        job.setEndDate(endDate);
        return job;
    }

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(scheduler, "catsDbYn", "Y");
    }

    @Test
    @DisplayName("siemens.operation.catsdb.yn 이 Y 가 아니면 아무것도 하지 않는다")
    void disabled() {
        ReflectionTestUtils.setField(scheduler, "catsDbYn", "N");

        scheduler.run();

        verifyNoInteractions(batchJobService, catsDbStatsService, batchLogService);
    }

    @Test
    @DisplayName("진행전 작업이 없으면 반영하지 않고 배치 로그도 남기지 않는다")
    void noJob() {
        given(batchJobService.findJobListByType(JobType.CATS_DB.getCode())).willReturn(List.of());

        scheduler.run();

        verify(batchJobService, never()).updateEndByIdx(anyList());
        verifyNoInteractions(catsDbStatsService, batchLogService);
    }

    @Test
    @DisplayName("작업마다 기간을 토 ~ 금으로 맞춰 한 주씩 계산해 완료 처리하고, 로그는 주간별 건수로 한 줄만 남긴다")
    void success() {
        given(batchJobService.findJobListByType(JobType.CATS_DB.getCode()))
            .willReturn(List.of(job(3L, "20261216", "20261220"), job(5L, "20261221", "20261221")));
        given(catsDbStatsService.sync(anyString(), anyString(), eq("BATCH"))).willReturn(10);

        scheduler.run();

        InOrder order = inOrder(batchJobService, catsDbStatsService, batchLogService);
        order.verify(catsDbStatsService).sync("20261212", "20261218", "BATCH");
        order.verify(catsDbStatsService).sync("20261219", "20261225", "BATCH");
        order.verify(batchJobService).updateEndByIdx(List.of(3L));
        // 20261219 주는 앞 작업이 계산했으므로 완료 처리만 한다
        order.verify(batchJobService).updateEndByIdx(List.of(5L));
        order.verify(batchLogService).insert(any());
        order.verifyNoMoreInteractions();

        ArgumentCaptor<BatchLog> logCaptor = ArgumentCaptor.forClass(BatchLog.class);
        verify(batchLogService, times(1)).insert(logCaptor.capture());
        BatchLog batchLog = logCaptor.getValue();
        assertThat(batchLog.getResultSummary()).isEqualTo("20261212 ~ 20261218: 10건, 20261219 ~ 20261225: 10건");
        assertThat(batchLog.getBatchType()).isEqualTo(BatchType.CATS_DB_STATS.getCode());
        assertThat(batchLog.getStatus()).isEqualTo("SUCCESS");
        assertThat(batchLog.getErrorMessage()).isNull();
        assertThat(batchLog.getCreatedBy()).isEqualTo("BATCH");
        assertThat(batchLog.getStartedAt()).isNotNull();
    }

    @Test
    @DisplayName("실패한 작업은 완료 처리하지 않고 (다음 실행에서 다시) 다음 작업은 계속한다. 로그는 실패 한 줄")
    void syncFail() {
        given(batchJobService.findJobListByType(JobType.CATS_DB.getCode()))
            .willReturn(List.of(job(7L, "20261212", "20261225"), job(8L, "20261219", "20261225")));
        given(catsDbStatsService.sync(eq("20261212"), anyString(), anyString())).willThrow(new IllegalStateException("DB 오류"));

        assertThatCode(scheduler::run).doesNotThrowAnyException();

        // 실패한 주에서 멈춘다 (20261219 주는 8번 작업의 한 번뿐)
        verify(catsDbStatsService, times(1)).sync("20261219", "20261225", "BATCH");
        verify(batchJobService, never()).updateEndByIdx(List.of(7L));
        verify(batchJobService).updateEndByIdx(List.of(8L));

        ArgumentCaptor<BatchLog> logCaptor = ArgumentCaptor.forClass(BatchLog.class);
        verify(batchLogService, times(1)).insert(logCaptor.capture());
        BatchLog batchLog = logCaptor.getValue();
        assertThat(batchLog.getStatus()).isEqualTo("FAIL");
        assertThat(batchLog.getErrorMessage()).isEqualTo("작업 7 (20261212 ~ 20261218) IllegalStateException: DB 오류");
        assertThat(batchLog.getResultSummary()).isEqualTo("20261219 ~ 20261225: 0건");
    }

    @Test
    @DisplayName("작업 조회가 실패해도 예외를 밖으로 던지지 않는다 (다음 실행에 영향 없음)")
    void findFail() {
        given(batchJobService.findJobListByType(anyString())).willThrow(new RuntimeException("connection refused"));

        assertThatCode(scheduler::run).doesNotThrowAnyException();

        verifyNoInteractions(catsDbStatsService, batchLogService);
    }
}
