package com.operation.hub.config.xss;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 모든 요청의 파라미터에서 HTML 특수문자를 바꾼다 ({@link XssRequestWrapper}).
 * 제외할 주소는 application.yml 의 siemens.xss.exclude-paths (Ant 패턴, 컨텍스트 경로 제외)로 준다.
 * 제외한 요청에는 {@link #EXCLUDED} 속성을 붙여서 JSON 본문({@link XssStringDeserializer})도 바꾸지 않게 한다.
 */
public class XssEscapeFilter extends OncePerRequestFilter {

    // XSS 변환에서 뺀 요청이라는 표시 (요청 속성 이름)
    public static final String EXCLUDED = XssEscapeFilter.class.getName() + ".EXCLUDED";

    private final AntPathMatcher matcher = new AntPathMatcher();
    private final List<String> excludePaths;

    public XssEscapeFilter(List<String> excludePaths) {
        this.excludePaths = excludePaths == null ? List.of() : List.copyOf(excludePaths);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (isExcluded(request)) {
            request.setAttribute(EXCLUDED, Boolean.TRUE);
            chain.doFilter(request, response);
            return;
        }
        chain.doFilter(new XssRequestWrapper(request), response);
    }

    private boolean isExcluded(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return excludePaths.stream().anyMatch(pattern -> matcher.match(pattern, path));
    }
}
