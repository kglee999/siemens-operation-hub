package com.operation.hub.domain.workHours;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.operation.hub.domain.workHours.mapper.CatsDbStatsMapper;
import com.operation.hub.domain.workHours.service.CatsDbStatsService;
import com.operation.hub.enums.CatsDbType;
import com.operation.hub.model.batch.CatsDb;
import com.operation.hub.model.batch.CatsDbStats;

// 근무시간 계산 (CatsDbStatsService): 하루 / 한 주 한도, 자정을 넘긴 작업 (DB 없이). SQL 은 CatsDbStatsDbTest
@DisplayName("근무시간 계산 서비스")
class CatsDbStatsServiceTest {

    private final CatsDbStatsMapper mapper = mock(CatsDbStatsMapper.class);
    private final CatsDbStatsService service = new CatsDbStatsService(mapper);

    @BeforeEach
    void setUp() {
        given(mapper.insert(anyList(), anyString())).willAnswer(inv -> ((List<?>) inv.getArgument(0)).size());
    }

    private static CatsDbStats row(String pernr, Long hrIdx, String workdate, String work) {
        CatsDbStats row = new CatsDbStats();
        row.setPernr(pernr);
        row.setHrIdx(hrIdx);
        row.setWorkdate(workdate);
        row.setWork(new BigDecimal(work));
        BigDecimal zero = BigDecimal.ZERO;
        row.setTrav(zero);
        row.setSbtrav(zero);
        row.setTraining(zero);
        row.setMeeting(zero);
        row.setOffice(zero);
        row.setBreaktime(zero);
        row.setComp(zero);
        row.setNonprod(zero);
        row.setRemote(zero);
        return row;
    }

    private List<CatsDbStats> saved() {
        ArgumentCaptor<List<CatsDbStats>> captor = ArgumentCaptor.captor();
        verify(mapper).insert(captor.capture(), eq("BATCH"));
        return captor.getValue();
    }

    @Test
    @DisplayName("데이터가 없는 주는 이전 결과를 지우기만 한다")
    void empty() {
        assertThat(service.sync("20261212", "20261218", "BATCH")).isZero();

        verify(mapper).deleteByWorkdate("20261212", "20261218");
        verify(mapper, never()).insert(any(), any());
    }

    @Test
    @DisplayName("한 주의 근무시간은 사람마다 40시간까지, 넘는 시간은 연장근무. 인사정보에 없는 사번은 저장하지 않는다")
    void limits() {
        given(mapper.findDailyList("20261212", "20261218")).willReturn(List.of(
            row("T1", 1L, "20261212", "9"), row("T1", 1L, "20261213", "8"), row("T1", 1L, "20261214", "8"), row("T1", 1L, "20261215", "8"),
            row("T1", 1L, "20261216", "6"), row("T1", 1L, "20261217", "5"), row("T1", 1L, "20261218", "3"),
            row("T2", 2L, "20261218", "8"), row("X9", null, "20261218", "8")));

        int inserted = service.sync("20261212", "20261218", "BATCH");

        assertThat(saved()).extracting(v -> v.getBhour().intValue()).containsExactly(8, 8, 8, 8, 6, 2, 0, 8);
        assertThat(saved()).extracting(v -> v.getEhour().intValue()).containsExactly(1, 0, 0, 0, 0, 3, 3, 0);
        assertThat(inserted).isEqualTo(8);
    }

    @Test
    @DisplayName("근무시간은 isBusiness 가 true 인 구분만 더한다 (대기 이동, 휴식, 보상, 비생산 제외)")
    void business() {
        CatsDbStats row = row("T1", 1L, "20261214", "1");
        row.setTrav(new BigDecimal("2"));
        row.setTraining(new BigDecimal("4"));
        row.setMeeting(new BigDecimal("8"));
        row.setOffice(new BigDecimal("16"));
        row.setRemote(new BigDecimal("32"));
        row.setSbtrav(new BigDecimal("64"));
        row.setBreaktime(new BigDecimal("128"));
        row.setComp(new BigDecimal("256"));
        row.setNonprod(new BigDecimal("512"));

        assertThat(row.sumWorkHour()).isEqualByComparingTo("63");
    }

    @Test
    @DisplayName("같은 구분의 코드는 isBusiness 값이 같다")
    void businessGroup() {
        assertThat(Arrays.stream(CatsDbType.AWART.values()).collect(Collectors.groupingBy(CatsDbType.AWART::getGroup,
            Collectors.mapping(CatsDbType.AWART::isBusiness, Collectors.toSet())))).allSatisfy((group, values) -> assertThat(values).hasSize(1));
    }

    @Test
    @DisplayName("시간은 모두 소수 둘째 자리로 반올림해 저장한다 (0 은 0.00)")
    void round() {
        given(mapper.findDailyList("20261212", "20261218")).willReturn(List.of(row("T1", 1L, "20261214", "9.2550")));

        service.sync("20261212", "20261218", "BATCH");

        CatsDbStats row = saved().get(0);
        assertThat(List.of(row.getWork(), row.getWhour(), row.getWohour(), row.getBhour(), row.getEhour(), row.getWphour(), row.getTrav()))
            .extracting(BigDecimal::toPlainString).containsExactly("9.26", "9.26", "9.26", "8.00", "1.26", "0.00", "0.00");
    }

    @Test
    @DisplayName("자정을 넘긴 작업은 시작한 날에 더하고 다음날에서 뺀다. 시각이 끊기면 거기까지다")
    void midnight() {
        CatsDb last = new CatsDb();
        last.setPernr("T1");
        last.setWorkdate("20261214");
        last.setRaufnr("N1");
        last.setAwart("800");
        CatsDbStats next = row("T1", null, "20261215", "2");
        next.setBeguz("0000");
        next.setEnduz("0200");
        CatsDbStats gap = row("T1", null, "20261215", "1");
        gap.setBeguz("0300");
        gap.setEnduz("0400");
        given(mapper.findDailyList("20261212", "20261218")).willReturn(List.of(row("T1", 1L, "20261214", "4"), row("T1", 1L, "20261215", "3")));
        given(mapper.findMidnightList("20261211", "20261218")).willReturn(List.of(last));
        given(mapper.findNextList("T1", "20261215", "N1")).willReturn(List.of(next, gap));

        service.sync("20261212", "20261218", "BATCH");

        assertThat(saved()).extracting(v -> v.getWhour().intValue()).containsExactly(6, 1);
        assertThat(saved()).extracting(v -> v.getWnhour().intValue()).containsExactly(2, 0);
        assertThat(saved()).extracting(v -> v.getWphour().intValue()).containsExactly(0, 2);
        assertThat(saved()).extracting(v -> v.getWohour().intValue()).containsExactly(4, 3);
    }
}
