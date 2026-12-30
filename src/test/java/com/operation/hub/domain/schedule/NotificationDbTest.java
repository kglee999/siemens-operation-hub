package com.operation.hub.domain.schedule;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import com.operation.hub.domain.schedule.service.NotificationService;
import com.operation.hub.model.Notification;

/**
 * 기존 노티 조회의 SQL 을 실제 로컬 DB 로 확인한다. -Dmaindb.db-test=true 일 때만 돈다.
 * table.sql 의 DDL 로 같은 이름의 임시 테이블(이 연결에서만 보인다)을 만들어 쓰므로 실제 테이블과 데이터는 바뀌지 않는다.
 */
@SpringBootTest(properties = { "siemens.operation.maindb.yn=N", "siemens.operation.dispatch.yn=N", "siemens.operation.catsdb.yn=N" })
@Transactional
@EnabledIfSystemProperty(named = "maindb.db-test", matches = "true")
@DisplayName("기존 노티 조회 (실제 DB, 임시 테이블)")
class NotificationDbTest {

    private static final String TABLE = "siemens_p58_viqmel";

    @Autowired private NotificationService service;
    @Autowired private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() throws Exception {
        String ddl = new ClassPathResource("table.sql").getContentAsString(StandardCharsets.UTF_8);
        Matcher m = Pattern.compile("CREATE TABLE (?:IF NOT EXISTS )?" + TABLE + " (\\(.*?\\n\\)[^;]*);", Pattern.DOTALL).matcher(ddl);
        assertThat(m.find()).isTrue();
        jdbcTemplate.execute("CREATE TEMPORARY TABLE " + TABLE + " " + m.group(1));
        jdbcTemplate.update("insert into " + TABLE + " (notification_no, equipment_no, serial_no, description, creation_date) values"
            + " ('N1', '000000001037558130', 'S1', '오래된 노티', '20260401'), ('N2', '000000001037558130', 'S1', '최근 노티', '20260415'),"
            + " ('N3', '1037558130', 'S1', '0 이 없는 번호', '20260410'), ('N4', '000000001037558131', 'S2', '다른 장비', '20260420')");
    }

    @AfterEach
    void tearDown() {
        jdbcTemplate.execute("DROP TEMPORARY TABLE IF EXISTS " + TABLE);
    }

    @Test
    @DisplayName("앞을 0 으로 채운 장비 번호도 찾고, 최근 생성일 순서로 나온다")
    void findAllByEquipmentNo() {
        List<Notification> list = service.findAllByEquipmentNo("1037558130");
        assertThat(list).extracting(Notification::getNotificationNo).containsExactly("N2", "N3", "N1");
        assertThat(list.get(0).getDescription()).isEqualTo("최근 노티");
        assertThat(list.get(0).getCreationDate()).isEqualTo("20260415");
        assertThat(service.findAllByEquipmentNo("7558130")).isEmpty();
    }
}
