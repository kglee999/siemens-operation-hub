package com.operation.hub.common.service;

import com.operation.hub.enums.MailType;
import com.operation.hub.model.MailLog;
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
import org.springframework.util.StringUtils;
import org.springframework.web.util.HtmlUtils;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MailService {

    // 로그인 사용자 없이 보내는 메일(스케줄러)의 등록자
    private static final String SYSTEM = "system";

    private final JavaMailSender mailSender;
    private final MessageSource messageSource;
    private final MailLogService mailLogService;

    @Value("${spring.mail.sender}")
    private String sender;
    // 운영이 아닌 서버(로컬 / 개발)에서 모든 메일을 받는 테스트 주소
    @Value("${spring.mail.test-receiver}")
    private String testReceiver;
    @Value("${server.dev.mode}")
    private String devMode;

    @Async
    public void sendEmail(MailType type, Map<String, String> param, String[] to) {
        sendEmail(type, param, to, new String[0], null, SYSTEM);
    }

    // cc: 참조, refIdx: 메일을 보내는 업무 데이터의 idx, createdBy: 보낸 사람의 사번. 본문은 HTML 이라 값을 이스케이프해서 넣는다.
    // 발송 이력은 siemens_mail_log 에 남긴다: 보내기 전에 저장하고 보낸 뒤 성공 / 실패를 저장
    @Async
    public void sendEmail(MailType type, Map<String, String> param, String[] to, String[] cc, Long refIdx, String createdBy) {
        // 운영이 아니면 받는 사람과 참조를 쓰지 않고 테스트 주소로만 보낸다
        if (!"prod".equals(devMode)) {
            if (!StringUtils.hasText(testReceiver)) return;
            to = new String[] { testReceiver };
            cc = new String[0];
        }

        MailLog mailLog = new MailLog();
        mailLog.setMailType(type.name());
        mailLog.setRefIdx(refIdx);
        mailLog.setSender(sender);
        mailLog.setReceiver(toReceiverText(to, cc));
        mailLog.setCreatedBy(createdBy);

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
                String value = entry.getValue() == null ? "" : entry.getValue();
                subject = subject.replace(key, value);
                String html = HtmlUtils.htmlEscape(value, StandardCharsets.UTF_8.name()).replace("\n", "<br>");
                content = content.replace(key, html);
            }

            mailLog.setSubject(subject);
            mailLog.setContent(content);
            mailLogService.save(mailLog);

            // 메일 발송
            send(to, cc, subject, content);
            mailLog.success();

        } catch(Exception e) {
            log.error("error", e);
            mailLog.fail(e.getMessage());
        }

        // 발송 결과 저장
        mailLogService.save(mailLog);
    }

    // 로그의 수신자: "a@x.com, b@x.com (CC: c@x.com)"
    private static String toReceiverText(String[] to, String[] cc) {
        String text = String.join(", ", to);
        if (cc.length > 0) text += " (CC: " + String.join(", ", cc) + ")";
        return text;
    }

    private void send(String[] to, String[] cc, String subject, String content) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
        helper.setFrom(sender);
        helper.setSubject(subject);
        helper.setTo(to);
        helper.setCc(cc);
        helper.setText(content, true);  // true HTML
        mailSender.send(message);
    }
}
