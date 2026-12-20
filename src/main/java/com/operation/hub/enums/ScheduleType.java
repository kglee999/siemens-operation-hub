package com.operation.hub.enums;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.operation.hub.interfaces.ValidCodeEnum;
import com.operation.hub.model.ScheduleFormOption;
import lombok.Getter;

public class ScheduleType {

    // 서비스 타입
    @Getter
    public enum WorkType implements ValidCodeEnum {
        SERVICE("01", "Service"),
        LEAVE("02", "Leave"),
        COMPEN("03", "Compen"),
        OFFICE("04", "Office"),
        MOBILE_WORK("05", "Mobile Work"),
        TRAINING("06", "Training"),
        OJT("07", "OJT");

        private final String code;
        private final String name;

        WorkType(String code, String name) {
            this.code = code;
            this.name = name;
        }
    }

    // Real-time 모니터링의 일정 종류 (CS Webtool SCHEDULE_TYPE 의 eventType). 화면이 이 이름으로 색을 정한다. title 은 일정 글자의 앞부분
    @Getter
    public enum EventType {
        WORKING("Service"),
        TRAV_TO("Service, Travel to"),
        OSR("Service, OSR"),
        OFFICE_STANDBY("Office(Standby)"),
        OFFICE_NOT_STANDBY("Office(Standby불가)"),
        COMPEN("Compen"),
        LEAVE("Training & Leave");

        private final String title;

        EventType(String title) {
            this.title = title;
        }

        // 스케쥴의 Work Type / 팀 / Standby 로 일정 종류를 정한다.
        // Service 는 CSE / RSC 팀이면 OSR 이고 그 밖은 Working (CS Webtool 과 같다), Office / Mobile Work 는 Non-Standby(2) 일 때만 Standby불가
        public static EventType of(String workType, String team, Integer standBy) {
            if (WorkType.SERVICE.getCode().equals(workType)) return "CSE".equals(team) || "RSC".equals(team) ? OSR : WORKING;
            if (WorkType.COMPEN.getCode().equals(workType)) return COMPEN;
            if (WorkType.OFFICE.getCode().equals(workType) || WorkType.MOBILE_WORK.getCode().equals(workType)) {
                return standBy != null && standBy == 2 ? OFFICE_NOT_STANDBY : OFFICE_STANDBY;
            }
            return LEAVE;
        }
    }

    // 등록 타입 (siemens_schedule.create_type): 어느 화면에서 등록했는지
    @Getter
    public enum CreateType {
        MY_SCHEDULE(1, "my schedule"),
        TEAM_SCHEDULE(2, "team schedule");

        private final int code;
        private final String name;

        CreateType(int code, String name) {
            this.code = code;
            this.name = name;
        }
    }

    // 상태 (siemens_schedule.status)
    @Getter
    public enum Status {
        REGISTERED(0, "등록"),
        HIDDEN(1, "숨김"),
        CANCELED(2, "취소");

        private final int code;
        private final String name;

        Status(int code, String name) {
            this.code = code;
            this.name = name;
        }
    }

    // 잠금 여부 (siemens_schedule.admin_check_yn)
    @Getter
    public enum AdminCheck {
        ACTIVE(0, "활성화"),
        LOCKED(1, "잠금처리");

        private final int code;
        private final String name;

        AdminCheck(int code, String name) {
            this.code = code;
            this.name = name;
        }
    }

    // 장비 검색 키 (siemens_schedule.search_type): 저장값은 이름(FUNC_LOC / SERIAL_NO / DUMMY), column 은 검색 컬럼
    @Getter
    public enum SearchType {
        FUNC_LOC("func_loc"),
        SERIAL_NO("serial_no"),
        DUMMY("dummy");

        private final String column;

        SearchType(String column) {
            this.column = column;
        }
    }

    // 노티 있음 여부 (siemens_schedule.noti_release)
    @Getter
    public enum NotiRelease {
        NONE(0, "미선택"),
        YES(1, "네 ( 노티있음 )"),
        NO(2, "아니오(노티요청)");

        private final int code;
        private final String name;

        NotiRelease(int code, String name) {
            this.code = code;
            this.name = name;
        }
    }

    // 노티 확인 구분 (siemens_schedule.noti_check_type)
    @Getter
    public enum NotiCheckType {
        NONE(0, "미선택"),
        NEW(1, "신규노티"),
        EXISTING(2, "기존노티"),
        UNKNOWN(3, "확인불가");

        private final int code;
        private final String name;

        NotiCheckType(int code, String name) {
            this.code = code;
            this.name = name;
        }
    }

    // 팀이 고를 수 있는 Service: CSE 는 CseService, APP 는 AppService, 그 밖의 팀은 둘 다
    public static List<ServiceItem> serviceList(String team) {
        List<ServiceItem> list = new ArrayList<>();
        if (!"APP".equals(team)) list.addAll(List.of(CseService.values()));
        if (!"CSE".equals(team)) list.addAll(List.of(AppService.values()));
        return list;
    }

    // Service 코드가 그 팀이 고를 수 있는 서비스인지
    public static boolean isServiceOf(String team, String code) {
        return code != null && serviceList(team).stream().anyMatch(v -> v.getCode().equals(code));
    }

    // 등록 화면 규칙: 그 팀의 Service 코드 → 규칙 (화면이 JSON 으로 받아 항목을 보이고 숨긴다)
    public static Map<String, ScheduleFormOption> formRules(String team) {
        Map<String, ScheduleFormOption> rules = new LinkedHashMap<>();
        serviceList(team).forEach(v -> rules.put(v.getCode(), v.getFormOption()));
        return rules;
    }

    // 코드 → 이름 (목록 화면 표시용, 없는 코드면 null)
    public static String workTypeName(String code) {
        return Arrays.stream(WorkType.values()).filter(v -> v.code.equals(code)).map(WorkType::getName).findFirst().orElse(null);
    }

    // Service 는 CSE(C01~) 에서 먼저 찾고 없으면 APP(A01~)
    public static String serviceName(String code) {
        return Arrays.stream(CseService.values()).filter(v -> v.code.equals(code)).map(CseService::getName).findFirst()
                .or(() -> Arrays.stream(AppService.values()).filter(v -> v.code.equals(code)).map(AppService::getName).findFirst())
                .orElse(null);
    }

    public static String statusName(Integer code) {
        return Arrays.stream(Status.values()).filter(v -> code != null && v.code == code).map(Status::getName).findFirst().orElse(null);
    }

    public static String notiReleaseName(Integer code) {
        return Arrays.stream(NotiRelease.values()).filter(v -> code != null && v.code == code).map(NotiRelease::getName).findFirst().orElse(null);
    }

    // CSE / APP 서비스가 같이 쓰는 값 (팀별 목록을 한 목록으로 다룰 때)
    public interface ServiceItem {
        String getCode();
        String getName();
        NotiType getNotiType();
        NotiCode getNotiCode();
        ScheduleFormOption getFormOption();
    }

    // CSE 서비스. formOption 은 등록 화면에서 받는 항목 (요구사항 "3. My Schedule.xlsx" 의 CSE_* 시트).
    // ScheduleFormOption 인자 순서: equip, dummy, noti, notiPrefix, newNoti, desc, mail, customer, travel
    @Getter
    public enum CseService implements ServiceItem {
        REPAIR("C01", "Repair", NotiType.MS, NotiCode.RESR,
                new ScheduleFormOption(ContractRule.SERVICE, false, NotiStep.FULL, "6", NewNoti.TITLE, null, null, false, true)),
        INSTALLATION("C02", "Installation", NotiType.MI, NotiCode.SINT,
                new ScheduleFormOption(ContractRule.INSTALL, true, NotiStep.FULL, "6", null, DescMode.PROJECT, null, false, true)),
        UI("C03", "UI", NotiType.MU, null,
                new ScheduleFormOption(ContractRule.ON_CALL, false, NotiStep.FULL, "9", null, DescMode.UI, null, false, true)),
        PM("C04", "PM", NotiType.MM, null,
                new ScheduleFormOption(ContractRule.SERVICE, false, NotiStep.FULL, "6", NewNoti.TITLE, null, null, false, true)),
        QM("C05", "QM", NotiType.MT, NotiCode.MPED,
                new ScheduleFormOption(ContractRule.SERVICE, false, NotiStep.FULL, "6", NewNoti.TITLE, null, null, false, true)),
        VIP_VISIT("C06", "VIP Visit", NotiType.MT, NotiCode.PAVI,
                new ScheduleFormOption(ContractRule.VIP, false, NotiStep.FULL, "6", null, null, null, false, true)),
        SALES_SUPPORT("C07", "Sales Support", NotiType.MT, NotiCode.SLSU,
                new ScheduleFormOption(null, false, NotiStep.FULL, "6", NewNoti.BL, null, "BLM", false, true)),
        STANDBY_724("C08", "724 Standby", NotiType.MT, NotiCode.MENT,
                new ScheduleFormOption(null, false, NotiStep.SIMPLE, "6", null, null, null, false, false)),
        RELOCATION("C09", "Relocation", NotiType.MI, null,
                new ScheduleFormOption(ContractRule.ON_CALL, true, NotiStep.FULL, "6", null, DescMode.PROJECT, null, false, true)),
        CDV_UPLIFT("C10", "CDV/Uplift", NotiType.MI, NotiCode.SINT,
                new ScheduleFormOption(ContractRule.ON_CALL, true, NotiStep.FULL, "6", null, DescMode.PROJECT, null, false, true)),
        ESCALATION("C11", "Escalation", NotiType.MS, NotiCode.RESR,
                new ScheduleFormOption(ContractRule.ANY, false, null, "6", null, DescMode.ESCALATION, null, false, true));

        private final String code;
        private final String name;
        private final NotiType notiType;
        private final NotiCode notiCode;
        private final ScheduleFormOption formOption;

        CseService(String code, String name, NotiType notiType, NotiCode notiCode, ScheduleFormOption formOption) {
            this.code = code;
            this.name = name;
            this.notiType = notiType;
            this.notiCode = notiCode;
            this.formOption = formOption;
        }
    }

    // APP 서비스. formOption 은 등록 화면에서 받는 항목 (요구사항 "3. My Schedule.xlsx" 의 APP_* 시트).
    // ScheduleFormOption 인자 순서: equip, dummy, noti, notiPrefix, newNoti, desc, mail, customer, travel
    @Getter
    public enum AppService implements ServiceItem {
        SUPPORT("A01", "Support", NotiType.MA, null,
                new ScheduleFormOption(ContractRule.SUPPORT, false, null, "6", null, null, null, true, true)),
        TRAINING("A02", "Training", NotiType.MA, null,
                new ScheduleFormOption(ContractRule.SUPPORT, false, null, "6", null, null, null, true, true)),
        RM("A03", "RM", NotiType.MA, null,
                new ScheduleFormOption(ContractRule.SUPPORT, false, null, "6", null, null, null, true, true)),
        INITIAL_TRAINING("A04", "Initial Training", NotiType.MI, NotiCode.IHOT,
                new ScheduleFormOption(ContractRule.INSTALL_WARN, true, NotiStep.FULL, "6", null, DescMode.PROJECT, null, false, true)),
        SALES_SUPPORT("A05", "Sales Support", NotiType.MT, NotiCode.SLSU,
                new ScheduleFormOption(null, false, NotiStep.FULL, "6", NewNoti.BL, null, "Sales Support", false, true)),
        UI("A06", "UI", NotiType.MU, null,
                new ScheduleFormOption(ContractRule.ON_CALL, false, NotiStep.FULL, "9", null, DescMode.UI, null, false, true)),
        ESCALATION("A07", "Escalation", NotiType.MS, NotiCode.RESR,
                new ScheduleFormOption(ContractRule.ANY, false, null, "6", null, DescMode.ESCALATION, null, false, true)),
        CDV_UPLIFT("A08", "CDV/Uplift", NotiType.MI, NotiCode.IHOT,
                new ScheduleFormOption(ContractRule.INSTALL_WARN, true, NotiStep.FULL, "6", null, DescMode.PROJECT, null, false, true));

        private final String code;
        private final String name;
        private final NotiType notiType;
        private final NotiCode notiCode;
        private final ScheduleFormOption formOption;

        AppService(String code, String name, NotiType notiType, NotiCode notiCode, ScheduleFormOption formOption) {
            this.code = code;
            this.name = name;
            this.notiType = notiType;
            this.notiCode = notiCode;
            this.formOption = formOption;
        }
    }

    // 고른 장비의 Contract Status 규칙 (등록 화면에는 객체로 나간다: { block, notInstall, notInstallText, sales })
    //   block: 진행할 수 없는 계약 상태 → 메시지, notInstall: 계약 상태가 Installation 이 아니면 BLOCK(진행 불가) / WARN(알리고 진행),
    //   sales: On Call 장비면 CS Sales 승인을 받는다
    @Getter
    @JsonFormat(shape = JsonFormat.Shape.OBJECT)
    public enum ContractRule {
        SERVICE(Map.of("Installation", "아직 설치 중인 장비입니다.\nInstallation 노티로 요청해 주세요."), null, true),
        INSTALL(Map.of(), NotInstall.BLOCK, false),
        INSTALL_WARN(Map.of(), NotInstall.WARN, true),
        ON_CALL(Map.of(), null, true),
        VIP(Map.of("Installation", VIP_BLOCK_TEXT, "On Call", VIP_BLOCK_TEXT), null, false),
        SUPPORT(Map.of("Installation", "해당 장비의 계약 상태는 \"Installation\" 이라 Support 노티를 요청할 수 없습니다."), null, true),
        ANY(Map.of(), null, false);

        private final Map<String, String> block;
        private final NotInstall notInstall;
        private final boolean sales;

        ContractRule(Map<String, String> block, NotInstall notInstall, boolean sales) {
            this.block = block;
            this.notInstall = notInstall;
            this.sales = sales;
        }

        // notInstall 일 때 보이는 메시지
        public String getNotInstallText() {
            return notInstall == null ? null : NOT_INSTALL_TEXT;
        }
    }

    private static final String VIP_BLOCK_TEXT = "Installation 또는 On Call 상태의 장비는 VIP Visit 노티를 발행할 수 없습니다.\n계약 상태 확인해 주세요.";
    private static final String NOT_INSTALL_TEXT = "해당 장비의 계약 상태는 \"Installation\" 이 아닙니다.";

    public enum NotInstall { BLOCK, WARN }

    // Notification Request 단계: FULL = 노티있음 / 노티요청 → 신규노티 / 기존노티, SIMPLE = 노티있음 / 노티요청만
    public enum NotiStep { FULL, SIMPLE }

    // 신규노티일 때 더 받는 값: TITLE = 노티 제목 + Priority, BL = BL
    public enum NewNoti { TITLE, BL }

    // Service 에 따라 더 받는 값: PROJECT = Project No, UI = UI Number, ESCALATION = 노티 제목(ESCA_) + Priority
    public enum DescMode { PROJECT, UI, ESCALATION }

    // NOTI TYPE
    @Getter
    public enum NotiType {
        MS,
        MI,
        MU,
        MM,
        MT,
        MA;
    }

    // NOTI CODE
    @Getter
    public enum NotiCode {
        RESR,
        SINT,
        MPED,
        PAVI,
        SLSU,
        MENT,
        IHOT;
    }
}
