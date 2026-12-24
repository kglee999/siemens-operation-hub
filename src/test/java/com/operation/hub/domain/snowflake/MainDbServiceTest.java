package com.operation.hub.domain.snowflake;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.operation.hub.common.service.BatchJobService;
import com.operation.hub.enums.JobType;
import com.operation.hub.domain.snowflake.mapper.MainDbMapper;
import com.operation.hub.model.batch.MainDb;
import com.operation.hub.domain.snowflake.service.MainDbService;
import com.operation.hub.exception.BusinessException;

// 장비 수신 (MainDbService.insertSource): 건수 제한, 500 건씩 나눠 등록, 잘못된 목록이면 SOURCE 를 지우지 않는지 확인한다 (DB 없이)
@DisplayName("장비 수신 서비스")
class MainDbServiceTest {

    private final MainDbMapper mainDbMapper = mock(MainDbMapper.class);
    private final BatchJobService batchJobService = mock(BatchJobService.class);
    private final MainDbService service = new MainDbService(mainDbMapper, batchJobService);

    private static List<MainDb> rows(int count) {
        return new ArrayList<>(IntStream.range(0, count).mapToObj(i -> {
            MainDb row = new MainDb();
            row.setEquipmentNo("E" + i);
            return row;
        }).toList());
    }

    @Test
    @DisplayName("1,201 건은 500 / 500 / 201 건으로 나눠 등록하고 작업을 한 건 등록한다")
    @SuppressWarnings("unchecked")
    void insertsInChunks() {
        given(mainDbMapper.deleteSourceAll()).willReturn(3);
        given(mainDbMapper.insertSource(anyList())).willAnswer(inv -> ((List<MainDb>) inv.getArgument(0)).size());

        String summary = service.insertSource(rows(1201), "SNOWFLAKE");

        assertThat(summary).isEqualTo("수신: 1201건, 삭제: 3건, 등록: 1201건");
        ArgumentCaptor<List<MainDb>> captor = ArgumentCaptor.forClass(List.class);
        verify(mainDbMapper, times(3)).insertSource(captor.capture());
        assertThat(captor.getAllValues()).extracting(List::size).containsExactly(500, 500, 201);
        verify(batchJobService).insert(JobType.SNOW_FLAKE.getCode(), "SNOWFLAKE");
    }

    @Test
    @DisplayName("10,000 건까지는 받고, 넘으면 400 이며 SOURCE 를 지우지 않는다")
    void maxRows() {
        given(mainDbMapper.insertSource(anyList())).willReturn(0);
        service.insertSource(rows(10000), "SNOWFLAKE");

        assertThatThrownBy(() -> service.insertSource(rows(10001), "SNOWFLAKE"))
            .isInstanceOf(BusinessException.class)
            .extracting("text").isEqualTo("Too many rows (max 10000, received 10001)");
        verify(mainDbMapper, times(1)).deleteSourceAll();
    }

    @Test
    @DisplayName("빈 행 / null 목록은 400 이며 아무것도 지우거나 등록하지 않는다")
    void rejectsEmpty() {
        List<MainDb> withNull = rows(2);
        withNull.add(null);

        assertThatThrownBy(() -> service.insertSource(withNull, "SNOWFLAKE")).extracting("text").isEqualTo("[2] Row is empty");
        assertThatThrownBy(() -> service.insertSource(null, "SNOWFLAKE")).extracting("text").isEqualTo("Request body is empty");
        verify(mainDbMapper, never()).deleteSourceAll();
        verify(batchJobService, never()).insert(anyString(), anyString());
    }
}
