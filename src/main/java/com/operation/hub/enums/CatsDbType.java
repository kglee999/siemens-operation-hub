package com.operation.hub.enums;

import java.math.BigDecimal;

// 52시간 근무시간에서 쓰는 enum 과 고정값 모음. CS Webtool 의 WorkingType 과 같은 이름과 값
public class CatsDbType {

    // 자정 (HHmm): 다음날로 이어지는 작업을 찾는 기준
    public static final String CHECK_TIME = "0000";

    // 작업자의 타입 (siemens_catsdb.awart): 코드, 구분, 근무시간에 넣는지.
    // 근무시간은 구분 단위로 더하므로(CatsDbStats.sumWorkHour) 같은 구분의 코드는 근무시간에 넣는지도 같아야 한다.
    // 구분별 합계는 CS Webtool 과 같이 쿼리(CatsDbStatsMapper.xml)가 코드로 계산하므로, 코드를 바꾸면 함께 고친다
    public enum AWART {
        ONSITE_SERVICE(800, "Work", true),
        TRAVEL_TO(400, "TRAV", true),
        TRAVEL_BACK(422, "TRAV", true),
        STANDBY_TRAVEL_TO(430, "SBTRAV", false),
        STANDBY_TRAVEL_BACK(431, "SBTRAV", false),
        TRAINING(882, "Training", true),
        MEETING(804, "Meeting", true),
        OFFICE(803, "Office", true),
        BREAK(850, "Break", false),
        WAITING_TIME_AT_CUSTOMER(410, "Work", true),
        COMPENSATION(805, "Comp", false),
        // CS Webtool 의 값 그대로 (쿼리의 비생산 코드는 806)
        NON_PRODUCTIVITY(805, "NonProd", false),
        REMOTE_CLARIFICATION(802, "Remote", true),
        REMOTE_WORK(979, "Remote", true),
        WORK1(812, "Work", true);

        private final int code;
        private final String group;
        private final boolean business;

        AWART(int code, String group, boolean business) {
            this.code = code;
            this.group = group;
            this.business = business;
        }

        // DB 값과 비교할 때 쓰는 문자열 코드
        public String code() {
            return String.valueOf(code);
        }

        public int getCode() {
            return code;
        }

        public String getGroup() {
            return group;
        }

        public boolean isBusiness() {
            return business;
        }
    }

    // 한 주(토 ~ 금) 근무시간의 표시기준: 근무시간이나 연장근무시간이 시작값 이상이면 그 단계다. 끝값은 표시기준 글자에만 쓴다
    // EW 기존 36시간에서 30시간으로 변경
    public enum WARNING {
        EARLY_WARNING(30, 31, 6, 8),
        WARNING(38, null, 9, null);

        private final int bhourStart;
        private final Integer bhourEnd;
        private final int ehourStart;
        private final Integer ehourEnd;

        WARNING(int bhourStart, Integer bhourEnd, int ehourStart, Integer ehourEnd) {
            this.bhourStart = bhourStart;
            this.bhourEnd = bhourEnd;
            this.ehourStart = ehourStart;
            this.ehourEnd = ehourEnd;
        }

        // 화면의 표시기준 글자 (근무시간 / 연장근무시간). 예) 36~37 / 6~8
        public String getDisplay() {
            return range(bhourStart, bhourEnd) + " / " + range(ehourStart, ehourEnd);
        }

        // 근무시간, 연장근무시간의 단계. 해당하지 않으면 null
        public static WARNING of(BigDecimal bhour, BigDecimal ehour) {
            if (WARNING.reached(bhour, ehour)) return WARNING;
            return EARLY_WARNING.reached(bhour, ehour) ? EARLY_WARNING : null;
        }

        private boolean reached(BigDecimal bhour, BigDecimal ehour) {
            return bhour.compareTo(BigDecimal.valueOf(bhourStart)) >= 0 || ehour.compareTo(BigDecimal.valueOf(ehourStart)) >= 0;
        }

        private static String range(int start, Integer end) {
            return end == null ? String.valueOf(start) : start + "~" + end;
        }
    }
}
