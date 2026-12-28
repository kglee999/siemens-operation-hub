package com.operation.hub.model;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

// CSE/Apps 일별현황의 조회 결과 한 건: 한 사람의 하루 근무시간. 화면에는 사람별로 묶어서 내려준다 (ListResponse)
@Data
public class WorkHoursDaily {

    // siemens_hr_data.idx
    private Long hrIdx;
    private String pernr;
    private String korName;
    // 날짜 (yyyyMMdd)
    private String workdate;
    // 근무시간 (정상), 연장근무시간
    private BigDecimal bhour;
    private BigDecimal ehour;

    // 목록 응답. dateList: 열로 보여 줄 날짜 (yyyyMMdd), list: 사람별 행
    public record ListResponse(List<String> dateList, List<Person> list) {
    }

    // 한 사람의 행. hourList 는 dateList 와 순서와 개수가 같다
    public record Person(String pernr, String korName, List<Hour> hourList) {
    }

    // 하루의 근무시간 (정상), 연장근무시간
    public record Hour(BigDecimal bhour, BigDecimal ehour) {
    }
}
