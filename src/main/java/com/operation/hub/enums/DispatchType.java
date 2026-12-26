package com.operation.hub.enums;

import lombok.Getter;
import org.springframework.util.StringUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DispatchType {

    // 공통코드 DISPATCH_TYPE
    @Getter
    public enum TYPE {
        ROTATION("ROT", "Rotation"),
        RESPONSIBLE("RSP", "Responsible CSE"),
        CSE("CSE", "1st CSE");

        private final String code;
        private final String name;

        TYPE(String code, String name) {
            this.code = code;
            this.name = name;
        }

        // 저장된 코드 -> DISPATCH_TYPE (앞뒤 공백 제거 후 비교, 없으면 null)
        public static TYPE of(String code) {
            if (!StringUtils.hasText(code)) return null;

            for (TYPE v : values()) {
                if (v.code.equals(code.trim())) return v;
            }
            return null;
        }

        // code -> name (선언 순서 유지)
        public static List<String> getList() {
            List<String> list = new ArrayList<>();

            for (TYPE v : values()) {
                list.add(v.getName());
            }
            return list;
        }

        public static Map<String, String> getMap() {
            Map<String, String> map = new HashMap<>();

            for (TYPE d : TYPE.values()) {
                map.put(d.getName(), d.getCode());
            }
            return map;
        }
    }

    // Dispatch History 결과 - 일반(CSE)용 (op_siemens_dispatch_history.dispatch)
    @Getter
    public enum RESULT {
        DONE("완료"),
        IMPOSSIBLE("불가");

        private final String name;

        RESULT(String name) {
            this.name = name;
        }

        public static boolean isValid(String name) {
            if(!StringUtils.hasText(name)) return false;

            for(RESULT d : RESULT.values()) {
                if(d.getName().equals(name.trim())) return true;
            }
            return false;
        }
    }

    // Dispatch History 결과 - 관리자(Manager)용 (op_siemens_dispatch_history.dispatch)
    @Getter
    public enum MANAGER_RESULT {
        ESCALATION_DONE("Escalation 완료"),
        ESCALATION_IMPOSSIBLE("Escalation 불가");   // Remark 입력 가능

        private final String name;

        MANAGER_RESULT(String name) {
            this.name = name;
        }

        public static boolean isValid(String name) {
            if(!StringUtils.hasText(name)) return false;

            for(MANAGER_RESULT d : MANAGER_RESULT.values()) {
                if(d.getName().equals(name.trim())) return true;
            }
            return false;
        }
    }

    // Dispatch History 불가사유 (op_siemens_dispatch_history.reason) - 724 CSE Dispatch / Dispatch History 화면 드롭다운 공통 (표시 순서)
    @Getter
    public enum REASON {
        OTHER_SERVICE("다른서비스"),
        LEAVE("Leave"),
        TRAINING("Training"),
        NO_ANSWER("통화불가"),               // Retry Dispatch 대상
        WORK_HOUR_OVER("근무시간 40시간 초과"),
        EXTRA_HOUR_OVER("연장근무시간 11시간 초과"),
        ETC("기타");

        String name;

        REASON(String name) {
            this.name = name;
        }

        public static boolean isValid(String name) {
            if(!StringUtils.hasText(name)) return false;

            for(REASON d : REASON.values()) {
                if(d.getName().equals(name.trim())) return true;
            }
            return false;
        }
    }
}
