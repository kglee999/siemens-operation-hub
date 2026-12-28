package com.operation.hub.config.xss;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.http.converter.HttpMessageConverters;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

/**
 * XSS 입력 필터 설정. 서버로 들어오는 값의 HTML 특수문자를 바꾼다.
 * <ul>
 *   <li>폼 / 쿼리 파라미터: {@link XssEscapeFilter} (모든 주소. 제외는 siemens.xss.exclude-paths)</li>
 *   <li>JSON 본문(@RequestBody): {@link XssStringDeserializer}. MVC 가 요청을 읽는 JSON 변환기에만 붙이므로
 *       다른 곳의 JSON 처리(외부 API 응답, 로그인 토큰 등)는 바뀌지 않는다</li>
 * </ul>
 * 화면에 출력할 때의 이스케이프(c:out, siemens.util.escapeHtml)는 이와 별개로 계속 한다.
 */
@Configuration
public class XssConfig implements WebMvcConfigurer {

    private final JsonMapper jsonMapper;

    public XssConfig(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Bean
    public FilterRegistrationBean<XssEscapeFilter> xssEscapeFilter(@Value("${siemens.xss.exclude-paths:}") List<String> excludePaths) {
        FilterRegistrationBean<XssEscapeFilter> registration = new FilterRegistrationBean<>(new XssEscapeFilter(excludePaths));
        registration.addUrlPatterns("/*");
        registration.setOrder(1);
        return registration;
    }

    // @XssUnescape 를 붙인 검색 조건 필드는 원래 글자로 되돌려 받는다
    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addFormatterForFieldAnnotation(new XssUnescapeFormatterFactory());
    }

    /** 요청 본문을 읽는 JSON 변환기: Boot 가 만든 JsonMapper 설정은 그대로 두고 문자열 치환만 더한다 */
    // 컨트롤러 호출시 @RequestBody 로 데이터가 등록되면 VO 로 변환시에 호출되도록 XssStringDeserializer 등록함.
    @Override
    public void configureMessageConverters(HttpMessageConverters.ServerBuilder builder) {
        SimpleModule xss = new SimpleModule("xss");
        xss.addDeserializer(String.class, new XssStringDeserializer());
        builder.withJsonConverter(new JacksonJsonHttpMessageConverter(jsonMapper.rebuild().addModule(xss).build()));
    }
}
