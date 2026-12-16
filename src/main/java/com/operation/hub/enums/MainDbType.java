package com.operation.hub.enums;

import lombok.Getter;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;

public class MainDbType {

    // 장비 BL -> MAIN MODALITY 변환 (724 CSE Dispatch 엔지니어 검색용)
    //  exact : BL 이 (공백 제거, 대소문자 무시) 정확히 일치하는 값 / contains : BL 에 포함되어 있으면 일치하는 값
    //  AT AX, XP -> ATAX / CT, VAR, CTH -> CT / MR -> MR / MI 가 포함된 값, RO -> MI
    public enum BL_MODALITY_MAP {
        ATAX(HrType.MODALITY.ATAX, new String[]{"ATAX", "XP"}, new String[]{}),

        // VARCTH : "VAR CTH" 가 한 값으로 들어오는 경우 (공백 제거 후 비교)
        CT(HrType.MODALITY.CT, new String[]{"CT", "VAR", "CTH", "VARCTH"}, new String[]{}),
        MR(HrType.MODALITY.MR, new String[]{"MR"}, new String[]{}),
        MI(HrType.MODALITY.MI, new String[]{"RO"}, new String[]{"MI"});

        private final HrType.MODALITY modality;
        private final String[] exact;
        private final String[] contains;

        BL_MODALITY_MAP(HrType.MODALITY modality, String[] exact, String[] contains) {
            this.modality = modality;
            this.exact = exact;
            this.contains = contains;
        }

        public HrType.MODALITY getModality() {
            return modality;
        }

        // BL -> MAIN MODALITY (공백 제거 / 대소문자 무시, 변환 대상이 아니면 null)
        public static HrType.MODALITY toMain(String bl) {
            if (!StringUtils.hasText(bl)) return null;

            String v = bl.replaceAll("\\s+", "").toUpperCase();

            for (BL_MODALITY_MAP b : values()) {
                if (Arrays.asList(b.exact).contains(v)) return b.modality;

                for (String c : b.contains) {
                    if (v.contains(c)) return b.modality;
                }
            }
            return null;
        }
    }

    // Dispatch History 검색 BL (이력의 BL 원문 -> 검색 BL)
    //  exact : BL 이 (공백 제거, 대소문자 무시) 정확히 일치하는 값 / prefix : BL 이 이 값으로 시작하면 일치
    //  AT AX -> ATAX / CT, VAR CTH -> CT / MI, MI Cycl, MI PET, MI SPECT -> MI / MR / RO / XP  (D&A, US 는 검색 대상 아님)
    public enum BL {
        ATAX(new String[]{"ATAX"}, new String[]{}),
        CT(new String[]{"CT", "VARCTH"}, new String[]{}),
        MI(new String[]{}, new String[]{"MI"}),
        MR(new String[]{"MR"}, new String[]{}),
        RO(new String[]{"RO"}, new String[]{}),
        XP(new String[]{"XP"}, new String[]{});

        private final String[] exact;
        private final String[] prefix;

        BL(String[] exact, String[] prefix) {
            this.exact = exact;
            this.prefix = prefix;
        }

        // 정확히 일치하는 BL 목록 (공백 제거 / 대문자 기준, 매퍼 검색 조건에서 사용)
        public List<String> getExactList() {
            return Arrays.asList(exact);
        }

        // 시작 값이 일치하는 BL 목록 (공백 제거 / 대문자 기준, 매퍼 검색 조건에서 사용)
        public List<String> getPrefixList() {
            return Arrays.asList(prefix);
        }

        // 이름 -> BL (없으면 null)
        public static BL of(String name) {
            if (!StringUtils.hasText(name)) return null;

            for (BL b : values()) {
                if (b.name().equalsIgnoreCase(name.trim())) return b;
            }
            return null;
        }
    }

    // Main DB 화면 검색 BL (장비의 BL 원문 -> 검색 BL). 묶는 방식은 Dispatch History 검색 BL(BL)과 같고 D&A 가 더 있다
    //  exact : BL 이 (공백 제거, 대소문자 무시) 정확히 일치하는 값 / prefix : BL 이 이 값으로 시작하면 일치
    //  AT AX -> AT AX / CT, VAR CTH -> CT / D&A / MI, MI Cycl, MI PET, MI SPECT -> MI / MR / RO / XP  (US 는 목록에서 빠진다)
    //  화면의 선택값은 이름(ATAX, DA ...)이고, 보이는 글자는 title
    @Getter
    public enum MAIN_DB_BL {
        ATAX("AT AX", new String[]{"ATAX"}, new String[]{}),
        CT("CT", new String[]{"CT", "VARCTH"}, new String[]{}),
        DA("D&A", new String[]{"D&A"}, new String[]{}),
        MI("MI", new String[]{}, new String[]{"MI"}),
        MR("MR", new String[]{"MR"}, new String[]{}),
        RO("RO", new String[]{"RO"}, new String[]{}),
        XP("XP", new String[]{"XP"}, new String[]{});

        private final String title;
        private final String[] exact;
        private final String[] prefix;

        MAIN_DB_BL(String title, String[] exact, String[] prefix) {
            this.title = title;
            this.exact = exact;
            this.prefix = prefix;
        }

        // 정확히 일치하는 BL 목록 (공백 제거 / 대문자 기준, 매퍼 검색 조건에서 사용)
        public List<String> getExactList() {
            return Arrays.asList(exact);
        }

        // 시작 값이 일치하는 BL 목록 (공백 제거 / 대문자 기준, 매퍼 검색 조건에서 사용)
        public List<String> getPrefixList() {
            return Arrays.asList(prefix);
        }

        // 이름 -> MAIN_DB_BL (없으면 null)
        public static MAIN_DB_BL of(String name) {
            if (!StringUtils.hasText(name)) return null;

            for (MAIN_DB_BL b : values()) {
                if (b.name().equalsIgnoreCase(name.trim())) return b;
            }
            return null;
        }
    }

    // 지역번호 (op_siemens_main_db_cfrm.area) : 지역번호, 지역명, 소속 region(SG / RE / RW), 소속 sub_region(없으면 "")
    @Getter
    public enum AREA {
        SEOUL("02", "서울", "SG", ""),
        GYEONGGI("031", "경기", "SG", ""),
        INCHEON("032", "인천", "SG", ""),
        GANGWON("033", "강원", "SG", ""),
        CHUNGNAM("041", "충남", "RW", ""),
        DAEJEON("042", "대전", "RW", ""),
        CHUNGBUK("043", "충북", "RW", ""),
        SEJONG("044", "세종", "RW", ""),
        BUSAN("051", "부산", "RE", "부산"),
        ULSAN("052", "울산", "RE", "부산"),
        DAEGU("053", "대구", "RE", "대구"),
        GYEONGBUK("054", "경북", "RE", "대구"),
        GYEONGNAM("055", "경남", "RE", "부산"),
        JEONNAM("061", "전남", "RW", ""),
        GWANGJU("062", "광주", "RW", ""),
        JEONBUK("063", "전북", "RW", ""),
        JEJU("064", "제주", "RW", "");

        private final String code;
        private final String name;
        private final String region;
        private final String sub_region;

        AREA(String code, String name, String region, String sub_region) {
            this.code = code;
            this.name = name;
            this.region = region;
            this.sub_region = sub_region;
        }

        // 지역번호 -> AREA (없으면 null)
        public static AREA of(String code) {
            for (AREA v : values()) {
                if (v.code.equals(code)) return v;
            }
            return null;
        }
    }

    // MAIN, SUB 타입 구분
    public enum TYPE {
        MAIN,
        SUB;
    }
}
