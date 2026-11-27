package com.operation.hub.config.device;

import java.util.Locale;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 접속 기기 구분 (PC / 모바일 / 태블릿). CS Webtool 이 쓰던 spring-mobile 의 Device 를 대신한다
 * (spring-mobile 은 중단된 프로젝트라 Spring Boot 4 에서 쓸 수 없다).
 *
 * <p>컨트롤러 메서드의 인자로 받는다. {@link DeviceArgumentResolver} 가 요청의 User-Agent 로 판별해서 넣어 준다.
 * <pre>
 * public String schedule(Device device, Model model) {
 *     if (device.isMobile() || device.isTablet()) { ... }
 * }
 * </pre>
 *
 * <p>User-Agent 는 브라우저가 보내는 문자열이라 사용자가 바꿀 수 있다. 화면 분기에만 쓰고 권한 판단에는 쓰지 않는다.
 * iPadOS 13 이상의 Safari 는 기본으로 Mac 과 같은 User-Agent 를 보내므로 PC 로 판별된다.
 */
public enum Device {

    PC, MOBILE, TABLET;

    public boolean isPc() {
        return this == PC;
    }

    public boolean isMobile() {
        return this == MOBILE;
    }

    public boolean isTablet() {
        return this == TABLET;
    }

    /** 요청의 User-Agent (와 Sec-CH-UA-Mobile 헤더)로 판별 */
    public static Device from(HttpServletRequest request) {
        Device device = from(request.getHeader("User-Agent"));
        // 크롬 계열이 보내는 힌트 헤더: ?1 이면 모바일. User-Agent 로 PC 로 보였을 때만 참고한다
        if (device == PC && "?1".equals(request.getHeader("Sec-CH-UA-Mobile"))) {
            return MOBILE;
        }
        return device;
    }

    /** User-Agent 문자열로 판별. 값이 없거나 알 수 없으면 PC */
    public static Device from(String userAgent) {
        if (userAgent == null || userAgent.isBlank()) {
            return PC;
        }
        String ua = userAgent.toLowerCase(Locale.ROOT);

        // 태블릿을 먼저 본다. 안드로이드는 휴대폰만 "Mobile" 을 붙이므로, android 인데 mobile 이 없으면 태블릿이다
        if (ua.contains("ipad") || ua.contains("tablet") || ua.contains("kindle") || ua.contains("silk/")
                || ua.contains("playbook") || (ua.contains("android") && !ua.contains("mobile"))) {
            return TABLET;
        }
        // "Mobi" 는 iPhone, 안드로이드 폰, 모바일 Firefox / Opera 등이 공통으로 넣는다
        if (ua.contains("mobi") || ua.contains("iphone") || ua.contains("ipod") || ua.contains("windows phone")
                || ua.contains("blackberry") || ua.contains("opera mini")) {
            return MOBILE;
        }
        return PC;
    }
}
