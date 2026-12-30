package com.operation.hub.util;

import org.springframework.util.StringUtils;

/**
 * 문자열 공통 함수. 빈 값 확인은 Spring 의 StringUtils.hasText 를 그대로 쓴다.
 */
public final class StringUtil {

    private StringUtil() {
    }

    // 앞뒤 공백 (줄바꿈 없는 공백 &nbsp; 포함) 제거. null 은 빈 문자열 (엑셀 / 그리드에서 붙여 넣은 값)
    public static String trim(String value) {
        return value == null ? "" : value.replaceAll("^[\\s\\u00A0]+|[\\s\\u00A0]+$", "");
    }

    // 앞뒤 공백 제거. 비었거나 공백뿐이면 null (DB 에 빈 문자열 대신 null 로 넣을 때)
    public static String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    // max 글자보다 길면 앞의 max 글자만 (DB 컬럼 길이에 맞출 때)
    public static String cut(String value, int max) {
        return value != null && value.length() > max ? value.substring(0, max) : value;
    }

    // 앞뒤 공백과 앞에 채운 0 제거 (SAP 번호: 000000001037558130 → 1037558130). 0 뿐이면 빈 문자열, null 은 그대로
    public static String removeLeadingZeros(String value) {
        if (value == null) return null;

        String trimmed = value.trim();
        return StringUtils.trimLeadingCharacter(trimmed, '0');
    }

    // snake_case → camelCase (DB 컬럼명 → 필드명: cse1_no → cse1No)
    public static String toCamelCase(String value) {
        StringBuilder sb = new StringBuilder();
        boolean upper = false;
        for (char c : value.toCharArray()) {
            if (c == '_') {
                upper = true;
            } else {
                sb.append(upper ? Character.toUpperCase(c) : c);
                upper = false;
            }
        }
        return sb.toString();
    }
}
