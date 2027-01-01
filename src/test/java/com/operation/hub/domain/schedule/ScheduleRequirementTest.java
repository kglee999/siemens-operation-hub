package com.operation.hub.domain.schedule;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.operation.hub.enums.ScheduleType;
import com.operation.hub.enums.ScheduleType.WorkType;
import com.operation.hub.model.ScheduleFormOption;

/**
 * 스케쥴 등록 항목의 ON / OFF 를 요구사항 문서("3. My Schedule.xlsx", "Mobile Work.xlsx")와 비교한다.
 * 문서와 다른 곳은 KNOWN_DIFFERENCES 에 적어 둔다. 규칙을 고쳐 차이가 없어지거나 새 차이가 생기면 실패하므로 그때 목록을 같이 고친다.
 */
class ScheduleRequirementTest {

    // Standby / 통화연결은 문서와 달리 CSE 의 모든 스케쥴에서 받는다 (2026-12-30 요청)
    // 문서에서 받는(ON) 항목: 팀, Work Type, Service, 항목들. 적지 않은 항목은 OFF
    // notiList 는 노티요청에서 고르는 기존 노티 목록, notiUnknown 은 확인불가, equip 은 장비 검색,
    // applicationType 은 장비 목록의 Application Type 열, monitorHidden 은 Real-time Monitor 를 묻지 않고 숨김
    private static final List<String> REQUIREMENTS = List.of(
            // 3. My Schedule.xlsx: CSE_* 시트. UI 는 "CSE 와 동일" 이라고 적힌 APP_Service_UI 시트 + CSE 공통 항목(통화연결, Travel)
            "CSE 01 C01 standBy callAvailable travel equip csSales noti notiReq notiList notiTitle",
            "CSE 01 C02 standBy callAvailable travel equip dummy noti notiReq notiList projectNo",
            "CSE 01 C03 standBy callAvailable travel equip csSales noti notiReq notiUnknown uiNumber",
            "CSE 01 C04 standBy callAvailable travel equip csSales noti notiReq notiList",
            "CSE 01 C05 standBy callAvailable travel equip csSales noti notiReq notiList",
            "CSE 01 C06 standBy callAvailable travel equip noti notiReq notiList",
            "CSE 01 C07 standBy callAvailable travel mail noti notiReq notiList notiBl",
            "CSE 01 C08 standBy callAvailable noti notiList",
            "CSE 01 C09 standBy callAvailable travel equip dummy csSales noti notiReq notiList projectNo",
            "CSE 01 C10 standBy callAvailable travel equip dummy csSales noti notiReq notiList projectNo",
            "CSE 01 C11 standBy callAvailable equip notiTitle monitorHidden",
            // 3. My Schedule.xlsx: APP_* / Escalation 시트
            "APP 01 A01 equip applicationType csSales customer",
            "APP 01 A02 equip applicationType csSales customer",
            "APP 01 A03 equip applicationType csSales customer",
            "APP 01 A04 equip dummy csSales noti notiReq notiUnknown projectNo",
            "APP 01 A05 mail noti notiReq notiUnknown notiBl",
            "APP 01 A06 equip csSales noti notiReq notiUnknown uiNumber",
            "APP 01 A07 equip notiTitle monitorHidden",
            "APP 01 A08 equip dummy csSales noti notiReq notiUnknown projectNo",
            // 3. My Schedule.xlsx: CSE_Other Schedule Type / APP_Other Schedule Type 시트
            "CSE 02 - standBy callAvailable",
            "CSE 03 - standBy callAvailable",
            "CSE 04 - standBy callAvailable",
            "CSE 06 - standBy callAvailable",
            "CSE 07 - standBy callAvailable",
            "APP 02 -",
            "APP 03 -",
            "APP 04 -",
            "APP 06 -",
            "APP 07 -",
            // Mobile Work.xlsx: CSE_Mobile Work 시트
            "CSE 05 - location standBy callAvailable",
            // APP 의 Mobile Work 는 문서에 없어 CSE 와 같게 받는다
            "APP 05 - location standBy callAvailable");

    // 지금 문서와 다른 곳
    private static final List<String> KNOWN_DIFFERENCES = List.of(
            // Escalation 시트는 장비 입력(9단계)부터 적혀 있어 앞 단계를 생략한 것인지 확인이 필요하다
            "C11 travel: 문서 OFF, 화면 ON",
            // CSE Installation, CDV/Uplift 는 신규노티에서도 노티 번호를 입력한다 (2026-12-31 요청)
            "C02 notiNewNo: 문서 OFF, 화면 ON",
            "C10 notiNewNo: 문서 OFF, 화면 ON",
            // APP Sales Support 는 본문(번호 입력)과 메모("CSE 와 동일" = 목록)가 달라 확인이 필요하다
            "A05 notiList: 문서 OFF, 화면 ON",
            // 통화연결은 Service 가 아니면 APP 도 받는다 (문서에는 CSE 만 있다)
            "APP 02 callAvailable: 문서 OFF, 화면 ON",
            "APP 03 callAvailable: 문서 OFF, 화면 ON",
            "APP 04 callAvailable: 문서 OFF, 화면 ON",
            "APP 06 callAvailable: 문서 OFF, 화면 ON",
            "APP 07 callAvailable: 문서 OFF, 화면 ON");

    @Test
    void formItemsMatchRequirements() {
        List<String> differences = new ArrayList<>();
        for (String requirement : REQUIREMENTS) {
            List<String> values = List.of(requirement.split(" "));
            String team = values.get(0);
            String workType = values.get(1);
            String service = values.get(2);
            Set<String> required = new LinkedHashSet<>(values.subList(3, values.size()));
            Set<String> shown = shownItems(team, workType, service);

            String name = "-".equals(service) ? team + " " + workType : service;
            shown.stream().filter(v -> !required.contains(v)).forEach(v -> differences.add(name + " " + v + ": 문서 OFF, 화면 ON"));
            required.stream().filter(v -> !shown.contains(v)).forEach(v -> differences.add(name + " " + v + ": 문서 ON, 화면 OFF"));
        }

        assertThat(differences).containsExactlyInAnyOrderElementsOf(KNOWN_DIFFERENCES);
    }

    // 화면에서 보일 수 있는 항목. 조건은 my-schedule-form.jsp 의 ruleItems 와 같게 유지한다
    private Set<String> shownItems(String team, String workType, String service) {
        Set<String> items = new LinkedHashSet<>();
        if (WorkType.MOBILE_WORK.getCode().equals(workType)) items.add("location");
        if ("CSE".equals(team) || !WorkType.SERVICE.getCode().equals(workType)) items.add("callAvailable");
        if ("CSE".equals(team) || WorkType.MOBILE_WORK.getCode().equals(workType)) items.add("standBy");
        if (!WorkType.SERVICE.getCode().equals(workType)) return items;

        ScheduleFormOption option = ScheduleType.formRules(team).get(service);
        assertThat(option).as(service).isNotNull();
        if ("CSE".equals(team) && option.isTravel()) items.add("travel");
        if (option.getContractRule() != null) items.add("equip");
        if (option.getContractRule() == ScheduleType.ContractRule.SUPPORT) items.add("applicationType");
        if (option.isDummy()) items.add("dummy");
        if (option.isCsSales()) items.add("csSales");
        if (option.getMail() != null) items.add("mail");
        if (option.isNoti()) items.add("noti");
        if (option.isNotiReq()) items.add("notiReq");
        if (option.isNotiList()) items.add("notiList");
        if (option.isNotiNewNo()) items.add("notiNewNo");
        if (option.isNotiUnknown()) items.add("notiUnknown");
        if (option.isNotiTitle() || option.isEscalation()) items.add("notiTitle");
        if (option.isEscalation()) items.add("monitorHidden");
        if (option.isNotiBl()) items.add("notiBl");
        if (option.isUiNumber()) items.add("uiNumber");
        if (option.isProjectNo()) items.add("projectNo");
        if (option.isCustomer()) items.add("customer");
        return items;
    }
}
