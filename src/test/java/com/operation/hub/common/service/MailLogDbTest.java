package com.operation.hub.common.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import com.operation.hub.model.MailLog;

/**
 * 메일 발송 로그의 SQL 을 실제 로컬 DB 로 확인한다. -Dmail.db-test=true 일 때만 돈다.
 * table.sql 의 DDL 로 같은 이름의 임시 테이블을 만들어 쓰므로 실제 테이블은 바뀌지 않는다.
 */
@SpringBootTest(properties = { "siemens.operation.maindb.yn=N", "siemens.operation.dispatch.yn=N", "siemens.operation.catsdb.yn=N" })
@Transactional
@EnabledIfSystemProperty(named = "mail.db-test", matches = "true")
class MailLogDbTest {

    private static final String TABLE = "siemens_mail_log";

    @Autowired private MailLogService mailLogService;
    @Autowired private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() throws Exception {
        String ddl = new ClassPathResource("table.sql").getContentAsString(StandardCharsets.UTF_8);
        Matcher m = Pattern.compile("CREATE TABLE (?:IF NOT EXISTS )?" + TABLE + " (\\(.*?\\n\\)[^;]*);", Pattern.DOTALL).matcher(ddl);
        assertThat(m.find()).isTrue();
        jdbcTemplate.execute("CREATE TEMPORARY TABLE " + TABLE + " " + m.group(1));
    }

    @AfterEach
    void tearDown() {
        jdbcTemplate.execute("DROP TEMPORARY TABLE IF EXISTS " + TABLE);
    }

    @Test
    void insertThenResult() {
        MailLog success = mailLog();
        mailLogService.save(success);
        assertThat(row(success)).containsEntry("status", "A").containsEntry("ref_idx", 7L).containsEntry("created_by", "2025001").containsEntry("sent_at", null);
        assertThat(((String) row(success).get("subject"))).hasSize(500);
        assertThat(row(success).get("created_at")).isNotNull();

        success.success();
        mailLogService.save(success);
        assertThat(row(success)).containsEntry("status", "S").containsEntry("content", "<b>본문</b>");
        assertThat(row(success).get("sent_at")).isNotNull();

        MailLog fail = mailLog();
        mailLogService.save(fail);
        fail.fail("실".repeat(2000));
        mailLogService.save(fail);
        assertThat(row(fail)).containsEntry("status", "F").containsEntry("error_message", "실".repeat(2000)).containsEntry("receiver", "수".repeat(2000)).containsEntry("sent_at", null);
        // 다른 메일의 결과는 바뀌지 않는다
        assertThat(row(success)).containsEntry("status", "S");
    }

    private static MailLog mailLog() {
        MailLog mailLog = new MailLog();
        mailLog.setMailType("ON_CALL_NOTI_REQUEST_APP");
        mailLog.setRefIdx(7L);
        mailLog.setSender("from@example.com");
        mailLog.setReceiver("수".repeat(2000));
        mailLog.setSubject("제".repeat(500));
        mailLog.setContent("<b>본문</b>");
        mailLog.setCreatedBy("2025001");
        return mailLog;
    }

    private Map<String, Object> row(MailLog mailLog) {
        return jdbcTemplate.queryForMap("select * from " + TABLE + " where idx = ?", mailLog.getIdx());
    }
}
