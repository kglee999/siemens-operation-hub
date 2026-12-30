package com.operation.hub.common.service;

import com.operation.hub.enums.MailType;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MailService {

    private final JavaMailSender mailSender;
    private final MessageSource messageSource;

    @Value("${spring.mail.sender}")
    private String sender;

    @Async
    public void sendEmail(MailType type, Map<String, String> param, String[] to) {
        Resource resource = new ClassPathResource(type.getHtmlPath());

        try (BufferedReader br = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            String content = sb.toString();
            String subject = messageSource.getMessage(type.getSubjectKey(), null, Locale.KOREAN);

            // 파라미터 REPLACE (제목, 본문)
            for (Map.Entry<String, String> entry : param.entrySet()) {
                String key = "#{" + entry.getKey() + "}";
                subject = subject.replace(key, entry.getValue());
                content = content.replace(key, entry.getValue());
            }

            // 메일 발송
            send(to, subject, content);

        } catch(Exception e) {
            log.error("error", e);
        }
    }

    public void send(String[] to, String subject, String content) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
        helper.setFrom(sender);
        helper.setSubject(subject);
        helper.setTo(to);
        helper.setText(content, true);  // true HTML
        mailSender.send(message);
    }
}
