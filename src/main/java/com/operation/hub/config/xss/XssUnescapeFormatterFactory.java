package com.operation.hub.config.xss;

import java.util.Set;

import org.springframework.format.AnnotationFormatterFactory;
import org.springframework.format.Parser;
import org.springframework.format.Printer;

import com.operation.hub.annotation.XssUnescape;

// @XssUnescape 가 붙은 필드에 요청 파라미터를 넣을 때 원래 글자로 되돌린다 (XssConfig 가 등록한다)
// AnnotationFormatterFactory<A>는 특정 애너테이션이 붙은 값에 Spring MVC의 문자열 변환 규칙을 적용하는 인터페이스입니다.
// 대표 예시는 Spring이 기본 제공하는 @DateTimeFormat입니다.
// 입력은 컨트롤러 메서드가 실행되기 전에 변환하고, 출력은 컨트롤러가 반환한 뒤 JSP를 렌더링할 때 변환합니다.
public class XssUnescapeFormatterFactory implements AnnotationFormatterFactory<XssUnescape> {

    @Override
    public Set<Class<?>> getFieldTypes() {
        return Set.of(String.class);
    }

    // 폼 제출 후 컨트롤러에 파라미터가 입력되면 해당 함수 실행됨.
    @Override
    public Parser<?> getParser(XssUnescape annotation, Class<?> fieldType) {
        return (text, locale) -> XssEscaper.unescape(text);
    }

    // Controller 동작 후 JSP 에 값이 랜더링 될 때 해당 함수 실행됨.
    // 값을 꺼낼 때는 바꾸지 않는다
    @Override
    public Printer<?> getPrinter(XssUnescape annotation, Class<?> fieldType) {
        return (value, locale) -> value.toString();
    }
}
