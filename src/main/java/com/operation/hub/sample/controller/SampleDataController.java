package com.operation.hub.sample.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 퍼블(샘플) 화면의 목록 데이터. 화면은 siemens.dataTable 의 url 옵션으로 비동기 조회한다.
 * 실제 화면에서는 화면별 컨트롤러가 검색 조건을 받아 목록(List)을 JSON 으로 돌려준다.
 */
@Controller
public class SampleDataController {

    /** 고정 샘플 목록: classpath sample/data/{name}.json (JSON 배열). 검색 조건은 받지만 쓰지 않는다. */
    @GetMapping("/sample/data/{name:[a-z0-9-]+}")
    public ResponseEntity<Resource> list(@PathVariable String name) {
        Resource json = new ClassPathResource("sample/data/" + name + ".json");
        if (!json.exists()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(json);
    }

    /** 샘플 엔지니어 {사번, 이름, Plant, Team, Region} */
    private static final String[][] ENGINEERS = {
        {"10230145", "김민수", "DI", "CSE", "SG"},
        {"10230212", "이준호", "DI", "CSE", "SG"},
        {"10231087", "박성진", "DI", "CSE", "RE"},
        {"10232264", "최영훈", "DI", "CSE", "RW"},
        {"10233391", "정대현", "DI", "CSE", "RW"},
        {"10234410", "한지은", "DI", "APP", "SG"},
        {"10235528", "오세영", "DI", "APP", "RE"},
        {"10240173", "강동원", "DX", "CSE", "SG"},
        {"10241306", "임재범", "DX", "CSE", "RW"},
        {"10242459", "배수지", "DX", "APP", "SG"}
    };

    private static final double[] EXTRA = {0, 0, 0, 0.5, 0, 1, 0, 2, 0, 0, 1.5, 0, 3.5, 0, 0, 2.5, 0};

    /**
     * CSE/Apps 일별현황 (샘플). 엔지니어 한 명이 한 줄이고, 날짜(yyyy-MM-dd)별 정상 / 연장 근무시간이 hours 에 들어 있다.
     * 예) { "pernr": "10230145", "name": "김민수", "hours": { "2026-11-02": [8.0, 0.5], ... } }
     */
    @GetMapping("/sample/egn/daily/data")
    @ResponseBody
    public List<Map<String, Object>> daily(@RequestParam String firstDate, @RequestParam String lastDate,
                                           @RequestParam(required = false) String team,
                                           @RequestParam(required = false) String region,
                                           @RequestParam(required = false) String searchNum) {
        LocalDate from = LocalDate.parse(firstDate);
        LocalDate to = LocalDate.parse(lastDate);
        LocalDate today = LocalDate.now();

        List<Map<String, Object>> rows = new ArrayList<>();
        for (int i = 0; i < ENGINEERS.length; i++) {
            String[] e = ENGINEERS[i];
            if (StringUtils.hasText(team) && !team.equals(e[3])) continue;
            if (StringUtils.hasText(region) && !region.equals(e[4])) continue;
            if (StringUtils.hasText(searchNum) && !e[1].contains(searchNum.trim())) continue;

            Map<String, double[]> hours = new LinkedHashMap<>();
            for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
                hours.put(d.toString(), hours(i, d, today));
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("pernr", e[0]);
            row.put("name", e[1]);
            row.put("hours", hours);
            rows.add(row);
        }
        return rows;
    }

    /** 날짜 / 엔지니어별로 항상 같은 값이 나오는 샘플 근무시간 {정상, 연장} */
    private static double[] hours(int engineer, LocalDate d, LocalDate today) {
        if (d.isAfter(today)) return new double[] {0, 0};
        int n = (engineer * 31 + d.getDayOfMonth() * 7 + (d.getMonthValue() - 1) * 3) % 17;
        int dow = d.getDayOfWeek().getValue();
        if (dow >= 6) return n == 3 ? new double[] {4, 0} : n == 9 ? new double[] {8, 1.5} : new double[] {0, 0};
        if (n == 5) return new double[] {0, 0};   // 휴가
        double base = n == 2 ? 4 : n == 11 ? 6.5 : 8;
        return new double[] {base, base < 8 ? 0 : EXTRA[n]};
    }
}
