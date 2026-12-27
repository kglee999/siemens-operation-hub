package com.operation.hub.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("날짜 공통 함수")
class DateUtilTest {

    @ParameterizedTest(name = "{0} → {1} ~ {2}")
    @CsvSource({
            "20261218, 20261212, 20261218",   // 금요일: 그 주의 마지막 날
            "20261219, 20261219, 20261225",   // 토요일: 새 주의 첫날
            "20261220, 20261219, 20261225",   // 일요일
            "20261224, 20261219, 20261225",
            "20270101, 20261226, 20270101",   // 해가 바뀌는 주
            "20280229, 20280226, 20280303"    // 윤년
    })
    @DisplayName("weekPeriod: 그 날짜가 속한 토 ~ 금")
    void weekPeriod(String date, String start, String end) {
        assertThat(DateUtil.weekPeriod(date)).containsExactly(start, end);
        assertThat(DateUtil.toDate(start).getDayOfWeek()).isEqualTo(DayOfWeek.SATURDAY);
    }

    @Test
    @DisplayName("weekPeriodList: 기간이 걸친 모든 주의 토 ~ 금")
    void weekPeriodList() {
        assertThat(DateUtil.weekPeriodList("20261214", "20261214")).containsExactly(new String[] { "20261212", "20261218" });
        // 금요일 ~ 토요일이면 두 주, 해가 바뀌어도 이어진다
        assertThat(DateUtil.weekPeriodList("20261218", "20261219")).containsExactly(
            new String[] { "20261212", "20261218" }, new String[] { "20261219", "20261225" });
        assertThat(DateUtil.weekPeriodList("20261226", "20270102")).containsExactly(
            new String[] { "20261226", "20270101" }, new String[] { "20270102", "20270108" });
        assertThat(DateUtil.weekPeriodList("20261219", "20261218")).isEmpty();
    }

    @Test
    @DisplayName("isDate: 실제 있는 yyyyMMdd 만")
    void isDate() {
        assertThat(DateUtil.isDate("20261226")).isTrue();
        assertThat(DateUtil.isDate("20280229")).isTrue();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "20261131", "20260229", "2026-12-26", "2026122", "abcdefgh"})
    @DisplayName("isDate: 없는 날짜와 다른 형식은 false")
    void isNotDate(String value) {
        assertThat(DateUtil.isDate(value)).isFalse();
    }

    @ParameterizedTest
    @CsvSource({"0000, true", "2359, true", "2400, false", "1260, false", "900, false", "09:0, false"})
    @DisplayName("isTime: 0000 ~ 2359")
    void isTime(String value, boolean expected) {
        assertThat(DateUtil.isTime(value)).isEqualTo(expected);
    }

    @Test
    @DisplayName("형식 바꾸기: 입력칸 값, 일시, 한글 요일")
    void formats() {
        assertThat(DateUtil.toInputDate("20261226")).isEqualTo("2026-12-26");
        assertThat(DateUtil.toInputDate("2026")).isEqualTo("2026");
        assertThat(DateUtil.toInputDate(null)).isNull();
        assertThat(DateUtil.toDateTime(LocalDateTime.of(2026, 12, 26, 9, 5, 7))).isEqualTo("2026-12-26 09:05:07");
        assertThat(DateUtil.toDateTime(null)).isNull();
        assertThat(DateUtil.format("20261218", "yyyy.MM.dd (E)")).isEqualTo("2026.12.18 (금)");
        assertThat(DateUtil.toYmd(DateUtil.toDate("20261226"))).isEqualTo("20261226");
    }

    @Test
    @DisplayName("운행기록부 과세기간: 오늘이 들어 있는 10월 1일 ~ 다음 해 9월 30일")
    void serviceCarPeriod() {
        String today = DateUtil.toYmd(LocalDate.now());
        assertThat(DateUtil.serviceCarFirstDay()).endsWith("1001").isLessThanOrEqualTo(today);
        assertThat(DateUtil.serviceCarLastDay()).endsWith("0930").isGreaterThanOrEqualTo(today);
    }
}
