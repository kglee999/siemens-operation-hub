package com.operation.hub.domain.snowflake;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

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

import com.operation.hub.domain.snowflake.service.EquipmentService;
import com.operation.hub.model.Equipment;
import com.operation.hub.model.search.EquipmentSearchCondition;

/**
 * 장비 검색 공통(EquipmentService.findSearchList)의 SQL 을 실제 로컬 DB 로 확인한다. -Dmaindb.db-test=true 일 때만 돈다.
 * table.sql 의 DDL 로 같은 이름의 임시 테이블(이 연결에서만 보인다)을 만들어 쓰므로 실제 테이블과 데이터는 바뀌지 않는다.
 */
@SpringBootTest(properties = { "siemens.operation.maindb.yn=N", "siemens.operation.dispatch.yn=N", "siemens.operation.catsdb.yn=N" })
@Transactional
@EnabledIfSystemProperty(named = "maindb.db-test", matches = "true")
@DisplayName("장비 검색 (실제 DB, 임시 테이블)")
class EquipmentSearchDbTest {

    private static final String TABLE = "siemens_main_db_cfrm";

    @Autowired private EquipmentService service;
    @Autowired private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() throws Exception {
        String ddl = new ClassPathResource("table.sql").getContentAsString(StandardCharsets.UTF_8);
        Matcher m = Pattern.compile("CREATE TABLE (?:IF NOT EXISTS )?" + TABLE + " (\\(.*?\\n\\)[^;]*);", Pattern.DOTALL).matcher(ddl);
        assertThat(m.find()).isTrue();
        jdbcTemplate.execute("CREATE TEMPORARY TABLE " + TABLE + " " + m.group(1));

        insert("E1", "CT", "27583", "728-106658", "나병원", "B Hospital", "ACTV", "CT");
        insert("E2", "MR", "S-27584", "728-106651", "가병원", "A Hospital", "ACTV", null);
        // 한글 병원명이 없으면 영문
        insert("E3", "XP", "99001", "728-206658", "", "C Hospital", "ACTV", "XP");
        // 검색하지 않는 장비: Active 가 아닌 것, BL 이 US 인 것
        insert("E4", "CT", "27585", "728-106652", "다병원", null, "INAC", "CT");
        insert("E5", "US", "27586", "728-106653", "라병원", null, "ACTV", "u s");
    }

    @AfterEach
    void tearDown() {
        jdbcTemplate.execute("DROP TEMPORARY TABLE IF EXISTS " + TABLE);
    }

    private void insert(String equipmentNo, String equipmentName, String serialNo, String funcLoc, String flocKr, String floc, String active, String bl) {
        jdbcTemplate.update("insert into " + TABLE + " (equipment_no, equipment_name, serial_no, material_no, func_loc, end_user_floc_kr, end_user_floc, active, bl, contract_status, application_type, ssm)"
            + " values (?, ?, ?, 'M', ?, ?, ?, ?, ?, 'On-Call', 'Apps', '김영업')", equipmentNo, equipmentName, serialNo, funcLoc, flocKr, floc, active, bl);
    }

    private List<Equipment> find(String searchType, String searchKey) {
        EquipmentSearchCondition search = new EquipmentSearchCondition();
        search.setSearchType(searchType);
        search.setSearchKey(searchKey);
        return service.findSearchList(search);
    }

    private List<String> findNo(String searchType, String searchKey) {
        return find(searchType, searchKey).stream().map(Equipment::getEquipmentNo).toList();
    }

    @Test
    @DisplayName("Functional Location: 번호의 일부로 찾고 병원명 순서로 나온다. 728- 은 있어도 없어도 된다")
    void funcLoc() {
        assertThat(findNo("FUNC_LOC", "10665")).containsExactly("E2", "E1");
        assertThat(findNo("FUNC_LOC", "06658")).containsExactlyInAnyOrder("E1", "E3");
        assertThat(findNo("FUNC_LOC", "728-106658")).containsExactly("E1");
        assertThat(findNo("FUNC_LOC", " 106658 ")).containsExactly("E1");
    }

    @Test
    @DisplayName("Serial No: 번호의 일부로 찾고, Functional Location 은 보지 않는다")
    void serialNo() {
        assertThat(findNo("SERIAL_NO", "2758")).containsExactly("E2", "E1");
        assertThat(findNo("SERIAL_NO", "106658")).isEmpty();
    }

    @Test
    @DisplayName("Active 가 아니거나 BL 이 US 인 장비는 번호가 맞아도 나오지 않는다")
    void excluded() {
        assertThat(findNo("SERIAL_NO", "27585")).isEmpty();
        assertThat(findNo("FUNC_LOC", "106653")).isEmpty();
    }

    @Test
    @DisplayName("화면이 쓰는 값이 모두 채워지고, 한글 병원명이 없으면 영문이다")
    void columns() {
        Equipment e = find("SERIAL_NO", "99001").get(0);
        assertThat(e.getEndUserFlocKr()).isEqualTo("C Hospital");
        assertThat(e.getEquipmentName()).isEqualTo("XP");
        assertThat(e.getSerialNo()).isEqualTo("99001");
        assertThat(e.getFuncLoc()).isEqualTo("728-206658");
        assertThat(e.getContractStatus()).isEqualTo("On-Call");
        assertThat(e.getApplicationType()).isEqualTo("Apps");
        assertThat(e.getSsm()).isEqualTo("김영업");
    }

    @Test
    @DisplayName("CS Sales 담당자: 전체 장비의 SSM 을 중복과 빈 값 없이 이름 순서로")
    void ssmList() {
        // E4 는 Active 가 아니고 E5 는 BL 이 US 지만 담당자 목록에는 들어간다
        jdbcTemplate.update("update " + TABLE + " set ssm = '박영업' where equipment_no = 'E4'");
        jdbcTemplate.update("update " + TABLE + " set ssm = '이영업' where equipment_no = 'E5'");
        jdbcTemplate.update("update " + TABLE + " set ssm = '' where equipment_no = 'E2'");
        jdbcTemplate.update("update " + TABLE + " set ssm = null where equipment_no = 'E3'");

        assertThat(service.findSsmList()).containsExactly("김영업", "박영업", "이영업");
    }

    @Test
    @DisplayName("결과가 많으면 100건까지만 나온다")
    void limit() {
        IntStream.range(0, 101).forEach(i -> insert("L" + i, "CT", "LIMIT" + i, "728-3", "병원", null, "ACTV", "CT"));
        assertThat(find("SERIAL_NO", "LIMIT")).hasSize(100);
    }
}
