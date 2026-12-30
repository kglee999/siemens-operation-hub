package com.operation.hub.common.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.operation.hub.config.WebMvcConfig;
import com.operation.hub.enums.MailType;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.StreamUtils;

/**
 * 메일 발송 (MailService, MailType, message/messages_ko.properties, mail/*.html).
 * JavaMailSender 를 가짜로 바꿔 실제 메일은 보내지 않고, 만들어진 메일 내용을 확인한다.
 */
class MailServiceTest {

    private static final String[] TO = {"to1@example.com", "to2@example.com"};

    private JavaMailSender mailSender;
    private MimeMessage message;
    private MailService mailService;

    @BeforeEach
    void setUp() {
        mailSender = mock(JavaMailSender.class);
        message = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(message);
        mailService = new MailService(mailSender, new WebMvcConfig().messageSource());
        ReflectionTestUtils.setField(mailService, "sender", "from@example.com");
    }

    @ParameterizedTest
    @CsvSource({
            "ACCOUNT_REQUEST, Operation Hub 권한 요청",
            "ON_CALL_NOTI_REQUEST, On Call 장비 노티 발행 요청",
            "RUH_TRIGGERING_REQUEST, RUH Triggering 요청",
            "RUH_TRIGGERING_COMPLETE, RUH Triggering 완료",
            "SERVICE_KEY, 몽골 장비의 서비스키 발행 요청"
    })
    void subjectAndAddress(MailType type, String subject) throws Exception {
        mailService.sendEmail(type, Map.of(), TO);

        verify(mailSender).send(message);
        assertThat(message.getSubject()).isEqualTo(subject);
        assertThat(message.getFrom()[0].toString()).isEqualTo("from@example.com");
        assertThat(message.getRecipients(Message.RecipientType.TO)).extracting(Object::toString).containsExactly(TO);
    }

    // 근무시간 메일: 제목에도 이름과 시간이 들어간다
    @ParameterizedTest
    @CsvSource({
            "WORK_HOURS_OVER, 36, 홍길동님의 근무시간 36시간 초과, 이번 주 누적 근무시간이 36시간에 도달했습니다.",
            "WORK_HOURS_EXTRA_OVER, 9, 홍길동님의 연장근무시간 9시간 초과, 이번 주 누적 연장근무시간이 9시간에 도달했습니다.",
            "WORK_HOURS_LIMIT_OVER, 13, 홍길동님의 연장근무시간 13시간 초과, 업무시간이 52시간 초과되었습니다."
    })
    void workHoursSubjectAndText(MailType type, String hour, String subject, String text) throws Exception {
        mailService.sendEmail(type, Map.of("korName", "홍길동", "hour", hour), TO);

        verify(mailSender).send(message);
        assertThat(message.getSubject()).isEqualTo(subject);
        assertThat(readHtml()).contains("홍길동님, " + text);
    }

    // 본문 HTML 의 #{이름} 이 모두 값으로 바뀐다
    @ParameterizedTest
    @EnumSource(MailType.class)
    void replaceAllParams(MailType type) throws Exception {
        String html = StreamUtils.copyToString(new ClassPathResource(type.getHtmlPath()).getInputStream(), StandardCharsets.UTF_8);
        Map<String, String> param = new HashMap<>();
        Matcher matcher = Pattern.compile("#\\{([^}]+)}").matcher(html);
        while (matcher.find()) {
            param.put(matcher.group(1), "값-" + matcher.group(1) + "-끝");
        }
        assertThat(param).isNotEmpty();

        mailService.sendEmail(type, param, TO);

        verify(mailSender).send(message);
        String body = readHtml();
        assertThat(body).doesNotContain("#{");
        assertThat(body).contains(param.values());
    }

    // 발송 실패는 로그만 남기고 호출한 쪽으로 던지지 않는다
    @Test
    void sendFailIsNotThrown() {
        doThrow(new MailSendException("fail")).when(mailSender).send(any(MimeMessage.class));

        assertThatCode(() -> mailService.sendEmail(MailType.ACCOUNT_REQUEST, Map.of(), TO)).doesNotThrowAnyException();
    }

    // 보낼 메일을 실제 전송 형식으로 썼다가 다시 읽어 HTML 본문을 꺼낸다
    private String readHtml() throws Exception {
        message.saveChanges();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        message.writeTo(out);
        MimeMessage sent = new JavaMailSenderImpl().createMimeMessage(new ByteArrayInputStream(out.toByteArray()));
        return findHtml(sent);
    }

    private String findHtml(jakarta.mail.Part part) throws Exception {
        if (part.isMimeType("text/html")) {
            return (String) part.getContent();
        }
        if (part.getContent() instanceof jakarta.mail.Multipart multipart) {
            for (int i = 0; i < multipart.getCount(); i++) {
                String html = findHtml(multipart.getBodyPart(i));
                if (html != null) {
                    return html;
                }
            }
        }
        return null;
    }
}
