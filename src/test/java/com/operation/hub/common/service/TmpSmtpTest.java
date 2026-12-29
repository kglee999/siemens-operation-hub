package com.operation.hub.common.service;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.javamail.JavaMailSenderImpl;
@SpringBootTest(properties = {"spring.mail.properties.mail.smtp.connectiontimeout=10000", "spring.mail.properties.mail.smtp.timeout=10000"})
class TmpSmtpTest {
    @Autowired JavaMailSenderImpl sender;
    @Test void login() {
        try { sender.testConnection(); System.out.println("SMTP LOGIN OK"); }
        catch (Exception e) { System.out.println("SMTP LOGIN FAIL " + e.getClass().getSimpleName() + " " + e.getMessage().replaceAll("\\s+", " ")); }
    }
}
