package com.operation.hub.common;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import com.operation.hub.common.service.LoginService;
import com.operation.hub.model.principal.LoginVO;

/**
 * 운행기록부 관리자(siemens_hr_data.car_admin_yn)를 실제 로컬 DB 로 확인한다: 로그인 조회(loginMapper.findByPernr)가 컬럼을 읽고,
 * 1 이면 ROLE_SERVICE_CAR_ADMIN 이 붙고 0 이면 붙지 않는다.
 * DB 가 필요하므로 평소 ./mvnw test 에서는 건너뛰고, -Dlogin.db-test=true 일 때만 돈다. 값은 테스트 트랜잭션이 끝나면 롤백된다.
 */
@SpringBootTest
@Transactional
@EnabledIfSystemProperty(named = "login.db-test", matches = "true")
@DisplayName("운행기록부 관리자 권한 (실제 DB)")
class LoginCarAdminDbTest {

    @Autowired private LoginService loginService;
    @Autowired private JdbcTemplate jdbcTemplate;

    // 테스트에 쓸 사용자: 삭제되지 않았고 사번이 있는 아무 한 명
    private String pernr;

    @BeforeEach
    void setUp() {
        List<String> list = jdbcTemplate.queryForList(
                "select pernr from siemens_hr_data where discarded = 0 and pernr is not null and pernr <> '' order by idx limit 1", String.class);
        assertThat(list).as("discarded = 0 인 사용자가 한 명은 있어야 한다").isNotEmpty();
        pernr = list.get(0);
    }

    private void setCarAdminYn(Integer value) {
        jdbcTemplate.update("update siemens_hr_data set car_admin_yn = ? where pernr = ? and discarded = 0", value, pernr);
    }

    @Test
    @DisplayName("컬럼이 있고 기본값은 0")
    void column() {
        Map<String, Object> column = jdbcTemplate.queryForMap(
                "select data_type, is_nullable, column_default from information_schema.columns where table_schema = database() and table_name = 'siemens_hr_data' and column_name = 'car_admin_yn'");
        assertThat(column.get("data_type")).isEqualTo("int");
        assertThat(String.valueOf(column.get("column_default"))).isEqualTo("0");
    }

    @Test
    @DisplayName("car_admin_yn = 1 이면 ROLE_SERVICE_CAR_ADMIN 이 붙는다")
    void carAdmin() {
        setCarAdminYn(1);

        LoginVO loginVO = loginService.loadUserByUsername(pernr);

        assertThat(loginVO.getCarAdminYn()).isEqualTo(1);
        assertThat(loginVO.isCarAdmin()).isTrue();
        assertThat(loginVO.getRoles()).contains("ROLE_BASIC", "ROLE_SERVICE_CAR_ADMIN");
    }

    // 한 테스트 안에서 같은 사번을 두 번 읽으면 MyBatis 세션 캐시가 JdbcTemplate 로 바꾼 값을 못 보므로, 경우마다 테스트를 나눈다

    @Test
    @DisplayName("car_admin_yn = 0 이면 붙지 않는다 (Admin 이어도)")
    void notCarAdminEvenIfAdmin() {
        jdbcTemplate.update("update siemens_hr_data set access_level = 'ADM' where pernr = ? and discarded = 0", pernr);
        setCarAdminYn(0);

        LoginVO loginVO = loginService.loadUserByUsername(pernr);

        assertThat(loginVO.isCarAdmin()).isFalse();
        assertThat(loginVO.getRoles()).contains("ROLE_ADMIN").doesNotContain("ROLE_SERVICE_CAR_ADMIN");
    }

    @Test
    @DisplayName("car_admin_yn = null 이어도 붙지 않는다")
    void notCarAdminWhenNull() {
        setCarAdminYn(null);

        LoginVO loginVO = loginService.loadUserByUsername(pernr);

        assertThat(loginVO.getCarAdminYn()).isNull();
        assertThat(loginVO.isCarAdmin()).isFalse();
    }
}
