package com.operation.hub.enums;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.util.StringUtils;

import com.operation.hub.interfaces.ValidCodeEnum;
import com.operation.hub.config.xss.XssEscaper;

import lombok.Getter;

/**
 * 사용자 관리에서 고르는 값 (공통 코드 테이블에 없는 것). CS Webtool 의 OperationType 에 선언된 enum 과 같은 값 / 같은 구조다.
 * Company / Role / Access Level 은 공통 코드(siemens_code) COMPANY / ROLE / AUTH 를 쓴다.
 * 저장하는 값은 각 enum 의 code 다. 입력 값이 enum 에 있는 값인지는 HrData 의 @ValidEnum 이 확인하고, of(값) 은 그 값을 enum 으로 바꾼다 (없는 값이면 null).
 */
public final class HrType {

    private HrType() {
    }

    // 공통 코드 COMPANY
    @Getter
    public enum COMPANY {
        SIEMENS("S"),
        PARTNER("P");

        private final String code;

        COMPANY(String code) {
            this.code = code;
        }
    }

    // 공통코드 ROLE
    @Getter
    public enum ROLE {
        STAFF("S"),
        MANAGER("M");

        private final String code;

        ROLE(String code) {
            this.code = code;
        }
    }

    // 공통코드 AUTH
    @Getter
    public enum AUTH {
        BASIC("BAS"),
        ADVANCED("ADV"),
        ADMIN("ADM");

        private final String code;

        AUTH(String code) {
            this.code = code;
        }
    }


    // TEAM : hr_data.team
    @Getter
    public enum TEAM implements ValidCodeEnum {
        CSE("CSE"),
        APP("APP"),
        RSC("RSC"),
        CCC("CCC"),
        OTHERS("Others");

        private final String code;

        TEAM(String code) {
            this.code = code;
        }

        // 텍스트 -> TEAM (없으면 null)
        public static TEAM of(String code) {
            if (!StringUtils.hasText(code)) return null;

            for (TEAM v : values()) {
                if (v.code.equals(code.trim())) return v;
            }
            return null;
        }
    }

    // REGION (MAIN) : hr_data.region
    @Getter
    public enum REGION implements ValidCodeEnum {
        SG("SG"),
        RE("RE"),
        RW("RW");

        private final String code;

        REGION(String code) {
            this.code = code;
        }

        // REGION 코드 목록 (선언 순서: SG, RE, RW). 724 CSE List 그리드의 Region 선택 값
        public static List<String> codeList() {
            return Arrays.stream(values()).map(REGION::getCode).toList();
        }

        // 텍스트 -> REGION (없으면 null)
        public static REGION of(String code) {
            if (!StringUtils.hasText(code)) return null;

            for (REGION v : values()) {
                if (v.code.equalsIgnoreCase(code.trim())) return v;
            }
            return null;
        }
    }

    // SUB REGION : hr_data.sub_region (소속 REGION 포함). 지금은 RE 에만 있다
    @Getter
    public enum SUB_REGION implements ValidCodeEnum {
        DAEGU("대구", REGION.RE),
        BUSAN("부산", REGION.RE);

        private final String code;
        private final REGION region;

        SUB_REGION(String code, REGION region) {
            this.code = code;
            this.region = region;
        }

        // 텍스트 -> SUB_REGION (없으면 null)
        public static SUB_REGION of(String code) {
            if (!StringUtils.hasText(code)) return null;

            for (SUB_REGION v : values()) {
                if (v.code.equals(code.trim())) return v;
            }
            return null;
        }

        // 소속 REGION 의 SUB REGION 목록
        public static List<SUB_REGION> list(REGION region) {
            List<SUB_REGION> list = new ArrayList<>();

            for (SUB_REGION v : values()) {
                if (v.region == region) list.add(v);
            }
            return list;
        }

        // REGION 코드마다 고를 수 있는 SUB REGION 코드 (REGION 순서, 없으면 빈 목록). 724 CSE List 그리드의 Sub Region 선택 값
        public static Map<String, List<String>> codeMap() {
            Map<String, List<String>> map = new LinkedHashMap<>();

            for (REGION region : REGION.values()) {
                map.put(region.getCode(), list(region).stream().map(SUB_REGION::getCode).toList());
            }
            return map;
        }
    }

    // MODALITY : hr_data.main_modality / sub_modality
    // MAIN : CSE(ATAX, CT, MR, MI) / APP(ATAX, CT, MR, MI, D&A), SUB : CSE(ATAX, CT, MR, MI)
    @Getter
    public enum MODALITY implements ValidCodeEnum {
        ATAX("ATAX", new TEAM[]{TEAM.CSE, TEAM.APP}, new TEAM[]{TEAM.CSE}),
        CT("CT", new TEAM[]{TEAM.CSE, TEAM.APP}, new TEAM[]{TEAM.CSE}),
        MR("MR", new TEAM[]{TEAM.CSE, TEAM.APP}, new TEAM[]{TEAM.CSE}),
        MI("MI", new TEAM[]{TEAM.CSE, TEAM.APP}, new TEAM[]{TEAM.CSE}),
        DA("D&A", new TEAM[]{TEAM.APP}, new TEAM[]{});

        private final String code;
        // MAIN / SUB MODALITY 로 고를 수 있는 TEAM
        private final TEAM[] mainTeams;
        private final TEAM[] subTeams;

        MODALITY(String code, TEAM[] mainTeams, TEAM[] subTeams) {
            this.code = code;
            this.mainTeams = mainTeams;
            this.subTeams = subTeams;
        }

        // 텍스트 -> MODALITY (없으면 null). 입력 값은 XSS 필터를 거쳐 D&amp;A 로 들어오므로 되돌려서 비교한다
        public static MODALITY of(String code) {
            if (!StringUtils.hasText(code)) return null;

            String value = XssEscaper.unescape(code.trim());
            for (MODALITY v : values()) {
                if (v.code.equalsIgnoreCase(value)) return v;
            }
            return null;
        }

        public boolean isMain(TEAM team) {
            return Arrays.asList(mainTeams).contains(team);
        }

        public boolean isSub(TEAM team) {
            return Arrays.asList(subTeams).contains(team);
        }

        // 화면 필터링용 (공백 구분 TEAM 코드, option 의 data-team 값)
        public String getMainTeamCodes() {
            return teamCodes(mainTeams);
        }

        public String getSubTeamCodes() {
            return teamCodes(subTeams);
        }

        private static String teamCodes(TEAM[] teams) {
            StringBuilder sb = new StringBuilder();

            for (TEAM t : teams) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(t.getCode());
            }
            return sb.toString();
        }

        // 그 TEAM 이 MAIN 으로 쓰는 MODALITY 코드 목록 (CSE: ATAX, CT, MR, MI). 724 CSE List 그리드의 Main Modality 선택 값
        public static List<String> mainCodeList(TEAM team) {
            return Arrays.stream(values()).filter(v -> v.isMain(team)).map(MODALITY::getCode).toList();
        }

        // 어느 팀이든 MAIN 으로 사용하는 MODALITY 목록
        public static List<MODALITY> mainList() {
            List<MODALITY> list = new ArrayList<>();

            for (MODALITY v : values()) {
                if (v.mainTeams.length > 0) list.add(v);
            }
            return list;
        }

        // 어느 팀이든 SUB 로 사용하는 MODALITY 목록
        public static List<MODALITY> subList() {
            List<MODALITY> list = new ArrayList<>();

            for (MODALITY v : values()) {
                if (v.subTeams.length > 0) list.add(v);
            }
            return list;
        }
    }
}
