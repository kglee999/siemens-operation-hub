package com.operation.hub.enums;

import com.operation.hub.interfaces.ValidCodeEnum;
import lombok.Getter;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HrType {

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

    // TEAM (op_siemens_team.team)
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

    // REGION (MAIN) : hr_data.region, dispatch*.region
    @Getter
    public enum REGION implements ValidCodeEnum {
        SG("SG"),
        RE("RE"),
        RW("RW");

        private final String code;

        REGION(String code) {
            this.code = code;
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

    // SUB REGION : hr_data.sub_region, dispatch*.sub_region (소속 REGION 포함)
    @Getter
    public enum SUB_REGION implements ValidCodeEnum {
        DAEGU("대구", REGION.RE, false),
        BUSAN("부산", REGION.RE, false);   // MR 도 대구 / 부산 각각 따로 설정 ('대구/부산' 통합 SUB REGION 은 제거됨)

        private final String code;
        private final REGION region;
        private final boolean cseOnly;

        SUB_REGION(String code, REGION region, boolean cseOnly) {
            this.code = code;
            this.region = region;
            this.cseOnly = cseOnly;
        }

        // 텍스트 -> SUB_REGION (없으면 null)
        public static SUB_REGION of(String code) {
            if (!StringUtils.hasText(code)) return null;

            for (SUB_REGION v : values()) {
                if (v.code.equals(code.trim())) return v;
            }
            return null;
        }

        // 소속 REGION 의 SUB REGION 목록 (cseOnly 포함 여부 선택)
        public static List<SUB_REGION> list(REGION region, boolean includeCseOnly) {
            List<SUB_REGION> list = new ArrayList<>();

            for (SUB_REGION v : values()) {
                if (v.region != region) continue;
                if (v.cseOnly && !includeCseOnly) continue;
                list.add(v);
            }
            return list;
        }

        // HR 등록용 SUB REGION 목록 (cseOnly 제외)
        public static List<SUB_REGION> hrList() {
            List<SUB_REGION> list = new ArrayList<>();

            for (SUB_REGION v : values()) {
                if (!v.cseOnly) list.add(v);
            }
            return list;
        }
    }

    // MODALITY : hr_data.main_modality / sub_modality, dispatch*.main_modality
    // MAIN : CSE(ATAX, CT, MR, MI) / APP(ATAX, CT, MR, MI, D&A), SUB : CSE(ATAX, CT, MR, MI)
    @Getter
    public enum MODALITY implements ValidCodeEnum {
        ATAX("ATAX", new TEAM[]{TEAM.CSE, TEAM.APP}, new TEAM[]{TEAM.CSE}),
        CT("CT", new TEAM[]{TEAM.CSE, TEAM.APP}, new TEAM[]{TEAM.CSE}),
        MR("MR", new TEAM[]{TEAM.CSE, TEAM.APP}, new TEAM[]{TEAM.CSE}),
        MI("MI", new TEAM[]{TEAM.CSE, TEAM.APP}, new TEAM[]{TEAM.CSE}),
        DA("D&A", new TEAM[]{TEAM.APP}, new TEAM[]{});

        private final String code;
        private final TEAM[] mainTeams;
        private final TEAM[] subTeams;

        MODALITY(String code, TEAM[] mainTeams, TEAM[] subTeams) {
            this.code = code;
            this.mainTeams = mainTeams;
            this.subTeams = subTeams;
        }

        // 텍스트 -> MODALITY (없으면 null)
        public static MODALITY of(String code) {
            if (!StringUtils.hasText(code)) return null;

            for (MODALITY v : values()) {
                if (v.code.equalsIgnoreCase(code.trim())) return v;
            }
            return null;
        }

        public boolean isMain(TEAM team) {
            return Arrays.asList(mainTeams).contains(team);
        }

        public boolean isSub(TEAM team) {
            return Arrays.asList(subTeams).contains(team);
        }

        // 화면 필터링용 (공백 구분 TEAM 코드)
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

        // 팀별 MAIN MODALITY 목록
        public static List<MODALITY> mainList(TEAM team) {
            List<MODALITY> list = new ArrayList<>();

            for (MODALITY v : values()) {
                if (v.isMain(team)) list.add(v);
            }
            return list;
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
