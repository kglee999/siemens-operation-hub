package com.operation.hub.domain.schedule;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import com.operation.hub.enums.ScheduleType;
import com.operation.hub.enums.ScheduleType.AppService;
import com.operation.hub.enums.ScheduleType.CseService;
import com.operation.hub.enums.ScheduleType.WorkType;
import com.operation.hub.model.Schedule;
import com.operation.hub.model.ScheduleFormOption;

// Schedule.applyDefaults: Work Type / Service 에 맞춰 채우는 기본값
class ScheduleDefaultsTest {

    // 모든 항목을 채운 스케쥴
    private static Schedule full(String team) {
        Schedule s = new Schedule();
        s.setTeam(team);
        s.setDateType(0);
        s.setStartDate("20261231");
        s.setTravelTo("0800");
        s.setArrivalTo("0830");
        s.setLocation("집");
        s.setSearchType("SERIAL_NO");
        s.setEquipmentNo("1041930809");
        s.setEquipmentName("Artis Q");
        s.setContractStatus("On-Call");
        s.setCsSalesApprovalYn(1);
        s.setCsSalesName("이영업");
        s.setEmailSentYn(1);
        s.setNotiRelease(2);
        s.setNotiCheckType(1);
        s.setNotiNo("600005817551");
        s.setNotiTitle("Table");
        s.setNotiPriority("P1");
        s.setUiNumber("AX002 / 26 / P");
        s.setProjectNo("P-1");
        s.setCustomerName("홍길동");
        s.setCustomerEmail("a@b.co");
        s.setStatus(0);
        return s;
    }

    @Test
    @DisplayName("Service 가 아니면 Service 의 항목은 모두 기본값")
    void notService() {
        Schedule s = full("CSE");
        s.applyDefaults(WorkType.LEAVE, null);

        Schedule expected = new Schedule();
        expected.setTeam("CSE");
        expected.setDateType(0);
        expected.setStartDate("20261231");
        expected.setEndDate("20261231");
        expected.setService("");
        expected.setEquipmentName("");
        expected.setStandBy(0);
        expected.setCallAvailable(0);
        expected.setCsSalesApprovalYn(0);
        expected.setNotiRelease(0);
        expected.setNotiCheckType(0);
        expected.setStatus(0);
        assertThat(s).isEqualTo(expected);
    }

    @Test
    @DisplayName("Mobile Work 만 Location 을 남긴다")
    void mobileWork() {
        Schedule s = full("CSE");
        s.applyDefaults(WorkType.MOBILE_WORK, null);
        assertThat(s.getLocation()).isEqualTo("집");
    }

    @Test
    @DisplayName("Repair 가 받는 항목은 남기고, 받지 않는 항목만 비운다")
    void repair() {
        Schedule s = full("CSE");
        s.applyDefaults(WorkType.SERVICE, CseService.REPAIR);

        assertThat(s.getService()).isEqualTo("C01");
        assertThat(s.getNotiType()).isEqualTo("MS");
        assertThat(s.getCode()).isEqualTo("RESR");
        assertThat(s.getTravelTo()).isEqualTo("0800");
        assertThat(s.getEquipmentNo()).isEqualTo("1041930809");
        assertThat(s.getCsSalesName()).isEqualTo("이영업");
        assertThat(s.getNotiTitle()).isEqualTo("Table");
        assertThat(s.getLocation()).isNull();
        assertThat(s.getEmailSentYn()).isNull();
        assertThat(s.getUiNumber()).isNull();
        assertThat(s.getProjectNo()).isNull();
        assertThat(s.getCustomerName()).isNull();
    }

    @Test
    @DisplayName("고르지 않은 구분 값은 0, equipment_name 은 빈 문자열")
    void emptyValues() {
        Schedule s = new Schedule();
        s.setTeam("CSE");
        s.setDateType(0);
        s.applyDefaults(WorkType.SERVICE, CseService.REPAIR);

        assertThat(s.getStandBy()).isZero();
        assertThat(s.getCallAvailable()).isZero();
        assertThat(s.getCsSalesApprovalYn()).isZero();
        assertThat(s.getNotiRelease()).isZero();
        assertThat(s.getNotiCheckType()).isZero();
        assertThat(s.getEquipmentName()).isEmpty();
        // 승인 메일은 0 이 "미발송" 이라 기본값을 넣지 않는다
        assertThat(s.getEmailSentYn()).isNull();
    }

    @Test
    @DisplayName("이미 고른 구분 값은 바꾸지 않는다")
    void keepSelected() {
        Schedule s = full("CSE");
        s.setStandBy(2);
        s.setCallAvailable(1);
        s.applyDefaults(WorkType.SERVICE, CseService.REPAIR);

        assertThat(s.getStandBy()).isEqualTo(2);
        assertThat(s.getCallAvailable()).isEqualTo(1);
        assertThat(s.getCsSalesApprovalYn()).isEqualTo(1);
        assertThat(s.getNotiRelease()).isEqualTo(2);
        assertThat(s.getNotiCheckType()).isEqualTo(1);
    }

    @Test
    @DisplayName("Long-term 의 종료일은 그대로 둔다")
    void longTermEndDate() {
        Schedule s = full("CSE");
        s.setDateType(1);
        s.setEndDate("20270102");
        s.applyDefaults(WorkType.SERVICE, CseService.REPAIR);
        assertThat(s.getEndDate()).isEqualTo("20270102");
    }

    @ParameterizedTest
    @CsvSource({"SERIAL_NO,On-Call,true", "SERIAL_NO,Contract,false", "SERIAL_NO,,false", "DUMMY,On-Call,false"})
    @DisplayName("CS Sales 승인은 검색해서 고른 On-Call 장비만 남긴다")
    void csSales(String searchType, String contractStatus, boolean isKept) {
        Schedule s = full("CSE");
        s.setSearchType(searchType);
        s.setContractStatus(contractStatus);
        s.applyDefaults(WorkType.SERVICE, CseService.RELOCATION);

        assertThat(s.getCsSalesApprovalYn()).isEqualTo(isKept ? 1 : 0);
        assertThat(s.getCsSalesName()).isEqualTo(isKept ? "이영업" : null);
    }

    @Test
    @DisplayName("노티있음이면 신규 / 기존 구분과 노티 제목을 비우고 번호는 남긴다")
    void notiHas() {
        Schedule s = full("CSE");
        s.setNotiRelease(1);
        s.applyDefaults(WorkType.SERVICE, CseService.REPAIR);

        assertThat(s.getNotiCheckType()).isZero();
        assertThat(s.getNotiTitle()).isNull();
        assertThat(s.getNotiPriority()).isNull();
        assertThat(s.getNotiNo()).isEqualTo("600005817551");
    }

    // 팀과 그 팀이 고를 수 있는 Service 전체
    private static Stream<Arguments> allServices() {
        return Stream.of("CSE", "APP")
                .flatMap(team -> ScheduleType.serviceList(team).stream().map(v -> Arguments.of(team, v)));
    }

    @ParameterizedTest
    @MethodSource("allServices")
    @DisplayName("모든 Service: formOption 이 받는 항목만 남고 나머지는 비운다")
    void byFormOption(String team, ScheduleType.ServiceItem service) {
        ScheduleFormOption option = service.getFormOption();
        Schedule s = full(team);
        s.applyDefaults(WorkType.SERVICE, service);

        assertThat(s.getService()).isEqualTo(service.getCode());
        assertThat(s.getNotiType()).isEqualTo(service.getNotiType().name());
        assertThat(s.getTravelTo() != null).as("travel").isEqualTo("CSE".equals(team) && option.isTravel());
        assertThat(s.getEquipmentNo() != null).as("equipment").isEqualTo(option.getContractRule() != null);
        assertThat(s.getCsSalesName() != null).as("csSales").isEqualTo(option.isCsSales());
        assertThat(s.getEmailSentYn() != null).as("mail").isEqualTo(option.getMail() != null);
        assertThat(s.getNotiNo() != null).as("noti").isEqualTo(option.isNoti());
        assertThat(s.getNotiTitle() != null).as("notiTitle").isEqualTo(option.isNotiTitle() || option.isEscalation());
        assertThat(s.getUiNumber() != null).as("uiNumber").isEqualTo(option.isUiNumber());
        assertThat(s.getProjectNo() != null).as("projectNo").isEqualTo(option.isProjectNo());
        assertThat(s.getCustomerName() != null).as("customer").isEqualTo(option.isCustomer());
        assertThat(s.getStatus()).as("status").isEqualTo(option.isEscalation() ? 1 : 0);
    }

    @Test
    @DisplayName("Escalation 은 숨김으로, 노티 제목은 남긴다")
    void escalation() {
        Schedule s = full("CSE");
        s.applyDefaults(WorkType.SERVICE, CseService.ESCALATION);

        assertThat(s.getStatus()).isEqualTo(1);
        assertThat(s.getNotiTitle()).isEqualTo("Table");
        assertThat(s.getNotiRelease()).isZero();
        assertThat(s.getNotiNo()).isNull();
        assertThat(s.getCsSalesApprovalYn()).isZero();
    }

    @Test
    @DisplayName("APP Support 는 고객 정보를 남기고 Travel 시간은 비운다")
    void appSupport() {
        Schedule s = full("APP");
        s.applyDefaults(WorkType.SERVICE, AppService.SUPPORT);

        assertThat(s.getCustomerName()).isEqualTo("홍길동");
        assertThat(s.getTravelTo()).isNull();
        assertThat(s.getNotiRelease()).isZero();
        assertThat(s.getCode()).isNull();
    }
}
