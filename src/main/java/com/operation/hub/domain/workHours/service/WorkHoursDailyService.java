package com.operation.hub.domain.workHours.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.operation.hub.domain.workHours.mapper.WorkHoursDailyMapper;
import com.operation.hub.enums.ErrorCode;
import com.operation.hub.exception.BusinessException;
import com.operation.hub.model.WorkHoursDaily;
import com.operation.hub.model.search.WorkHoursDailyCondition;
import com.operation.hub.util.DateUtil;
import lombok.RequiredArgsConstructor;

/**
 * CSE/Apps 일별현황 (CS Webtool EgnDailyService). 가공정보(siemens_catsdb_stats)의 사람 / 날짜별 근무시간을 보여 준다. 조회만 한다.
 * 근무시간 데이터가 없는 사람과 날짜도 0 으로 나온다 (CS Webtool 과 같다).
 */
@Service
@RequiredArgsConstructor
public class WorkHoursDailyService {

    // 한 번에 조회할 수 있는 기간 (CS Webtool 의 날짜 선택 제한과 같다)
    private static final int MAX_SEARCH_MONTHS = 2;

    private final WorkHoursDailyMapper workHoursDailyMapper;

    // 사람별 목록 (사번 순서)
    @Transactional(readOnly = true)
    public WorkHoursDaily.ListResponse findAll(WorkHoursDailyCondition search) {

        List<String> dateList = dateList(search.getFirstDate(), search.getLastDate());
        if (dateList.isEmpty()) return new WorkHoursDaily.ListResponse(dateList, List.of());

        Map<Long, WorkHoursDaily.Person> personMap = new LinkedHashMap<>();

        List<WorkHoursDaily> rowList = workHoursDailyMapper.findAll(search, dateList);
        for (WorkHoursDaily row : rowList) {
            // 키가 없을 경우에만 생성
            WorkHoursDaily.Person person = personMap.computeIfAbsent(row.getHrIdx(),
                    idx -> new WorkHoursDaily.Person(row.getPernr(), row.getKorName(), new ArrayList<>()));
            // 근무시간은 날짜마다 (이미 있는 사람도) 추가
            person.hourList().add(new WorkHoursDaily.Hour(row.getBhour(), row.getEhour()));
        }
        // copyOf => 컬렉션 객체를 리스트로 변경
        return new WorkHoursDaily.ListResponse(dateList, List.copyOf(personMap.values()));
    }

    // 기간의 날짜 (yyyyMMdd). 아직 오지 않은 날짜는 보여 주지 않는다 (CS Webtool 과 같다)
    private static List<String> dateList(String firstDate, String lastDate) {
        if (!DateUtil.isDate(firstDate) || !DateUtil.isDate(lastDate)) throw new BusinessException(ErrorCode.WORK_HOURS_DAILY_SEARCH_PERIOD_INVALID);

        LocalDate first = DateUtil.toDate(firstDate);
        LocalDate last = DateUtil.toDate(lastDate);
        if (first.isAfter(last) || first.plusMonths(MAX_SEARCH_MONTHS).isBefore(last)) {
            throw new BusinessException(ErrorCode.WORK_HOURS_DAILY_SEARCH_PERIOD_INVALID);
        }

        LocalDate today = LocalDate.now();
        LocalDate end = last.isAfter(today) ? today : last;
        return first.isAfter(end) ? List.of() : first.datesUntil(end.plusDays(1)).map(DateUtil::toYmd).toList();
    }
}