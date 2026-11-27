package com.operation.hub.config.xss;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

/** 요청 파라미터(쿼리 스트링, 폼, multipart 의 글자 항목)를 읽을 때 HTML 특수문자를 바꿔서 돌려준다. 파라미터 이름은 바꾸지 않는다 */
public class XssRequestWrapper extends HttpServletRequestWrapper {

    public XssRequestWrapper(HttpServletRequest request) {
        super(request);
    }

    @Override
    public String getParameter(String name) {
        return XssEscaper.escape(super.getParameter(name));
    }

    @Override
    public String[] getParameterValues(String name) {
        return escape(super.getParameterValues(name));
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> escaped = new LinkedHashMap<>();
        super.getParameterMap().forEach((name, values) -> escaped.put(name, escape(values)));
        return Collections.unmodifiableMap(escaped);
    }

    private static String[] escape(String[] values) {
        if (values == null) {
            return null;
        }
        String[] escaped = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            escaped[i] = XssEscaper.escape(values[i]);
        }
        return escaped;
    }
}
