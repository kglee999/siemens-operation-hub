package com.operation.hub.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

import org.springframework.util.StringUtils;

/**
 * 외부 시스템이 부르는 API (/api/**) 의 Basic 인증 확인.
 * 헤더 "Authorization: Basic base64(username:password)" 를 설정의 계정과 비교한다 (SnowflakeApiController, CatsDbApiController).
 */
public final class BasicAuthUtil {

    private static final String BASIC_PREFIX = "Basic ";

    private BasicAuthUtil() {
    }

    // 맞으면 null, 아니면 사유
    public static String check(String authorization, String username, String password) {
        if (!StringUtils.hasText(authorization)) return "Authorization is Null";
        if (!authorization.regionMatches(true, 0, BASIC_PREFIX, 0, BASIC_PREFIX.length())) return "Authorization is Not Basic";

        String credential;
        try {
            credential = new String(Base64.getDecoder().decode(authorization.substring(BASIC_PREFIX.length()).trim()), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return "Authorization is Invalid";
        }

        // username:password (password 에 ':' 가 있을 수 있어 첫 번째 ':' 로 나눈다)
        int idx = credential.indexOf(':');
        if (idx < 0) return "Authorization is Invalid";

        // 비교 시간으로 값을 짐작할 수 없도록 MessageDigest.isEqual 로 비교한다
        boolean userMatched = MessageDigest.isEqual(username.getBytes(StandardCharsets.UTF_8), credential.substring(0, idx).getBytes(StandardCharsets.UTF_8));
        boolean passMatched = MessageDigest.isEqual(password.getBytes(StandardCharsets.UTF_8), credential.substring(idx + 1).getBytes(StandardCharsets.UTF_8));
        return userMatched && passMatched ? null : "Authorization is Not Matched";
    }
}
