package com.operation.hub.config;

import com.ulisesbocchio.jasyptspringboot.annotation.EnableEncryptableProperties;
import org.jasypt.encryption.StringEncryptor;
import org.jasypt.encryption.pbe.StandardPBEStringEncryptor;
import org.jasypt.encryption.pbe.config.SimpleStringPBEConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * 설정 값 암호화 (Jasypt). application.yml 의 ENC(...) 값을 복호화한다.
 * CS Webtool 의 JasyptConfig 와 같은 설정이라 같은 키로 만든 ENC(...) 값을 그대로 쓸 수 있다.
 * 암호화 값은 JasyptTest 로 만든다.
 */
@Configuration
@EnableEncryptableProperties
public class JasyptConfig {

    // application.yml 의 jasypt.encryptor.bean 이 가리키는 이름
    @Primary
    @Bean("jasyptStringEncryptor")
    public StringEncryptor stringEncryptor(@Value("${jasypt.encryptor.password}") String password) {
        return encryptor(password);
    }

    // 키(password)로 암호화기를 만든다
    public static StringEncryptor encryptor(String password) {
        SimpleStringPBEConfig config = new SimpleStringPBEConfig();
        config.setPassword(password);
        config.setAlgorithm("PBEWITHHMACSHA512ANDAES_256");
        config.setKeyObtentionIterations("1000");    // 해싱 반복 횟수
        config.setPoolSize("1");
        config.setSaltGeneratorClassName("org.jasypt.salt.RandomSaltGenerator");
        config.setIvGeneratorClassName("org.jasypt.iv.RandomIvGenerator");
        config.setStringOutputType("base64");

        StandardPBEStringEncryptor encryptor = new StandardPBEStringEncryptor();
        encryptor.setConfig(config);
        return encryptor;
    }
}
