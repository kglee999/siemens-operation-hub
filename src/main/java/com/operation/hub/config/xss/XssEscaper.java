package com.operation.hub.config.xss;

/**
 * 입력 값의 HTML 특수문자 치환. CS Webtool 이 쓰던 lucy-xss-servlet 의 XssPreventer 와 같은 다섯 글자를 바꾼다
 * (lucy 는 javax.servlet 기반이라 Spring Boot 4 에서 쓸 수 없어 직접 구현).
 * <pre>
 *   &amp; → &amp;amp;   &lt; → &amp;lt;   &gt; → &amp;gt;   " → &amp;quot;   ' → &amp;#39;
 * </pre>
 * 요청 값은 {@link XssEscapeFilter}(폼 파라미터)와 {@link XssStringDeserializer}(JSON 본문)가 이 함수로 바꾼다.
 * 바뀐 값이 그대로 DB 에 저장되므로, 엑셀 / 메일처럼 HTML 이 아닌 곳으로 내보낼 때는 {@link #unescape} 로 되돌린다.
 */
public final class XssEscaper {

    private XssEscaper() {
    }

    public static String escape(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        StringBuilder sb = null;   // 바꿀 글자가 없으면 새 문자열을 만들지 않는다
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            String replaced = switch (c) {
                case '&' -> "&amp;";
                case '<' -> "&lt;";
                case '>' -> "&gt;";
                case '"' -> "&quot;";
                case '\'' -> "&#39;";
                default -> null;
            };
            if (replaced != null) {
                if (sb == null) {
                    sb = new StringBuilder(value.length() + 16).append(value, 0, i);
                }
                sb.append(replaced);
            } else if (sb != null) {
                sb.append(c);
            }
        }
        return sb == null ? value : sb.toString();
    }

    /** {@link #escape} 의 반대. 저장된 값을 엑셀, 메일 본문(텍스트), 외부 시스템으로 내보낼 때 쓴다 */
    public static String unescape(String value) {
        if (value == null || value.indexOf('&') < 0) {
            return value;
        }
        return value.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&#39;", "'").replace("&amp;", "&");
    }
}
