package com.operation.hub.domain.workHours.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.operation.hub.domain.workHours.mapper.CatsDbStatsMapper;
import com.operation.hub.enums.CatsDbType;
import com.operation.hub.model.batch.CatsDb;
import com.operation.hub.model.batch.CatsDbStats;
import com.operation.hub.util.DateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 수신한 CATSDB(siemens_catsdb)의 근무시간을 계산해 가공정보(siemens_catsdb_stats)에 반영 (CS Webtool 의 WorkingService).
 * 한 주(토 ~ 금)씩 계산하며, 기간을 주로 나누는 것은 CatsDbScheduler 가 한다.
 * 1. 자정을 넘긴 작업은 시작한 날의 시간으로 옮긴다.
 * 2. 하루 8시간, 한 주 40시간까지가 근무시간이고 넘는 시간은 연장근무시간이다.
 * 한 주가 하나의 트랜잭션이며, 실패하면 그 주는 롤백된다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CatsDbStatsService {

    private static final BigDecimal DAY_LIMIT = BigDecimal.valueOf(8);
    private static final BigDecimal WEEK_LIMIT = BigDecimal.valueOf(40);

    private final CatsDbStatsMapper catsDbStatsMapper;

    // 한 주의 가공정보 반영. startDate ~ endDate: 토 ~ 금 (yyyyMMdd), by: 등록자. 등록한 건수를 돌려준다
    @Transactional
    public int sync(String startDate, String endDate, String by) {
        List<CatsDbStats> list = calcWeek(startDate, endDate);

        // 인사정보에 없는 사번은 저장할 수 없다 (키가 hr_idx)
        List<String> unknown = list.stream().filter(v -> v.getHrIdx() == null).map(CatsDbStats::getPernr).distinct().toList();
        if (!unknown.isEmpty()) log.warn("CatsDbStatsService: 인사정보에 없는 사번 {} ({} ~ {})", unknown, startDate, endDate);
        List<CatsDbStats> saveList = list.stream().filter(v -> v.getHrIdx() != null).toList();

        catsDbStatsMapper.deleteByWorkdate(startDate, endDate);

        int inserted = 0;
        for (int from = 0; from < saveList.size(); from += CatsDbService.CHUNK) {
            inserted += catsDbStatsMapper.insert(saveList.subList(from, Math.min(from + CatsDbService.CHUNK, saveList.size())), by);
        }
        return inserted;
    }

    // 한 주(토 ~ 금)의 사람 / 날짜별 근무시간
    private List<CatsDbStats> calcWeek(String startDate, String endDate) {
        List<CatsDbStats> list = catsDbStatsMapper.findDailyList(startDate, endDate);
        if (list.isEmpty()) return list;

        // 자정을 넘긴 작업의 다음날 부분 (시작한 날 기준. 주의 첫날은 전날 금요일에서 넘어온 것도 필요하다)
        Map<String, List<CatsDbStats>> nextMap = findNextMap(addDays(startDate, -1), endDate);

        String pernr = null;
        BigDecimal weekHour = BigDecimal.ZERO;

        for (CatsDbStats row : list) {
            List<CatsDbStats> prevList = nextMap.getOrDefault(key(row.getPernr(), addDays(row.getWorkdate(), -1)), List.of());
            List<CatsDbStats> nextList = nextMap.getOrDefault(key(row.getPernr(), row.getWorkdate()), List.of());

            row.setWohour(row.sumWorkHour());
            row.setWphour(sum(prevList));
            row.setWnhour(sum(nextList));
            prevList.forEach(row::subtract);
            nextList.forEach(row::add);
            row.setWhour(row.sumWorkHour());

            // 하루 8시간을 넘으면 연장근무
            BigDecimal bhour = row.getWhour().min(DAY_LIMIT);
            BigDecimal ehour = row.getWhour().subtract(bhour);

            // 한 주의 근무시간이 40시간을 넘으면 연장근무
            if (!row.getPernr().equals(pernr)) {
                pernr = row.getPernr();
                weekHour = BigDecimal.ZERO;
            }

            weekHour = weekHour.add(bhour);
            BigDecimal over = weekHour.subtract(WEEK_LIMIT).max(BigDecimal.ZERO);
            weekHour = weekHour.subtract(over);

            row.setBhour(bhour.subtract(over));
            row.setEhour(ehour.add(over));
            row.round();
        }
        return list;
    }

    // 자정에 끝난 작업마다 다음날로 이어진 작업들 (사번 + 시작한 날 → 다음날의 행)
    private Map<String, List<CatsDbStats>> findNextMap(String startDate, String endDate) {
        // 같은 날 자정에 끝난 작업이 여럿이면 가장 늦게 시작한 것 하나
        List<CatsDb> midnight = catsDbStatsMapper.findMidnightList(startDate, endDate);
        Map<String, CatsDb> midnightMap = midnight.stream().collect(Collectors.toMap(v -> key(v.getPernr(), v.getWorkdate()), v -> v, (a, b) -> b));

        Map<String, List<CatsDbStats>> nextMap = new HashMap<>();
        midnightMap.forEach((key, row) -> nextMap.put(key, findNextList(row)));
        return nextMap;
    }

    // 자정부터 끊기지 않고 이어진 다음날 작업. 같은 Noti 와 휴식만 보며, 귀가하면 끝난다
    private List<CatsDbStats> findNextList(CatsDb row) {
        // 휴식으로 끝났으면 휴식 앞 작업의 Noti 를 따른다
        String raufnr = catsDbStatsMapper.findLastRaufnr(row.getPernr(), row.getWorkdate());
        raufnr = CatsDbType.AWART.BREAK.code().equals(row.getAwart()) ? raufnr : row.getRaufnr();

        List<CatsDbStats> result = new ArrayList<>();
        String time = CatsDbType.CHECK_TIME;

        List<CatsDbStats> dbStatsList = catsDbStatsMapper.findNextList(row.getPernr(), addDays(row.getWorkdate(), 1), raufnr);

        for (CatsDbStats next : dbStatsList) {
            if (!time.equals(next.getBeguz())) continue;

            result.add(next);

            // 귀가면 이어진 작업의 끝
            boolean isTravelBack = CatsDbType.AWART.TRAVEL_BACK.code().equals(next.getAwart());
            boolean isAwart = CatsDbType.AWART.STANDBY_TRAVEL_BACK.code().equals(next.getAwart());

            if (isTravelBack || isAwart) break;
            if (next.getEnduz() == null) break;
            time = next.getEnduz();
        }
        return result;
    }

    private static BigDecimal sum(List<CatsDbStats> list) {
        return list.stream().map(CatsDbStats::sumWorkHour).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static String key(String pernr, String workdate) {
        return pernr + "/" + workdate;
    }

    private static String addDays(String yyyyMMdd, int days) {
        return DateUtil.toYmd(DateUtil.toDate(yyyyMMdd).plusDays(days));
    }
}
