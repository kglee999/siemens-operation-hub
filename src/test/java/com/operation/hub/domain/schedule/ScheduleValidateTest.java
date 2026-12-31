package com.operation.hub.domain.schedule;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import com.operation.hub.enums.ErrorCode;
import com.operation.hub.enums.ScheduleType;
import com.operation.hub.exception.BusinessException;
import com.operation.hub.model.Schedule;

// Schedule.validate: 저장 전에 서버가 확인하는 꼭 필요한 값 (기간, 시간, 팀의 Service, 장비, 노티 번호)
class ScheduleValidateTest {

    // 문제없는 One Day 스케쥴 (장비를 고르고 노티있음)
    private static Schedule valid(String team, String service) {
        Schedule s = new Schedule();
        s.setTeam(team);
        s.setDateType(0);
        s.setStartDate("20261231");
        s.setStartTime("0900");
        s.setEndTime("1800");
        s.setWorkType("01");
        s.setService(service);
        s.setSearchType("SERIAL_NO");
        s.setEquipmentNo("1041930809");
        s.setNotiRelease(1);
        s.setNotiNo("C03".equals(service) || "A06".equals(service) ? "900005817551" : "600005817551");
        return s;
    }

    private static void assertInvalid(Schedule s, ErrorCode errorCode) {
        assertThatThrownBy(s::validate).isInstanceOf(BusinessException.class).hasMessage(errorCode.name());
    }

    // 팀이 고를 수 있는 모든 Service
    private static Stream<Schedule> allServices() {
        return Stream.of("CSE", "APP")
                .flatMap(team -> ScheduleType.serviceList(team).stream().map(v -> valid(team, v.getCode())));
    }

    @ParameterizedTest
    @MethodSource("allServices")
    @DisplayName("필요한 값이 있으면 모든 Service 가 통과한다")
    void allServicesPass(Schedule s) {
        assertThatCode(s::validate).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource({"02", "03", "04", "05", "06", "07"})
    @DisplayName("Service 가 아닌 Work Type 은 Service / 장비 / 노티 없이 통과한다")
    void otherWorkTypes(String workType) {
        Schedule s = valid("CSE", null);
        s.setWorkType(workType);
        s.setEquipmentNo(null);
        s.setNotiNo(null);
        assertThatCode(s::validate).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource({"CSE,A01", "APP,C01", "CSE,X99", "CSE,"})
    @DisplayName("팀이 고를 수 없거나 없는 Service")
    void serviceOfOtherTeam(String team, String service) {
        assertInvalid(valid(team, service), ErrorCode.SCHEDULE_SERVICE_INVALID);
    }

    @ParameterizedTest
    @CsvSource({"20261131", "20260229", "2026-1-1", "''"})
    @DisplayName("실제 없는 시작일")
    void startDate(String startDate) {
        Schedule s = valid("CSE", "C01");
        s.setStartDate(startDate);
        assertInvalid(s, ErrorCode.SCHEDULE_DATE_INVALID);
    }

    @ParameterizedTest
    @CsvSource({"20261230,SCHEDULE_PERIOD_INVALID", "20261232,SCHEDULE_DATE_INVALID", ",SCHEDULE_DATE_INVALID"})
    @DisplayName("Long-term 의 종료일이 빠르거나 없다")
    void endDate(String endDate, ErrorCode errorCode) {
        Schedule s = valid("CSE", "C01");
        s.setDateType(1);
        s.setEndDate(endDate);
        assertInvalid(s, errorCode);
    }

    @Test
    @DisplayName("Long-term 은 시작일과 종료일이 같아도 되고, 종료시간이 시작시간보다 빨라도 된다")
    void longTerm() {
        Schedule s = valid("CSE", "C01");
        s.setDateType(1);
        s.setEndDate("20261231");
        s.setStartTime("2200");
        s.setEndTime("0600");
        assertThatCode(s::validate).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource({
            "0900,0901,",
            "0000,2359,",
            "0900,0900,SCHEDULE_TIME_PERIOD_INVALID",
            "1800,0900,SCHEDULE_TIME_PERIOD_INVALID",
            "0900,2400,SCHEDULE_TIME_INVALID",
            "0960,1800,SCHEDULE_TIME_INVALID",
            ",1800,SCHEDULE_TIME_INVALID",
            "0900,,SCHEDULE_TIME_INVALID"
    })
    @DisplayName("One Day 의 시작 / 종료 시간")
    void time(String startTime, String endTime, ErrorCode errorCode) {
        Schedule s = valid("CSE", "C01");
        s.setStartTime(startTime);
        s.setEndTime(endTime);

        if (errorCode == null) {
            assertThatCode(s::validate).doesNotThrowAnyException();
        } else {
            assertInvalid(s, errorCode);
        }
    }

    @Test
    @DisplayName("장비를 받는 Service 는 장비 번호가 필요하고, Dummy 는 없어도 된다")
    void equipment() {
        Schedule s = valid("CSE", "C02");
        s.setEquipmentNo(null);
        assertInvalid(s, ErrorCode.SCHEDULE_EQUIPMENT_REQUIRED);

        s.setSearchType("DUMMY");
        assertThatCode(s::validate).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("장비를 받지 않는 Service(724 Standby)는 장비 번호를 보지 않는다")
    void noEquipment() {
        Schedule s = valid("CSE", "C08");
        s.setEquipmentNo(null);
        assertThatCode(s::validate).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource({
            "C01,600005817551,true",
            "C01,900005817551,false",
            "C01,60000581755,false",
            "C01,6000058175510,false",
            "C01,60000581755A,false",
            "C01,,false",
            "C03,900005817551,true",
            "C03,600005817551,false"
    })
    @DisplayName("노티있음의 노티 번호: 6 (UI 는 9) 으로 시작하는 12자리 숫자")
    void notiNo(String service, String notiNo, boolean isValid) {
        Schedule s = valid("CSE", service);
        s.setNotiNo(notiNo);

        if (isValid) {
            assertThatCode(s::validate).doesNotThrowAnyException();
        } else {
            assertInvalid(s, ErrorCode.SCHEDULE_NOTI_NO_INVALID);
        }
    }

    @Test
    @DisplayName("노티요청은 노티 번호가 없어도 된다")
    void notiRequest() {
        Schedule s = valid("CSE", "C01");
        s.setNotiRelease(2);
        s.setNotiCheckType(1);
        s.setNotiNo(null);
        assertThatCode(s::validate).doesNotThrowAnyException();
    }
}
