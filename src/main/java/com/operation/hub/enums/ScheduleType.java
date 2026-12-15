package com.operation.hub.enums;

import java.util.Arrays;

import com.operation.hub.interfaces.ValidCodeEnum;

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

    // Service 코드가 그 팀이 고를 수 있는 서비스인지: CSE 는 CseService, APP 는 AppService, 그 밖의 팀은 둘 중 하나
    public static boolean isServiceOf(String team, String code) {
        if (code == null) return false;

        boolean cse = Arrays.stream(CseService.values()).anyMatch(v -> v.code.equals(code));
        boolean app = Arrays.stream(AppService.values()).anyMatch(v -> v.code.equals(code));
        if ("CSE".equals(team)) return cse;
        if ("APP".equals(team)) return app;
        return cse || app;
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

    // CSE 서비스
    @Getter
    public enum CseService {
        REPAIR("C01", "Repair", NotiType.MS, NotiCode.RESR),
        INSTALLATION("C02", "Installation", NotiType.MI, NotiCode.SINT),
        UI("C03", "UI", NotiType.MU, null),
        PM("C04", "PM", NotiType.MM, null),
        QM("C05", "QM", NotiType.MT, NotiCode.MPED),
        VIP_VISIT("C06", "VIP Visit", NotiType.MT, NotiCode.PAVI),
        SALES_SUPPORT("C07", "Sales Support", NotiType.MT, NotiCode.SLSU),
        STANDBY_724("C08", "724 Standby", NotiType.MT, NotiCode.MENT),
        RELOCATION("C09", "Relocation", NotiType.MI, null),
        CDV_UPLIFT("C10", "CDV/Uplift",  NotiType.MI, NotiCode.SINT),
        ESCALATION("C11", "Escalation",  NotiType.MS, NotiCode.RESR);

        private final String code;
        private final String name;
        private final NotiType notiType;
        private final NotiCode notiCode;

        CseService(String code, String name, NotiType notiType, NotiCode notiCode) {
            this.code = code;
            this.name = name;
            this.notiType = notiType;
            this.notiCode = notiCode;
        }
    }

    // APP 서비스
    @Getter
    public enum AppService {
        SUPPORT("A01", "Support", NotiType.MA, null),
        TRAINING("A02", "Training", NotiType.MA, null),
        RM("A03", "RM", NotiType.MA, null),
        INITIAL_TRAINING("A04", "Initial Training", NotiType.MI, NotiCode.IHOT),
        SALES_SUPPORT("A05", "Sales Support", NotiType.MT, NotiCode.SLSU),
        UI("A05", "UI", NotiType.MU, null),
        ESCALATION("A06", "Escalation", NotiType.MS, NotiCode.RESR),
        CDV_UPLIFT("A07", "CDV/Uplift", NotiType.MI, NotiCode.IHOT);

        private final String code;
        private final String name;
        private final NotiType notiType;
        private final NotiCode notiCode;

        AppService(String code, String name, NotiType notiType, NotiCode notiCode) {
            this.code = code;
            this.name = name;
            this.notiType = notiType;
            this.notiCode = notiCode;
        }
    }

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
