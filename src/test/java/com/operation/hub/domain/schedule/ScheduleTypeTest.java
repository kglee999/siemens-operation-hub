package com.operation.hub.domain.schedule;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import com.operation.hub.enums.HrType;
import com.operation.hub.enums.ScheduleType;

// 스케쥴 Service 목록과 등록 화면 규칙 (ScheduleType). 화면은 formRules 를 JSON 으로 받아 항목을 보이고 숨긴다
class ScheduleTypeTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    void serviceCodesAreUnique() {
        List<String> codes = Stream.of("CSE", "APP").flatMap(team -> ScheduleType.serviceList(team).stream()).map(ScheduleType.ServiceItem::getCode).toList();
        assertThat(codes).doesNotHaveDuplicates();
    }

    @Test
    void serviceListByTeam() {
        assertThat(ScheduleType.serviceList("CSE")).allMatch(v -> v.getCode().startsWith("C"));
        assertThat(ScheduleType.serviceList("APP")).allMatch(v -> v.getCode().startsWith("A"));
        assertThat(ScheduleType.isServiceOf("CSE", "A01")).isFalse();
        assertThat(ScheduleType.isServiceOf("APP", "A06")).isTrue();
        assertThat(ScheduleType.serviceName("A06")).isEqualTo("UI");
    }

    // CCC / Others / 팀이 없거나 모르는 값은 스케쥴을 등록하지 않는다
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "CCC", "Others", "XXX" })
    void otherTeamsCannotRegister(String team) {
        assertThat(ScheduleType.formTeam(team)).isNull();
        assertThat(ScheduleType.serviceList(team)).isEmpty();
        assertThat(ScheduleType.formRules(team)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = { "CSE", "RSC" })
    void rscIsCse(String team) {
        assertThat(ScheduleType.formTeam(team)).isEqualTo(HrType.TEAM.CSE);
        assertThat(ScheduleType.serviceList(team)).containsExactly(ScheduleType.CseService.values());
        assertThat(ScheduleType.formRules(team)).containsOnlyKeys(ScheduleType.formRules("CSE").keySet());
    }

    @Test
    void appTeamIsApp() {
        assertThat(ScheduleType.formTeam("APP")).isEqualTo(HrType.TEAM.APP);
        assertThat(ScheduleType.serviceList("APP")).containsExactly(ScheduleType.AppService.values());
    }

    @Test
    void findByCode() {
        assertThat(ScheduleType.WorkType.of("05")).isEqualTo(ScheduleType.WorkType.MOBILE_WORK);
        assertThat(ScheduleType.WorkType.of("99")).isNull();
        assertThat(ScheduleType.WorkType.of(null)).isNull();
        assertThat(ScheduleType.findService("CSE", "C01")).isEqualTo(ScheduleType.CseService.REPAIR);
        assertThat(ScheduleType.findService("CSE", "A01")).isNull();
        assertThat(ScheduleType.findService("CSE", null)).isNull();
    }

    @Test
    void codeIs() {
        assertThat(ScheduleType.NotiRelease.YES.is(1)).isTrue();
        assertThat(ScheduleType.NotiRelease.YES.is(2)).isFalse();
        assertThat(ScheduleType.NotiRelease.YES.is(null)).isFalse();
    }

    @Test
    void formRulesJson() {
        JsonNode cse = jsonMapper.readTree(jsonMapper.writeValueAsString(ScheduleType.formRules("CSE")));

        // Repair: 장비(계약 상태 규칙은 이름만, 내용은 JSP), 신규노티는 제목 + Priority
        JsonNode repair = cse.get("C01");
        assertThat(repair.get("contractRule").asString()).isEqualTo("SERVICE");
        assertThat(repair.get("csSales").asBoolean()).isTrue();
        assertThat(repair.get("notiReq").asBoolean()).isTrue();
        assertThat(repair.get("notiTitle").asBoolean()).isTrue();
        assertThat(repair.get("notiPrefix").asString()).isEqualTo("6");
        assertThat(repair.get("travel").asBoolean()).isTrue();

        // Installation: Installation 이 아닌 장비는 막는다
        assertThat(cse.get("C02").get("contractRule").asString()).isEqualTo("INSTALL");
        // UI: 노티 번호는 9 로 시작
        assertThat(cse.get("C03").get("notiPrefix").asString()).isEqualTo("9");
        // 724 Standby: 장비 없음, 노티있음 / 노티요청만, Travel 없음
        assertThat(cse.get("C08").get("contractRule").isNull()).isTrue();
        assertThat(cse.get("C08").get("noti").asBoolean()).isTrue();
        assertThat(cse.get("C08").get("notiReq").asBoolean()).isFalse();
        assertThat(cse.get("C08").get("travel").asBoolean()).isFalse();

        // APP Support: 고객 정보
        JsonNode app = jsonMapper.readTree(jsonMapper.writeValueAsString(ScheduleType.formRules("APP")));
        assertThat(app.get("A01").get("customer").asBoolean()).isTrue();
        assertThat(app.get("A05").get("mail").asString()).isEqualTo("Sales Support");
    }

    // Service 마다 받는 항목 (화면 순서). 규칙을 바꾸면 여기도 같이 바꾼다
    @ParameterizedTest
    @CsvSource({
            "C01, travel contractRule csSales noti notiReq notiList notiTitle",
            "C02, travel contractRule dummy noti notiReq notiList notiNewNo projectNo",
            "C03, travel contractRule csSales noti notiReq notiUnknown uiNumber",
            "C04, travel contractRule csSales noti notiReq notiList",
            "C05, travel contractRule csSales noti notiReq notiList",
            "C06, travel contractRule noti notiReq notiList",
            "C07, travel mail noti notiReq notiList notiBl",
            "C08, noti notiList",
            "C09, travel contractRule dummy csSales noti notiReq notiList projectNo",
            "C10, travel contractRule dummy csSales noti notiReq notiList notiNewNo projectNo",
            "C11, travel contractRule escalation",
            "A01, travel contractRule csSales customer",
            "A02, travel contractRule csSales customer",
            "A03, travel contractRule csSales customer",
            "A04, travel contractRule dummy csSales noti notiReq notiUnknown projectNo",
            "A05, travel mail noti notiReq notiList notiUnknown notiBl",
            "A06, travel contractRule csSales noti notiReq notiUnknown uiNumber",
            "A07, travel contractRule escalation",
            "A08, travel contractRule dummy csSales noti notiReq notiUnknown projectNo"
    })
    void formOptionByService(String code, String items) {
        String team = code.startsWith("A") ? "APP" : "CSE";
        JsonNode rule = jsonMapper.readTree(jsonMapper.writeValueAsString(ScheduleType.formRules(team))).get(code);
        List<String> received = rule.propertyStream()
                .filter(v -> !"notiPrefix".equals(v.getKey()))
                .filter(v -> !v.getValue().isNull() && !(v.getValue().isBoolean() && !v.getValue().asBoolean()))
                .map(Map.Entry::getKey)
                .toList();
        assertThat(received).containsExactlyInAnyOrder(items.split(" "));
    }
}
