package com.operation.hub.model;

import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.operation.hub.enums.PmtsType;
import org.springframework.util.StringUtils;

import com.operation.hub.annotation.ValidEnum;

import lombok.Data;

/**
 * PM/TS 그룹 관리 그리드의 한 행: 대상 CSE 한 명과 그 해의 1 ~ 12월 그룹 (CS Webtool 의 AdmPmTsVO).
 * 목록 조회(PmtsMapper.findAll)가 채우고, 저장할 때는 화면이 hrIdx 와 month1 ~ month12 를 보낸다.
 * 월 값은 빈 값, PM, TS 중 하나다.
 */
@Data
public class PmtsData {

    private static final String MONTH_MESSAGE = "PM, TS 둘중 하나의 값만 입력이 가능합니다.";

    // 대상 사용자 (siemens_hr_data.idx)
    private Long hrIdx;
    // 사번 (Personnel No). CS Webtool 의 신규 사번 EmplNumP58
    private String pernr;
    private String korName;
    private String team;
    private String mainModality;
    private String region;

    @ValidEnum(enumClass = PmtsType.class, ignoreCase = true, message = MONTH_MESSAGE)
    private String month1;
    @ValidEnum(enumClass = PmtsType.class, ignoreCase = true, message = MONTH_MESSAGE)
    private String month2;
    @ValidEnum(enumClass = PmtsType.class, ignoreCase = true, message = MONTH_MESSAGE)
    private String month3;
    @ValidEnum(enumClass = PmtsType.class, ignoreCase = true, message = MONTH_MESSAGE)
    private String month4;
    @ValidEnum(enumClass = PmtsType.class, ignoreCase = true, message = MONTH_MESSAGE)
    private String month5;
    @ValidEnum(enumClass = PmtsType.class, ignoreCase = true, message = MONTH_MESSAGE)
    private String month6;
    @ValidEnum(enumClass = PmtsType.class, ignoreCase = true, message = MONTH_MESSAGE)
    private String month7;
    @ValidEnum(enumClass = PmtsType.class, ignoreCase = true, message = MONTH_MESSAGE)
    private String month8;
    @ValidEnum(enumClass = PmtsType.class, ignoreCase = true, message = MONTH_MESSAGE)
    private String month9;
    @ValidEnum(enumClass = PmtsType.class, ignoreCase = true, message = MONTH_MESSAGE)
    private String month10;
    @ValidEnum(enumClass = PmtsType.class, ignoreCase = true, message = MONTH_MESSAGE)
    private String month11;
    @ValidEnum(enumClass = PmtsType.class, ignoreCase = true, message = MONTH_MESSAGE)
    private String month12;

    // CSE 정보: "Team / Main Modality / Region / 이름" (CS Webtool 의 "PlantName / ViewCCName / Region / KorName"). 빈 값은 뺀다
    public String getCse() {
        return Stream.of(team, mainModality, region, korName)
                .filter(StringUtils::hasText)
                .collect(Collectors.joining(" / "));
    }

    // m 월(1 ~ 12)의 값. getter 이름이 아니라서 JSON 에는 나가지 않는다
    public String month(int m) {
        return switch (m) {
            case 1 -> month1;
            case 2 -> month2;
            case 3 -> month3;
            case 4 -> month4;
            case 5 -> month5;
            case 6 -> month6;
            case 7 -> month7;
            case 8 -> month8;
            case 9 -> month9;
            case 10 -> month10;
            case 11 -> month11;
            case 12 -> month12;
            default -> throw new IllegalArgumentException("month: " + m);
        };
    }
}
