package com.operation.hub.config.xss;

import java.lang.reflect.Modifier;
import java.util.Collection;

import org.springframework.util.ReflectionUtils;
import org.springframework.web.util.HtmlUtils;

/**
 * 입력 값의 HTML 특수문자 치환. 스프링의 HtmlUtils (htmlEscape / htmlUnescape) 를 쓴다.
 * CS Webtool 이 쓰던 naver lucy-xss 의 XssPreventer 와 결과가 같다 (모든 글자를 넣어 비교해 확인했다).
 * lucy-xss-servlet 필터는 javax.servlet 기반이라 Spring Boot 4 에서 쓸 수 없어 필터는 직접 만들었다.
 * <p>
 * &amp; &lt; &gt; " ' 뿐 아니라 HTML4 에 이름이 있는 글자를 모두 바꾼다 (' → &amp;#39;, · → &amp;middot;, © → &amp;copy;, × → &amp;times; ...).
 * 주의: htmlEscape(값, "UTF-8") 처럼 인코딩을 넘기면 다섯 글자만 바꿔서 lucy 와 달라진다. 인코딩 없이 부른다.
 * 한글과 그 밖의 글자는 그대로 둔다. CS Webtool 에서 저장된 값과 같은 모양이므로 그 데이터를 그대로 읽고 되돌릴 수 있다.
 * <p>
 * 요청 값은 {@link XssEscapeFilter}(폼 파라미터)와 {@link XssStringDeserializer}(JSON 본문)가 이 함수로 바꾼다.
 * 바뀐 값이 그대로 DB 에 저장되므로, 엑셀 / 메일처럼 HTML 이 아닌 곳으로 내보낼 때는 {@link #unescape} 로 되돌린다.
 * VO 한 건이나 목록을 통째로 되돌릴 때는 {@link #unescapeAll} 을 쓴다 (수정 화면의 입력 칸에 넣을 값, 엑셀로 내보낼 목록).
 */
public final class XssEscaper {

    private XssEscaper() {
    }

    // lucy XssPreventer.escape 와 결과가 같다
    public static String escape(String value) {
        return value == null ? null : HtmlUtils.htmlEscape(value);
    }

    // escape 의 반대 (lucy XssPreventer.unescape 와 결과가 같다). 저장된 값을 엑셀, 메일 본문(텍스트), 외부 시스템으로 내보낼 때 쓴다
    public static String unescape(String value) {
        return value == null ? null : HtmlUtils.htmlUnescape(value);
    }

    // VO 의 모든 문자열(String) 필드를 unescape 한다. 목록(Collection)을 주면 들어 있는 VO 를 모두 바꾼다.
    // 받은 객체를 직접 고쳐서 그대로 돌려준다. 상속받은 필드도 바꾸고, VO 안에 든 다른 VO 나 목록까지는 따라가지 않는다.
    // 예) model.addAttribute("hrData", XssEscaper.unescapeAll(hrTableService.findByIdx(idx)));
    //     List<HrData> rows = XssEscaper.unescapeAll(hrTableService.findAll(search));   // 엑셀로 내보낼 목록
    // 주의: 캐시에 든 객체(@Cacheable 결과)는 여러 요청이 함께 쓰므로 여기에 넘기지 않는다.
    public static <T> T unescapeAll(T target) {
        if (target == null) {
            return null;
        }
        if (target instanceof Collection<?> list) {
            list.forEach(XssEscaper::unescapeAll);
            return target;
        }
        if (target.getClass().getName().startsWith("java.")) {
            return target;   // String, Map, 숫자 같은 JDK 객체는 VO 가 아니다
        }
        ReflectionUtils.doWithFields(target.getClass(), field -> {
            ReflectionUtils.makeAccessible(field);
            field.set(target, unescape((String) field.get(target)));
        }, field -> field.getType() == String.class && !Modifier.isStatic(field.getModifiers()) && !Modifier.isFinal(field.getModifiers()));
        return target;
    }
}
