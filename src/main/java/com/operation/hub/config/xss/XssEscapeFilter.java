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
 * 제외할 주소는 application.yaml 의 siemens.xss.exclude-paths (Ant 패턴, 컨텍스트 경로 제외)로 준다.
 */
public class XssEscapeFilter extends OncePerRequestFilter {

    private final AntPathMatcher matcher = new AntPathMatcher();
    private final List<String> excludePaths;

    public XssEscapeFilter(List<String> excludePaths) {
        this.excludePaths = excludePaths == null ? List.of() : List.copyOf(excludePaths);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return excludePaths.stream().anyMatch(pattern -> matcher.match(pattern, path));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        chain.doFilter(new XssRequestWrapper(request), response);
    }
}
