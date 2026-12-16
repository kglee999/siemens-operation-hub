package com.operation.hub.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.jasypt.encryption.StringEncryptor;
import org.junit.jupiter.api.Test;

/**
 * 설정 값 암호화 확인 및 ENC(...) 값 만들기.
 * 만들기: ./mvnw test -Dtest=JasyptTest -Djasypt.plain=평문   (키를 바꾸려면 -Djasypt.key=...)
 * 출력된 ENC(...) 를 application.yml 에 붙여 넣는다. 실행할 때마다 값이 달라지지만 모두 같은 평문으로 복호화된다.
 * 확인: ./mvnw test -Dtest=JasyptTest -Djasypt.enc="ENC(...)"   (application.yml 의 값을 복호화해 평문을 출력한다)
 */
class JasyptTest {

    // application.yml 의 jasypt.encryptor.password 와 같은 값
    private static final String KEY = System.getProperty("jasypt.key", "siemens_encrypt_key");

    @Test
    void encryptAndDecrypt() {
        StringEncryptor encryptor = JasyptConfig.encryptor(KEY);
        // String plain = System.getProperty("jasypt.plain", "sample");
        String plain = "IF6+SnS[H8m7mN-0y&UI";

        String encrypted = encryptor.encrypt(plain);
        System.out.println("ENC(" + encrypted + ")");

        assertThat(encrypted).isNotEqualTo(plain);
        assertThat(encryptor.decrypt(encrypted)).isEqualTo(plain);
    }

    // -Djasypt.enc 로 받은 ENC(...) 값을 복호화해 출력한다. 값이 없으면 아무것도 하지 않는다
    @Test
    void decrypt() {
        String enc = System.getProperty("jasypt.enc");
        if (enc == null || enc.isBlank()) {
            return;
        }

        String value = enc.trim();
        if (value.startsWith("ENC(") && value.endsWith(")")) {
            value = value.substring(4, value.length() - 1);
        }
        System.out.println("PLAIN: " + JasyptConfig.encryptor(KEY).decrypt(value));
    }
}
