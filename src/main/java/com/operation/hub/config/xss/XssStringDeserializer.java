package com.operation.hub.config.xss;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.jdk.StringDeserializer;
import tools.jackson.databind.deser.std.StdScalarDeserializer;

/** JSON 본문(@RequestBody)의 문자열 값에서 HTML 특수문자를 바꾼다. XssConfig 가 MVC 의 JSON 변환기에만 붙인다 */
public class XssStringDeserializer extends StdScalarDeserializer<String> {

    public XssStringDeserializer() {
        super(String.class);
    }

    @Override
    public String deserialize(JsonParser p, DeserializationContext ctxt) throws JacksonException {
        return XssEscaper.escape(StringDeserializer.instance.deserialize(p, ctxt));
    }
}
