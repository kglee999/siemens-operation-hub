package com.operation.hub.common.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.operation.hub.common.mapper.MailLogMapper;
import com.operation.hub.config.WebMvcConfig;
import com.operation.hub.enums.MailType;
import com.operation.hub.model.MailLog;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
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
    private MailLogMapper mailLogMapper;
    // 저장할 때마다의 상태 (같은 객체를 다시 저장하므로 그때의 값을 적어 둔다)
    private final List<String> savedStatusList = new ArrayList<>();
    private MailLog mailLog;

    @BeforeEach
    void setUp() {
        mailSender = mock(JavaMailSender.class);
        message = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(message);
        mailLogMapper = mock(MailLogMapper.class);
        when(mailLogMapper.insert(any())).thenAnswer(inv -> {
            mailLog = inv.getArgument(0);
            mailLog.setIdx(1L);
            savedStatusList.add("insert " + mailLog.getStatus());
            return 1;
        });
        when(mailLogMapper.update(any())).thenAnswer(inv -> {
            savedStatusList.add("update " + inv.<MailLog>getArgument(0).getStatus());
            return 1;
        });
        mailService = new MailService(mailSender, new WebMvcConfig().messageSource(), new MailLogService(mailLogMapper));
        ReflectionTestUtils.setField(mailService, "sender", "from@example.com");
        ReflectionTestUtils.setField(mailService, "testReceiver", "test@example.com");
        ReflectionTestUtils.setField(mailService, "devMode", "prod");
    }

    @ParameterizedTest
    @CsvSource({
            "ACCOUNT_REQUEST, Operation Hub 권한 요청",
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

    // On Call 노티 메일: 제목에 병원 / 장비 / Functional Location, 참조, 본문의 값은 HTML 이스케이프
    @ParameterizedTest
    @CsvSource({
            "ON_CALL_NOTI_INFORM, [Inform]",
            "ON_CALL_NOTI_REQUEST, [Request]",
            "ON_CALL_NOTI_INFORM_APP, [Inform]",
            "ON_CALL_NOTI_REQUEST_APP, [Request]"
    })
    void onCallNoti(MailType type, String prefix) throws Exception {
        Map<String, String> param = new LinkedHashMap<>();
        param.put("content", "#{hospitalName} 장비입니다.\n확인해 주세요.");
        param.putAll(Map.of("hospitalName", "A&B 병원", "equipmentName", "SOMATOM", "funcLoc", "728-106384", "description", "<b>Table</b>"));
        param.put("ssm", null);

        mailService.sendEmail(type, param, TO, new String[] {"cc@example.com"}, 7L, "2025001");

        assertThat(message.getSubject()).isEqualTo(prefix + " On Call 장비 노티 발행 / A&B 병원 / SOMATOM / 728-106384");
        assertThat(message.getRecipients(Message.RecipientType.CC)).extracting(Object::toString).containsExactly("cc@example.com");
        assertThat(readHtml()).contains("A&amp;B 병원 장비입니다.<br>확인해 주세요.", "&lt;b&gt;Table&lt;/b&gt;").doesNotContain("<b>Table</b>", "#{ssm}");
    }

    // 운영이 아니면 받는 사람과 참조 대신 테스트 주소로만 보낸다
    @ParameterizedTest
    @CsvSource({"local", "dev"})
    void testReceiverOnly(String devMode) throws Exception {
        ReflectionTestUtils.setField(mailService, "devMode", devMode);

        mailService.sendEmail(MailType.ON_CALL_NOTI_REQUEST, Map.of(), TO, new String[] {"cc@example.com"}, 7L, "2025001");

        verify(mailSender).send(message);
        assertThat(message.getAllRecipients()).extracting(Object::toString).containsExactly("test@example.com");
        // 로그에도 실제로 보낸 주소를 남긴다
        assertThat(mailLog.getReceiver()).isEqualTo("test@example.com");
    }

    // 운영이 아닌데 테스트 주소가 없으면 보내지 않는다
    @Test
    void noTestReceiver() {
        ReflectionTestUtils.setField(mailService, "devMode", "local");
        ReflectionTestUtils.setField(mailService, "testReceiver", "");

        mailService.sendEmail(MailType.ON_CALL_NOTI_REQUEST, Map.of(), TO);

        verify(mailSender, never()).send(any(MimeMessage.class));
        verifyNoInteractions(mailLogMapper);
    }

    // 발송 이력: 보내기 전에 발송전(A)으로 저장하고, 보낸 뒤 발송성공(S)
    @Test
    void mailLogSuccess() {
        mailService.sendEmail(MailType.ON_CALL_NOTI_INFORM, Map.of("hospitalName", "A병원"), TO, new String[] {"cc@example.com"}, 7L, "2025001");

        assertThat(savedStatusList).containsExactly("insert A", "update S");
        assertThat(mailLog.getMailType()).isEqualTo("ON_CALL_NOTI_INFORM");
        assertThat(mailLog.getRefIdx()).isEqualTo(7L);
        assertThat(mailLog.getSender()).isEqualTo("from@example.com");
        assertThat(mailLog.getReceiver()).isEqualTo("to1@example.com, to2@example.com (CC: cc@example.com)");
        assertThat(mailLog.getSubject()).startsWith("[Inform] On Call 장비 노티 발행 / A병원");
        assertThat(mailLog.getContent()).contains("A병원");
        assertThat(mailLog.getSentAt()).isNotNull();
        assertThat(mailLog.getErrorMessage()).isNull();
        assertThat(mailLog.getCreatedBy()).isEqualTo("2025001");
    }

    // 로그를 저장하지 못해도 메일은 보낸다
    @Test
    void mailLogFailDoesNotStopMail() {
        doThrow(new IllegalStateException("db down")).when(mailLogMapper).insert(any());

        mailService.sendEmail(MailType.ACCOUNT_REQUEST, Map.of(), TO);

        verify(mailSender).send(message);
    }

    // 표의 항목과 순서: APP 은 Service 가 없고, SSM 은 요청 메일에만 있다 (요구사항 "3. My Schedule.xlsx")
    @ParameterizedTest
    @CsvSource({
            "ON_CALL_NOTI_INFORM, 'Date,CSE Name,Service,Hospital Name,Equipment Name,Functional Location,Contract Status,Sales Approval,Description'",
            "ON_CALL_NOTI_REQUEST, 'SSM,Date,CSE Name,Service,Hospital Name,Equipment Name,Functional Location,Contract Status,Sales Approval,Description'",
            "ON_CALL_NOTI_INFORM_APP, 'Date,CSE Name,Hospital Name,Equipment Name,Functional Location,Contract Status,Sales Approval,Description'",
            "ON_CALL_NOTI_REQUEST_APP, 'SSM,Date,CSE Name,Hospital Name,Equipment Name,Functional Location,Contract Status,Sales Approval,Description'"
    })
    void onCallNotiItems(MailType type, String items) throws Exception {
        String html = StreamUtils.copyToString(new ClassPathResource(type.getHtmlPath()).getInputStream(), StandardCharsets.UTF_8);

        assertThat(Pattern.compile("<th[^>]*>([^<]+)</th>").matcher(html).results().map(m -> m.group(1))).containsExactly(items.split(","));
    }

    // 근무시간 메일: 제목에도 이름과 시간이 들어간다
    @ParameterizedTest
    @CsvSource({
            "WORK_HOURS_OVER, 30, 홍길동님의 근무시간 30시간 초과, 이번 주 누적 근무시간이 30시간에 도달했습니다.",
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

    // 발송 실패는 이력에 남기고 호출한 쪽으로 던지지 않는다
    @Test
    void sendFailIsNotThrown() {
        doThrow(new MailSendException("fail")).when(mailSender).send(any(MimeMessage.class));

        assertThatCode(() -> mailService.sendEmail(MailType.ACCOUNT_REQUEST, Map.of(), TO)).doesNotThrowAnyException();

        // 발송 이력: 발송실패(F) 와 사유
        assertThat(savedStatusList).containsExactly("insert A", "update F");
        assertThat(mailLog.getErrorMessage()).isEqualTo("fail");
        assertThat(mailLog.getSentAt()).isNull();
        assertThat(mailLog.getCreatedBy()).isEqualTo("system");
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
