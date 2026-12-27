package com.operation.hub.scheduler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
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
import com.operation.hub.domain.snowflake.service.MainDbSyncService;
import com.operation.hub.model.batch.BatchJob;
import com.operation.hub.model.batch.BatchLog;

// 장비 반영 스케줄러 (MainDbScheduler): 작업 확인 → 반영 → 완료 기록 / 배치 로그 순서와 실패 처리를 확인한다 (DB 없이)
@DisplayName("장비 반영 스케줄러")
class MainDbSchedulerTest {

    private final BatchJobService batchJobService = mock(BatchJobService.class);
    private final MainDbSyncService mainDbSyncService = mock(MainDbSyncService.class);
    private final BatchLogService batchLogService = mock(BatchLogService.class);
    private final MainDbScheduler scheduler = new MainDbScheduler(batchJobService, mainDbSyncService, batchLogService);

    private static List<BatchJob> jobs(List<Long> idxList) {
        return idxList.stream().map(idx -> {
            BatchJob job = new BatchJob();
            job.setIdx(idx);
            return job;
        }).toList();
    }

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(scheduler, "mainDbYn", "Y");
    }

    @Test
    @DisplayName("siemens.operation.maindb.yn 이 Y 가 아니면 아무것도 하지 않는다")
    void disabled() {
        ReflectionTestUtils.setField(scheduler, "mainDbYn", "N");

        scheduler.run();

        verifyNoInteractions(batchJobService, mainDbSyncService, batchLogService);
    }

    @Test
    @DisplayName("진행전 작업이 없으면 반영하지 않고 배치 로그도 남기지 않는다")
    void noJob() {
        given(batchJobService.findJobListByType(JobType.SNOW_FLAKE.getCode())).willReturn(List.of());

        scheduler.run();

        verify(batchJobService, never()).updateEndByIdx(anyList());
        verifyNoInteractions(mainDbSyncService, batchLogService);
    }

    @Test
    @DisplayName("진행전 작업이 여러 건이어도 한 번만 반영하고 모두 완료 처리한 뒤 성공 로그를 남긴다")
    void success() {
        List<Long> idxList = List.of(3L, 5L);
        given(batchJobService.findJobListByType(JobType.SNOW_FLAKE.getCode())).willReturn(jobs(idxList));
        given(mainDbSyncService.sync("BATCH")).willReturn("SOURCE: 3건, CFRM: 3건 → 추가: 1건, 수정: 1건(변경 컬럼 1개), 삭제: 1건");

        scheduler.run();

        InOrder order = inOrder(batchJobService, mainDbSyncService, batchLogService);
        order.verify(mainDbSyncService).sync("BATCH");
        order.verify(batchJobService).updateEndByIdx(idxList);
        order.verify(batchLogService).insert(any());

        ArgumentCaptor<BatchLog> logCaptor = ArgumentCaptor.forClass(BatchLog.class);
        verify(batchLogService).insert(logCaptor.capture());
        BatchLog batchLog = logCaptor.getValue();
        assertThat(batchLog.getBatchType()).isEqualTo(BatchType.MAIN_DB_CFRM.getCode());
        assertThat(batchLog.getStatus()).isEqualTo("SUCCESS");
        assertThat(batchLog.getResultSummary()).startsWith("SOURCE: 3건");
        assertThat(batchLog.getErrorMessage()).isNull();
        assertThat(batchLog.getCreatedBy()).isEqualTo("BATCH");
        assertThat(batchLog.getStartedAt()).isNotNull();
    }

    @Test
    @DisplayName("반영이 실패하면 작업을 완료 처리하지 않고 (다음 실행에서 다시) 실패 로그를 남긴다")
    void syncFail() {
        List<Long> idxList = List.of(7L);
        given(batchJobService.findJobListByType(JobType.SNOW_FLAKE.getCode())).willReturn(jobs(idxList));
        given(mainDbSyncService.sync(anyString())).willThrow(new IllegalStateException("DB 오류"));

        assertThatCode(scheduler::run).doesNotThrowAnyException();

        verify(batchJobService, never()).updateEndByIdx(anyList());

        ArgumentCaptor<BatchLog> logCaptor = ArgumentCaptor.forClass(BatchLog.class);
        verify(batchLogService).insert(logCaptor.capture());
        assertThat(logCaptor.getValue().getStatus()).isEqualTo("FAIL");
        assertThat(logCaptor.getValue().getErrorMessage()).isEqualTo("IllegalStateException: DB 오류");
    }

    @Test
    @DisplayName("작업 조회가 실패해도 예외를 밖으로 던지지 않는다 (다음 실행에 영향 없음)")
    void findFail() {
        given(batchJobService.findJobListByType(anyString())).willThrow(new RuntimeException("connection refused"));

        assertThatCode(scheduler::run).doesNotThrowAnyException();

        verifyNoInteractions(mainDbSyncService, batchLogService);
    }
}
