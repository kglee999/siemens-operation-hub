package com.operation.hub.enums;

import lombok.Getter;

public class ScheduleType {

    // 서비스 타입
    @Getter
    public enum WorkType {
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

    // CSE 서비스
    @Getter
    public enum CseService {
        REPAIR("C01", "Repair"),
        INSTALLATION("C02", "Installation"),
        UI("C03", "UI"),
        PM("C04", "PM"),
        QM("C05", "QM"),
        VIP_VISIT("C06", "VIP Visit"),
        SALES_SUPPORT("C07", "Sales Support"),
        STANDBY_724("C08", "724 Standby"),
        RELOCATION("C09", "Relocation"),
        CDV_UPLIFT("C10", "CDV/Uplift"),
        ESCALATION("C11", "Escalation");

        private final String code;
        private final String name;

        CseService(String code, String name) {
            this.code = code;
            this.name = name;
        }
    }

    // APP 서비스
    @Getter
    public enum AppService {
        SUPPORT("A01", "Support"),
        TRAINING("A02", "Training"),
        RM("A03", "RM"),
        INITIAL_TRAINING("A04", "Initial Training"),
        UI("A05", "UI"),
        ESCALATION("A06", "Escalation"),
        CDV_UPLIFT("A07", "CDV/Uplift");

        private final String code;
        private final String name;

        AppService(String code, String name) {
            this.code = code;
            this.name = name;
        }
    }
/*
    // Noti Type

    MS
            MI
    MU
            MM
    MT
            MT
    MT
            MT
    MI
            MI
    MS

            MA
    MA
            MA
    MI
            MT
    MU
            MS
    MI



    // Code

            RESR
    SINT


            MPED
    PAVI
            SLSU
    MENT

            SINT
    RESR

*/


}
