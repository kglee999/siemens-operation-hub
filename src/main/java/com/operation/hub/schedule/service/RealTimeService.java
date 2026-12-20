package com.operation.hub.schedule.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.operation.hub.config.xss.XssEscaper;
import com.operation.hub.enums.ScheduleType;
import com.operation.hub.enums.ScheduleType.EventType;
import com.operation.hub.schedule.mapper.RealTimeMapper;
import com.operation.hub.schedule.model.RealTimeEvent;
import com.operation.hub.schedule.model.RealTimeSchedule;
import com.operation.hub.schedule.model.RealTimeUser;
import com.operation.hub.schedule.model.search.RealTimeCondition;
import com.operation.hub.util.DateUtil;
import com.operation.hub.util.StringUtil;

import lombok.RequiredArgsConstructor;

/**
 * Real-time 모니터링 (CS Webtool EgnRTimeController 의 egnRealUser / egnRealData). 조회만 한다.
 * 사람마다 한 줄이고, 그 날에 걸치는 스케쥴 (siemens_schedule) 을 시간 막대로 보여 준다.
 */
@Service
@RequiredArgsConstructor
public class RealTimeService {

    private static final String DAY_START = "0000";
    private static final String DAY_END = "2400";

    private final RealTimeMapper realTimeMapper;

    // 그 날의 사람과 일정. admin: 최종 수정 시각을 함께 내려줄지 (Admin 만)
    @Transactional(readOnly = true)
    public RealTimeEvent.ListResponse findAll(RealTimeCondition search, boolean admin) {
        search.setDate(normalizeDate(search.getDate()));
        // 저장된 조직 값은 이스케이프되지 않은 원래 글자다 (D&A)
        search.setMainModality(XssEscaper.unescape(search.getMainModality()));

        List<RealTimeUser> userList = realTimeMapper.findUserList(search);
        List<RealTimeEvent> eventList = new ArrayList<>();

        List<RealTimeSchedule> scheduleList = realTimeMapper.findScheduleList(search);

        for (RealTimeSchedule schedule : scheduleList) {
            EventType type = EventType.of(schedule.getWorkType(), schedule.getTeam(), schedule.getStandBy());
            addEvent(eventList, schedule, type, startTime(schedule, search.getDate()), endTime(schedule, search.getDate()), admin);

            // Service 스케쥴의 이동 구간 (Travel to ~ Arrival). 시작일에만 있다
            if (hasTravel(schedule, search.getDate())) {
                addEvent(eventList, schedule, EventType.TRAV_TO, schedule.getTravelTo(), schedule.getArrivalTo(), admin);
            }
        }
        return new RealTimeEvent.ListResponse(DateUtil.now("yyyy-MM-dd HH:mm"), DateUtil.toInputDate(search.getDate()), userList, eventList);
    }

    // 숫자만 남겨 yyyyMMdd 로. 비었거나 날짜가 아니면 오늘 (CS Webtool 과 같다)
    private static String normalizeDate(String date) {
        String value = date == null ? "" : date.replaceAll("[^0-9]", "");
        return DateUtil.isDate(value) ? value : DateUtil.today();
    }

    // 그 날의 시작 시각 (HHmm): 앞날부터 이어지는 스케쥴이거나 시간이 없으면 0시
    private static String startTime(RealTimeSchedule schedule, String date) {
        return date.compareTo(schedule.getStartDate()) > 0 || !DateUtil.isTime(schedule.getStartTime()) ? DAY_START : schedule.getStartTime();
    }

    // 그 날의 종료 시각 (HHmm): 다음 날로 이어지는 스케쥴이거나 시간이 없으면 24시
    private static String endTime(RealTimeSchedule schedule, String date) {
        return date.compareTo(schedule.getEndDate()) < 0 || !DateUtil.isTime(schedule.getEndTime()) ? DAY_END : schedule.getEndTime();
    }

    // Travel to 시간이 없거나 0시이면 이동 구간을 보여 주지 않는다 (CS Webtool 과 같다)
    private static boolean hasTravel(RealTimeSchedule schedule, String date) {
        return ScheduleType.WorkType.SERVICE.getCode().equals(schedule.getWorkType())
                && date.equals(schedule.getStartDate())
                && DateUtil.isTime(schedule.getTravelTo()) && !DAY_START.equals(schedule.getTravelTo())
                && DateUtil.isTime(schedule.getArrivalTo()) && !DAY_START.equals(schedule.getArrivalTo());
    }

    // 데이터 체크 후에 list 에 add 한다.
    private static void addEvent(List<RealTimeEvent> eventList, RealTimeSchedule schedule, EventType type, String start, String end, boolean admin) {
        if (start.compareTo(end) >= 0) return;

        RealTimeEvent event = new RealTimeEvent();
        event.setResourceId(schedule.getHrIdx());
        event.setEventType(type.name());
        event.setTitle(title(schedule, type));
        event.setStart(start.substring(0, 2) + ":" + start.substring(2));
        event.setEnd(end.substring(0, 2) + ":" + end.substring(2));
        if (admin) event.setUpdatedAt(schedule.getUpdatedAt());
        eventList.add(event);
    }

    // 일정 글자: 종류, (Service 면 서비스 이름, 병원, 장비,) Description. admin 이 대신 올렸으면 뒤에 [이름]
    private static String title(RealTimeSchedule schedule, EventType type) {
        boolean service = ScheduleType.WorkType.SERVICE.getCode().equals(schedule.getWorkType());
        // Leave / Training / OJT 는 그 Work Type 이름으로 보여 준다
        String name = type == EventType.LEAVE ? ScheduleType.workTypeName(schedule.getWorkType()) : type.getTitle();

        String title = Stream.of(name,
                        service ? ScheduleType.serviceName(schedule.getService()) : null,
                        service ? schedule.getHospitalName() : null,
                        service ? schedule.getEquipmentName() : null,
                        schedule.getDescription())
                .map(StringUtil::blankToNull).filter(Objects::nonNull).collect(Collectors.joining(", "));
        return StringUtils.hasText(schedule.getAdminName()) ? title + " [" + schedule.getAdminName() + "]" : title;
    }
}
