package com.operation.hub.domain.workHours;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;

import com.operation.hub.common.service.BatchJobService;
import com.operation.hub.domain.workHours.mapper.CatsDbMapper;
import com.operation.hub.domain.workHours.service.CatsDbService;
import com.operation.hub.enums.JobType;
import com.operation.hub.exception.BusinessException;
import com.operation.hub.model.batch.CatsDb;
import com.operation.hub.model.batch.CatsDbSaveRequest;

// CATSDB 수신 (CatsDbService.insert): 건수 제한, 500 건씩 나눠 처리, 최대 2개월, 잘못된 요청이면 기존 데이터를 지우지 않는지 확인한다 (DB 없이)
@DisplayName("CATSDB 수신 서비스")
class CatsDbServiceTest {

    private final CatsDbMapper catsDbMapper = mock(CatsDbMapper.class);
    private final BatchJobService batchJobService = mock(BatchJobService.class);
    private final CatsDbService service = new CatsDbService(catsDbMapper, batchJobService);

    private static List<CatsDb> rows(int count, String workdate) {
        return new ArrayList<>(IntStream.range(0, count).mapToObj(i -> {
            CatsDb row = new CatsDb();
            row.setCounter("C" + i);
            row.setPernr("2025000");
            row.setWorkdate(workdate);
            return row;
        }).toList());
    }

    private static CatsDbSaveRequest request(String start, String end, List<CatsDb> list) {
        CatsDbSaveRequest param = new CatsDbSaveRequest();
        param.setStart(start);
        param.setEnd(end);
        param.setList(list);
        return param;
    }

    private void verifyNothingChanged() {
        verify(catsDbMapper, never()).deleteByWorkdate(any(), any());
        verify(catsDbMapper, never()).deleteByCounter(any());
        verify(catsDbMapper, never()).insert(any(), any());
        verify(batchJobService, never()).insert(any(), any(), any(), any());
    }

    @Test
    @DisplayName("1,201 건은 500 / 500 / 201 건으로 나눠 지우고 등록하며, 받은 기간으로 작업을 한 건 등록한다")
    @SuppressWarnings("unchecked")
    void insertsInChunks() {
        given(catsDbMapper.deleteByWorkdate(anyString(), anyString())).willReturn(3);
        given(catsDbMapper.deleteByCounter(anyList())).willReturn(1);
        given(catsDbMapper.insert(anyList(), anyString())).willAnswer(inv -> ((List<CatsDb>) inv.getArgument(0)).size());

        String summary = service.insert(request(" 20261212 ", "20261218", rows(1201, "20261214")), "CATSDB");

        assertThat(summary).isEqualTo("수신: 1201건 (20261212 ~ 20261218), 삭제: 6건, 등록: 1201건");
        verify(catsDbMapper).deleteByWorkdate("20261212", "20261218");
        ArgumentCaptor<List<String>> counters = ArgumentCaptor.forClass(List.class);
        verify(catsDbMapper, times(3)).deleteByCounter(counters.capture());
        assertThat(counters.getAllValues()).extracting(List::size).containsExactly(500, 500, 201);
        ArgumentCaptor<List<CatsDb>> inserted = ArgumentCaptor.forClass(List.class);
        verify(catsDbMapper, times(3)).insert(inserted.capture(), anyString());
        assertThat(inserted.getAllValues()).extracting(List::size).containsExactly(500, 500, 201);
        verify(batchJobService).insert(JobType.CATS_DB.getCode(), "20261212", "20261218", "CATSDB");
    }

    @Test
    @DisplayName("50,000 건까지는 받고, 넘으면 400 이며 지우지 않는다")
    void maxRows() {
        service.insert(request("20261212", "20261218", rows(50000, "20261214")), "CATSDB");

        assertThatThrownBy(() -> service.insert(request("20261212", "20261218", rows(50001, "20261214")), "CATSDB"))
            .isInstanceOf(BusinessException.class)
            .extracting("text").isEqualTo("Too many rows (max 50000, received 50001)");
        verify(catsDbMapper, times(1)).deleteByWorkdate(any(), any());
    }

    // 2개월 뒤 같은 날의 전날까지. 그 날이 없는 달(12/31 → 2월)은 그 달의 마지막 날이 기준이다
    @ParameterizedTest
    @CsvSource({
        "20261027, 20261226, 20261227",
        "20261201, 20270131, 20270201",
        "20270101, 20270228, 20270301",
        "20261231, 20270227, 20270228" })
    @DisplayName("최대 2개월: 마지막 날까지는 받고 하루라도 넘으면 400")
    void maxPeriod(String start, String lastEnd, String overEnd) {
        assertThatThrownBy(() -> service.insert(request(start, overEnd, rows(1, start)), "CATSDB"))
            .isInstanceOf(BusinessException.class)
            .extracting("text").isEqualTo("Period is too long (max 2 months): " + start + " ~ " + overEnd);
        verifyNothingChanged();

        service.insert(request(start, lastEnd, rows(1, start)), "CATSDB");
        verify(catsDbMapper).deleteByWorkdate(start, lastEnd);
    }

    @Test
    @DisplayName("요청 / 목록 / 기간이 null 이거나 빈 행이 있으면 400 이며 아무것도 지우거나 등록하지 않는다")
    void rejectsEmpty() {
        List<CatsDb> withNull = rows(2, "20261214");
        withNull.add(null);

        assertThatThrownBy(() -> service.insert(null, "CATSDB")).extracting("text").isEqualTo("Request body is empty");
        assertThatThrownBy(() -> service.insert(request("20261212", "20261218", null), "CATSDB")).extracting("text").isEqualTo("Request body is empty");
        assertThatThrownBy(() -> service.insert(request(null, "20261218", rows(1, "20261214")), "CATSDB")).extracting("text").isEqualTo("start is invalid: null");
        assertThatThrownBy(() -> service.insert(request("20261212", null, rows(1, "20261214")), "CATSDB")).extracting("text").isEqualTo("end is invalid: null");
        assertThatThrownBy(() -> service.insert(request("20261212", "20261218", withNull), "CATSDB")).extracting("text").isEqualTo("[2] Row is empty");
        verifyNothingChanged();
    }
}
