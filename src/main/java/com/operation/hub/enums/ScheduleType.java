package com.operation.hub.enums;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.operation.hub.enums.HrType.TEAM;
import com.operation.hub.interfaces.ValidCodeEnum;
import com.operation.hub.interfaces.ValidIntCodeEnum;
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

        // 코드 -> WorkType (없으면 null)
        public static WorkType of(String code) {
            return Arrays.stream(values()).filter(v -> v.code.equals(code)).findFirst().orElse(null);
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

    // 기간 구분 (siemens_schedule.date_type)
    @Getter
    public enum DateType implements ValidIntCodeEnum {
        ONE_DAY(0, "One Day"),
        LONG_TERM(1, "Long-term");

        private final int code;
        private final String name;

        DateType(int code, String name) {
            this.code = code;
            this.name = name;
        }
    }

    // Standby 여부 (siemens_schedule.stand_by)
    @Getter
    public enum StandBy implements ValidIntCodeEnum {
        NONE(0, "미선택"),
        STANDBY(1, "Standby"),
        NON_STANDBY(2, "Non-Standby");

        private final int code;
        private final String name;

        StandBy(int code, String name) {
            this.code = code;
            this.name = name;
        }
    }

    // 통화연결 (siemens_schedule.call_available)
    @Getter
    public enum CallAvailable implements ValidIntCodeEnum {
        NONE(0, "미선택"),
        AVAILABLE(1, "가능"),
        UNAVAILABLE(2, "불가");

        private final int code;
        private final String name;

        CallAvailable(int code, String name) {
            this.code = code;
            this.name = name;
        }
    }

    // CS Sales 승인 (siemens_schedule.cs_sales_approval_yn)
    @Getter
    public enum SalesApproval implements ValidIntCodeEnum {
        NONE(0, "미선택"),
        APPROVED(1, "승인"),
        NOT_APPROVED(2, "미승인");

        private final int code;
        private final String name;

        SalesApproval(int code, String name) {
            this.code = code;
            this.name = name;
        }
    }

    // 승인 메일 전달 여부 (siemens_schedule.email_sent_yn)
    @Getter
    public enum EmailSent implements ValidIntCodeEnum {
        NOT_SENT(0, "미발송"),
        SENT(1, "발송");

        private final int code;
        private final String name;

        EmailSent(int code, String name) {
            this.code = code;
            this.name = name;
        }
    }

    // 상태 (siemens_schedule.status)
    @Getter
    public enum Status implements ValidIntCodeEnum {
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
    public enum NotiRelease implements ValidIntCodeEnum {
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
    public enum NotiCheckType implements ValidIntCodeEnum {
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

    // 등록 화면의 기준 팀: CSE / RSC 는 CSE, APP 는 APP. 그 밖의 팀(CCC, Others, 팀 없음)은 스케쥴을 등록하지 않으므로 null.
    // 저장하는 team 값은 바꾸지 않는다
    public static TEAM formTeam(String team) {
        TEAM myTeam = TEAM.of(team);
        if (myTeam == TEAM.CSE || myTeam == TEAM.RSC) return TEAM.CSE;
        if (myTeam == TEAM.APP) return TEAM.APP;
        return null;
    }

    // 팀이 고를 수 있는 Service: CSE / RSC 는 CseService, APP 는 AppService, 그 밖의 팀은 없음
    public static List<ServiceItem> serviceList(String team) {
        TEAM formTeam = formTeam(team);
        if (formTeam == TEAM.CSE) return List.of(CseService.values());
        if (formTeam == TEAM.APP) return List.of(AppService.values());
        return List.of();
    }

    // Service 코드가 그 팀이 고를 수 있는 서비스인지
    public static boolean isServiceOf(String team, String code) {
        return code != null && serviceList(team).stream().anyMatch(v -> v.getCode().equals(code));
    }

    // 그 팀이 고를 수 있는 서비스 중 코드가 같은 것 (없으면 null)
    public static ServiceItem findService(String team, String code) {
        return serviceList(team).stream().filter(v -> v.getCode().equals(code)).findFirst().orElse(null);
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
    // 그 Service 가 받는 항목만 화면 순서대로 적는다 (항목의 뜻은 ScheduleFormOption)
    @Getter
    public enum CseService implements ServiceItem {
        REPAIR("C01", "Repair", NotiType.MS, NotiCode.RESR,
                ScheduleFormOption.builder()
                        .travel(true)
                        .contractRule(ContractRule.SERVICE).csSales(true)
                        .noti(true).notiReq(true).notiList(true).notiTitle(true)
                        .build()),
        INSTALLATION("C02", "Installation", NotiType.MI, NotiCode.SINT,
                ScheduleFormOption.builder()
                        .travel(true)
                        .contractRule(ContractRule.INSTALL).dummy(true)
                        .noti(true).notiReq(true).notiList(true).notiNewNo(true)
                        .projectNo(true)
                        .build()),
        UI("C03", "UI", NotiType.MU, null,
                ScheduleFormOption.builder()
                        .travel(true)
                        .contractRule(ContractRule.ANY).csSales(true)
                        .noti(true).notiReq(true).notiUnknown(true)
                        .uiNumber(true).notiPrefix("9")
                        .build()),
        PM("C04", "PM", NotiType.MM, null,
                ScheduleFormOption.builder()
                        .travel(true)
                        .contractRule(ContractRule.SERVICE).csSales(true)
                        .noti(true).notiReq(true).notiList(true)
                        .build()),
        QM("C05", "QM", NotiType.MT, NotiCode.MPED,
                ScheduleFormOption.builder()
                        .travel(true)
                        .contractRule(ContractRule.SERVICE).csSales(true)
                        .noti(true).notiReq(true).notiList(true)
                        .build()),
        VIP_VISIT("C06", "VIP Visit", NotiType.MT, NotiCode.PAVI,
                ScheduleFormOption.builder()
                        .travel(true)
                        .contractRule(ContractRule.VIP)
                        .noti(true).notiReq(true).notiList(true)
                        .build()),
        SALES_SUPPORT("C07", "Sales Support", NotiType.MT, NotiCode.SLSU,
                ScheduleFormOption.builder()
                        .travel(true)
                        .mail("BLM")
                        .noti(true).notiReq(true).notiList(true).notiBl(true)
                        .build()),
        STANDBY_724("C08", "724 Standby", NotiType.MT, NotiCode.MENT,
                ScheduleFormOption.builder()
                        .noti(true).notiList(true)
                        .build()),
        RELOCATION("C09", "Relocation", NotiType.MI, null,
                ScheduleFormOption.builder()
                        .travel(true)
                        .contractRule(ContractRule.ANY).dummy(true).csSales(true)
                        .noti(true).notiReq(true).notiList(true)
                        .projectNo(true)
                        .build()),
        CDV_UPLIFT("C10", "CDV/Uplift", NotiType.MI, NotiCode.SINT,
                ScheduleFormOption.builder()
                        .travel(true)
                        .contractRule(ContractRule.ANY).dummy(true).csSales(true)
                        .noti(true).notiReq(true).notiList(true).notiNewNo(true)
                        .projectNo(true)
                        .build()),
        ESCALATION("C11", "Escalation", NotiType.MS, NotiCode.RESR,
                ScheduleFormOption.builder()
                        .travel(true)
                        .contractRule(ContractRule.ANY)
                        .escalation(true)
                        .build());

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
    // 그 Service 가 받는 항목만 화면 순서대로 적는다 (항목의 뜻은 ScheduleFormOption)
    @Getter
    public enum AppService implements ServiceItem {
        SUPPORT("A01", "Support", NotiType.MA, null,
                ScheduleFormOption.builder()
                        .travel(true)
                        .contractRule(ContractRule.SUPPORT).csSales(true)
                        .customer(true)
                        .build()),
        TRAINING("A02", "Training", NotiType.MA, null,
                ScheduleFormOption.builder()
                        .travel(true)
                        .contractRule(ContractRule.SUPPORT).csSales(true)
                        .customer(true)
                        .build()),
        RM("A03", "RM", NotiType.MA, null,
                ScheduleFormOption.builder()
                        .travel(true)
                        .contractRule(ContractRule.SUPPORT).csSales(true)
                        .customer(true)
                        .build()),
        INITIAL_TRAINING("A04", "Initial Training", NotiType.MI, NotiCode.IHOT,
                ScheduleFormOption.builder()
                        .travel(true)
                        .contractRule(ContractRule.INSTALL_WARN).dummy(true).csSales(true)
                        .noti(true).notiReq(true).notiUnknown(true)
                        .projectNo(true)
                        .build()),
        SALES_SUPPORT("A05", "Sales Support", NotiType.MT, NotiCode.SLSU,
                ScheduleFormOption.builder()
                        .travel(true)
                        .mail("Sales Support")
                        .noti(true).notiReq(true).notiList(true).notiUnknown(true).notiBl(true)
                        .build()),
        UI("A06", "UI", NotiType.MU, null,
                ScheduleFormOption.builder()
                        .travel(true)
                        .contractRule(ContractRule.ANY).csSales(true)
                        .noti(true).notiReq(true).notiUnknown(true)
                        .uiNumber(true).notiPrefix("9")
                        .build()),
        ESCALATION("A07", "Escalation", NotiType.MS, NotiCode.RESR,
                ScheduleFormOption.builder()
                        .travel(true)
                        .contractRule(ContractRule.ANY)
                        .escalation(true)
                        .build()),
        CDV_UPLIFT("A08", "CDV/Uplift", NotiType.MI, NotiCode.IHOT,
                ScheduleFormOption.builder()
                        .travel(true)
                        .contractRule(ContractRule.INSTALL_WARN).dummy(true).csSales(true)
                        .noti(true).notiReq(true).notiUnknown(true)
                        .projectNo(true)
                        .build());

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

    // 고른 장비의 계약 상태(Contract Status) 규칙의 이름. 막는 상태와 안내 문구는 my-schedule-form.jsp 의 contractRules 에 있다
    public enum ContractRule { SERVICE, INSTALL, INSTALL_WARN, VIP, SUPPORT, ANY }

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
