package com.operation.hub.config.xss;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.jdk.StringDeserializer;
import tools.jackson.databind.deser.std.StdScalarDeserializer;

/**
 * JSON 본문(@RequestBody)의 문자열 값에서 HTML 특수문자를 바꾼다. XssConfig 가 MVC 의 JSON 변환기에만 붙인다.
 * siemens.xss.exclude-paths 로 뺀 주소(XssEscapeFilter 가 EXCLUDED 를 붙인 요청)는 바꾸지 않는다.
 */
public class XssStringDeserializer extends StdScalarDeserializer<String> {

    public XssStringDeserializer() {
        super(String.class);
    }

    @Override
    public String deserialize(JsonParser p, DeserializationContext ctxt) throws JacksonException {
        String value = StringDeserializer.instance.deserialize(p, ctxt);
        return isExcluded() ? value : XssEscaper.escape(value);
    }

    private static boolean isExcluded() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        return attributes != null && Boolean.TRUE.equals(attributes.getAttribute(XssEscapeFilter.EXCLUDED, RequestAttributes.SCOPE_REQUEST));
    }
}
