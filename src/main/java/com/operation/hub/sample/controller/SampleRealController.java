package com.operation.hub.sample.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Real-time 모니터링 비교용 샘플. 같은 데이터를 세 가지 방식(직접 구현 / vis-timeline / EventCalendar)으로 그린다.
 * 화면은 /sample/egn/real/data 를 주기적으로 조회(fetch)해서 다시 그린다.
 * 데이터 모양은 CS Webtool 의 egnRealUser(엔지니어) / egnRealData(일정)를 합친 것.
 */
@Controller
public class SampleRealController {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    /** 방식 1: 라이브러리 없이 HTML/CSS */
    @GetMapping({"/sample/egn/real", "/sample/egn/real-plain"})
    public String plain() {
        return "sample/egn/real-plain";
    }

    /** 방식 2: vis-timeline */
    @GetMapping("/sample/egn/real-vis")
    public String vis() {
        return "sample/egn/real-vis";
    }

    /** 방식 3: EventCalendar */
    @GetMapping("/sample/egn/real-ec")
    public String ec() {
        return "sample/egn/real-ec";
    }

    /**
     * 하루 일정 (샘플). now 는 서버 현재 시각.
     * eventType: WORKING, TRAV_TO, OSR, OFFICE_STANDBY, OFFICE_NOT_STANDBY, COMPEN, LEAVE (CS Webtool 과 같은 값)
     */
    @GetMapping("/sample/egn/real/data")
    @ResponseBody
    public Map<String, Object> data(@RequestParam(required = false) String date, @RequestParam(required = false) String team) {
        LocalDate day = StringUtils.hasText(date) ? LocalDate.parse(date) : LocalDate.now();

        List<Map<String, Object>> resources = new ArrayList<>();
        resources.add(resource("51559757", "이기현", "CSE", "PM"));
        resources.add(resource("51559856", "임준용", "CSE", "TS"));
        resources.add(resource("51559351", "임훈진", "CSE", "PM"));
        resources.add(resource("51559311", "김윤식", "CSE", "PM"));
        resources.add(resource("51551615", "김명균", "CSE", "TS"));
        resources.add(resource("51555199", "황석범", "APP", "PM"));
        resources.add(resource("51555511", "김현수", "APP", "PM"));
        resources.add(resource("51559855", "권양훈", "APP", "PM"));
        if (StringUtils.hasText(team)) {
            resources.removeIf(r -> !team.equals(r.get("team")));
        }

        List<Map<String, Object>> events = new ArrayList<>();
        events.add(event(day, "51559757", "OFFICE_STANDBY", "Office", "08:30", "09:30"));
        events.add(event(day, "51559757", "TRAV_TO", "성남시의료원", "09:30", "10:30"));
        events.add(event(day, "51559757", "WORKING", "성남시의료원 (Repair)", "10:30", "16:00"));
        events.add(event(day, "51559757", "COMPEN", "Compen", "16:00", "17:30"));
        events.add(event(day, "51559856", "TRAV_TO", "고려대학교 구로병원", "08:00", "09:00"));
        events.add(event(day, "51559856", "WORKING", "고려대학교 구로병원 (Installation)", "09:00", "13:00"));
        events.add(event(day, "51559856", "OSR", "강남병원 (PM)", "14:00", "18:00"));
        events.add(event(day, "51559351", "LEAVE", "Training", "09:00", "12:00"));
        events.add(event(day, "51559351", "WORKING", "한림대학교 춘천성심병원 (UI)", "13:00", "17:30"));
        events.add(event(day, "51559311", "LEAVE", "Leave", "09:00", "18:00"));
        events.add(event(day, "51551615", "OFFICE_NOT_STANDBY", "Office", "08:30", "12:00"));
        events.add(event(day, "51551615", "TRAV_TO", "이화여대부속목동병원", "12:30", "13:30"));
        events.add(event(day, "51551615", "WORKING", "이화여대부속목동병원 (VIP Visit)", "13:30", "19:00"));
        events.add(event(day, "51555199", "WORKING", "성남시의료원 (Support)", "09:30", "12:00"));
        events.add(event(day, "51555199", "OFFICE_STANDBY", "Office", "13:00", "17:00"));
        events.add(event(day, "51555511", "OFFICE_STANDBY", "Office", "09:00", "11:00"));
        events.add(event(day, "51555511", "WORKING", "인천광역시의료원 (Installation)", "11:40", "16:00"));
        events.add(event(day, "51559855", "WORKING", "좋은문화병원 (UI)", "10:00", "15:00"));
        events.removeIf(e -> resources.stream().noneMatch(r -> r.get("id").equals(e.get("resourceId"))));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("now", LocalDateTime.now().format(ISO));
        result.put("date", day.toString());
        result.put("resources", resources);
        result.put("events", events);
        return result;
    }

    private static Map<String, Object> resource(String id, String name, String team, String pmts) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("name", name);
        m.put("team", team);
        m.put("pmts", pmts);
        return m;
    }

    private static Map<String, Object> event(LocalDate date, String resourceId, String eventType, String title, String start, String end) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("resourceId", resourceId);
        m.put("eventType", eventType);
        m.put("title", title);
        m.put("start", date.atTime(LocalTime.parse(start)).format(ISO));
        m.put("end", date.atTime(LocalTime.parse(end)).format(ISO));
        return m;
    }
}
