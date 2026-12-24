package com.operation.hub.domain.schedule;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import com.operation.hub.enums.ScheduleType;

// 스케쥴 Service 목록과 등록 화면 규칙 (ScheduleType). 화면은 formRules 를 JSON 으로 받아 항목을 보이고 숨긴다
class ScheduleTypeTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    void serviceCodesAreUnique() {
        List<String> codes = ScheduleType.serviceList(null).stream().map(ScheduleType.ServiceItem::getCode).toList();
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

    @Test
    void formRulesJson() {
        JsonNode cse = jsonMapper.readTree(jsonMapper.writeValueAsString(ScheduleType.formRules("CSE")));

        // Repair: 장비(Contract Status 규칙은 객체), 노티 FULL, 신규노티는 제목 + Priority
        JsonNode repair = cse.get("C01");
        assertThat(repair.get("equip").get("block").get("Installation").asString()).startsWith("아직 설치 중인 장비입니다.");
        assertThat(repair.get("equip").get("sales").asBoolean()).isTrue();
        assertThat(repair.get("noti").asString()).isEqualTo("FULL");
        assertThat(repair.get("newNoti").asString()).isEqualTo("TITLE");
        assertThat(repair.get("notiPrefix").asString()).isEqualTo("6");
        assertThat(repair.get("travel").asBoolean()).isTrue();

        // Installation: Installation 이 아닌 장비는 막는다
        assertThat(cse.get("C02").get("equip").get("notInstall").asString()).isEqualTo("BLOCK");
        assertThat(cse.get("C02").get("equip").get("notInstallText").asString()).contains("Installation");
        // UI: 노티 번호는 9 로 시작
        assertThat(cse.get("C03").get("notiPrefix").asString()).isEqualTo("9");
        // 724 Standby: 장비 없음, 노티 SIMPLE, Travel 없음
        assertThat(cse.get("C08").get("equip").isNull()).isTrue();
        assertThat(cse.get("C08").get("noti").asString()).isEqualTo("SIMPLE");
        assertThat(cse.get("C08").get("travel").asBoolean()).isFalse();

        // APP Support: 고객 정보
        JsonNode app = jsonMapper.readTree(jsonMapper.writeValueAsString(ScheduleType.formRules("APP")));
        assertThat(app.get("A01").get("customer").asBoolean()).isTrue();
        assertThat(app.get("A05").get("mail").asString()).isEqualTo("Sales Support");
    }
}
