package com.operation.hub.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import com.operation.hub.constants.Constant;

/**
 * 날짜 공통 함수 (CS Webtool 의 DateUtil). 저장하는 날짜는 yyyyMMdd 문자열이고,
 * 화면의 날짜 입력칸(input type=date)은 yyyy-MM-dd 를 쓴다.
 */
public final class DateUtil {

    private static final DateTimeFormatter YMD = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern(Constant.DATE_TIME_FORMAT);

    // 운영일이 바뀌는 시각 (CS Webtool DateUtil.OPERATION_DAY_CHANGE_HOUR)
    public static final int OPERATION_DAY_CHANGE_HOUR = 8;

    private DateUtil() {
    }

    // 오늘 (yyyyMMdd)
    public static String today() {
        return LocalDate.now().format(YMD);
    }

    // 오늘 (운영일, yyyyMMdd): 08시 전이면 어제. 724 CSE Dispatch 의 날짜 기준
    // 예) 12/11 07:59 → 20261210, 12/11 08:00 → 20261211
    public static String operationDay() {
        return LocalDateTime.now().minusHours(OPERATION_DAY_CHANGE_HOUR).toLocalDate().format(YMD);
    }

    // 지금 시각을 pattern 으로 (예: 파일 이름의 yyyyMMddHHmmss)
    public static String now(String pattern) {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(pattern));
    }

    // yyyyMMdd → 날짜 입력칸 값 (yyyy-MM-dd). 여덟 자리가 아니면 그대로 돌려준다
    public static String toInputDate(String yyyyMMdd) {
        if (yyyyMMdd == null || yyyyMMdd.length() != 8) return yyyyMMdd;
        return yyyyMMdd.substring(0, 4) + "-" + yyyyMMdd.substring(4, 6) + "-" + yyyyMMdd.substring(6);
    }

    // 일시 → yyyy-MM-dd HH:mm:ss (JSP, 엑셀처럼 @JsonFormat 이 닿지 않는 곳에서). null 이면 null
    public static String toDateTime(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.format(DATE_TIME);
    }

    // yyyyMMdd → LocalDate. 날짜인지는 isDate 로 먼저 확인한다
    public static LocalDate toDate(String yyyyMMdd) {
        return LocalDate.parse(yyyyMMdd, YMD);
    }

    // LocalDate → yyyyMMdd
    public static String toYmd(LocalDate date) {
        return date.format(YMD);
    }

    // 그 날짜가 속한 주(토 ~ 금)의 { 토요일, 금요일 } (yyyyMMdd). 52시간 집계의 한 주
    // 예) 20261224 → { 20261219, 20261225 }
    public static String[] weekPeriod(String yyyyMMdd) {
        LocalDate saturday = toDate(yyyyMMdd).with(TemporalAdjusters.previousOrSame(DayOfWeek.SATURDAY));
        return new String[]{ toYmd(saturday), toYmd(saturday.plusDays(6)) };
    }

    // 기간이 걸친 모든 주(토 ~ 금)의 { 토요일, 금요일 } 목록 (CS Webtool 의 getBetweenWeekly)
    // 예) 20261218 ~ 20261219 → { 20261212, 20261218 }, { 20261219, 20261225 }
    public static List<String[]> weekPeriodList(String startDate, String endDate) {
        List<String[]> list = new ArrayList<>();
        String[] week = weekPeriod(startDate);
        while (week[0].compareTo(endDate) <= 0) {
            list.add(week);
            week = weekPeriod(toYmd(toDate(week[0]).plusDays(7)));
        }
        return list;
    }

    // yyyyMMdd 를 pattern 으로, 요일은 한글. 예) format("20261218", "yyyy.MM.dd (E)") → 2026.12.18 (금)
    public static String format(String yyyyMMdd, String pattern) {
        return toDate(yyyyMMdd).format(DateTimeFormatter.ofPattern(pattern, Locale.KOREAN));
    }

    // 운행기록부 과세기간의 첫날 (yyyyMMdd): 오늘이 속한 10월 1일 ~ 다음 해 9월 30일의 10월 1일
    // 예) 2026-12-18 → 20261001, 2026-09-30 → 20251001
    public static String serviceCarFirstDay() {
        LocalDate today = LocalDate.now();
        return toYmd(LocalDate.of(today.getMonthValue() >= 10 ? today.getYear() : today.getYear() - 1, 10, 1));
    }

    // 운행기록부 과세기간의 마지막 날 (yyyyMMdd): serviceCarFirstDay 의 다음 해 9월 30일
    public static String serviceCarLastDay() {
        return toYmd(toDate(serviceCarFirstDay()).plusYears(1).minusDays(1));
    }

    // yyyyMMdd 이고 실제 있는 날짜인지 (20261131 은 false)
    public static boolean isDate(String value) {
        if (value == null || !value.matches("^\\d{8}$")) return false;

        try {
            return LocalDate.parse(value, YMD).format(YMD).equals(value);
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    // HHmm 이고 실제 있는 시각인지 (0000 ~ 2359. 2400, 1260 은 false)
    public static boolean isTime(String value) {
        if (value == null || !value.matches("^\\d{4}$")) return false;
        return Integer.parseInt(value.substring(0, 2)) < 24 && Integer.parseInt(value.substring(2)) < 60;
    }
}
