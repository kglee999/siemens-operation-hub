package com.operation.hub.serviceCar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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

import com.operation.hub.exception.BusinessException;
import com.operation.hub.serviceCar.model.ServiceCar;
import com.operation.hub.serviceCar.model.ServiceCarMember;
import com.operation.hub.serviceCar.model.ServiceCarRow;
import com.operation.hub.serviceCar.model.search.ServiceCarCondition;
import com.operation.hub.serviceCar.service.ServiceCarManageService;

/**
 * 차량관리의 SQL 을 실제 로컬 DB 로 확인한다. DB 가 필요하므로 -Dservice-car.db-test=true 일 때만 돈다.
 * table.sql 의 DDL 로 같은 이름의 임시 테이블(이 연결에서만 보인다)을 만들어 쓰므로 실제 테이블과 데이터는 바뀌지 않는다.
 */
@SpringBootTest
@Transactional
@EnabledIfSystemProperty(named = "service-car.db-test", matches = "true")
@DisplayName("차량관리 (실제 DB, 임시 테이블)")
class ServiceCarManageDbTest {

    private static final List<String> TABLES = List.of("siemens_hr_data", "siemens_service_car", "siemens_service_car_member", "siemens_service_car_record");

    @Autowired private ServiceCarManageService service;
    @Autowired private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() throws Exception {
        String ddl = new ClassPathResource("table.sql").getContentAsString(StandardCharsets.UTF_8);
        for (String table : TABLES) {
            Matcher m = Pattern.compile("CREATE TABLE IF NOT EXISTS " + table + " (\\(.*?\\) ENGINE=[^;]*);", Pattern.DOTALL).matcher(ddl);
            assertThat(m.find()).as(table).isTrue();
            jdbcTemplate.execute("CREATE TEMPORARY TABLE " + table + " " + m.group(1));
        }
        jdbcTemplate.update("insert into siemens_hr_data (pernr, kor_name, discarded) values ('T001', '홍길동', 0), ('T002', '김민준', 0), ('T003', '퇴사자', 1)");
    }

    @AfterEach
    void tearDown() {
        TABLES.forEach(table -> jdbcTemplate.execute("DROP TEMPORARY TABLE IF EXISTS " + table));
    }

    private static ServiceCar car(String carNum, String owner, int limitYn, String pernr, String startDate) {
        ServiceCar car = new ServiceCar();
        car.setCarNum(carNum);
        car.setCarType("쏘나타");
        car.setOwner(owner);
        car.setContractStartDate("20260101");
        car.setContractEndDate("20261231");
        car.setLimitYn(limitYn);
        car.setPernr(pernr);
        car.setStartDate(startDate);
        return car;
    }

    private List<ServiceCarRow> find(String owner, String carNum, String userNm, Integer limitYn) {
        ServiceCarCondition search = new ServiceCarCondition();
        search.setOwner(owner);
        search.setCarNum(carNum);
        search.setUserNm(userNm);
        search.setLimitYn(limitYn);
        List<ServiceCarRow> list = service.findAll(search);
        assertThat(service.countAll(search)).isEqualTo(list.size());
        assertThat(service.findExcelList(search)).hasSize(list.size());
        return list;
    }

    private int liveRecords() {
        return jdbcTemplate.queryForObject("select count(*) from siemens_service_car_record where discarded = 0", Integer.class);
    }

    @Test
    @DisplayName("등록 → 사용자 교체 → 검색 → 처분/종료 → 삭제")
    void scenario() {
        ServiceCar first = car("12가 3456", "C", 1, "T001", "20260101");
        service.insert(first, "ADMIN");
        ServiceCar second = car("34나 7890", "P", 0, null, null);
        service.insert(second, "ADMIN");
        assertThat(first.getIdx()).isNotNull();

        // 수정하면서 두 번째 사용자를 배정한다. 같은 차량의 줄은 최근 배정부터 이어진다
        ServiceCar change = car("12가 3456", "C", 1, "T002", "20260701");
        change.setIdx(first.getIdx());
        service.update(change, "ADMIN");

        List<ServiceCarRow> cars = find(null, "3456", null, null);
        assertThat(cars).extracting(ServiceCarRow::getKorName).containsExactly("김민준", "홍길동");
        assertThat(cars).extracting(ServiceCarRow::getStartDate).containsExactly("2026-07-01", "2026-01-01");
        assertThat(cars.get(0).getOwnerNm()).isEqualTo("회사");
        assertThat(cars.get(0).getLimitYnNm()).isEqualTo("제한");
        assertThat(cars.get(0).getContractEndDate()).isEqualTo("2026-12-31");
        assertThat(cars.get(0).getCreatedAt()).matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}");

        // 검색 조건. 사용자가 없는 차량도 나온다
        assertThat(find(null, null, null, null)).hasSize(3);
        assertThat(find("P", null, null, null)).singleElement().satisfies(r -> assertThat(r.getMemberIdx()).isNull());
        assertThat(find(null, null, null, 0)).extracting(ServiceCarRow::getCarNum).containsExactly("34나 7890");
        assertThat(find(null, null, "홍길", null)).extracting(ServiceCarRow::getPernr).containsExactly("T001");
        assertThat(find(null, null, "T002", null)).extracting(ServiceCarRow::getKorName).containsExactly("김민준");

        // 차량번호 중복, 사용자 검색 (삭제된 사용자는 배정할 수 없다)
        assertThatThrownBy(() -> service.insert(car("34나 7890", "C", 1, null, null), "ADMIN")).isInstanceOf(BusinessException.class);
        assertThat(service.findUser("홍길동").getPernr()).isEqualTo("T001");
        assertThatThrownBy(() -> service.findUser("퇴사자")).isInstanceOf(BusinessException.class);

        // 처분/종료: 기간 밖의 그 사용자 기록만 삭제된다
        ServiceCarMember member = service.findMemberByIdx(cars.get(1).getMemberIdx());
        ServiceCarMember other = service.findMemberByIdx(cars.get(0).getMemberIdx());
        assertThat(other.getAssgnNo()).isEqualTo(member.getAssgnNo() + 1);
        String insertRecord = "insert into siemens_service_car_record (use_date, car_idx, assgn_no, pernr) values (?, ?, ?, ?)";
        for (String date : List.of("20260115", "20260201", "20260630", "20260701")) {
            jdbcTemplate.update(insertRecord, date, member.getCarIdx(), member.getAssgnNo(), "T001");
        }
        jdbcTemplate.update(insertRecord, "20260702", other.getCarIdx(), other.getAssgnNo(), "T002");

        ServiceCarMember period = new ServiceCarMember();
        period.setIdx(member.getIdx());
        period.setStartDate("20260201");
        period.setEndDate("20260630");
        service.updateMember(period, "ADMIN");
        assertThat(service.findMemberByIdx(member.getIdx()).getEndDate()).isEqualTo("20260630");
        assertThat(liveRecords()).isEqualTo(3);

        // 사용자 삭제: 배정과 기록이 빠지고, 다음 배정순번은 삭제된 것 다음이다
        service.deleteMember(other.getIdx(), "ADMIN");
        assertThat(liveRecords()).isEqualTo(2);
        assertThat(find(null, "3456", null, null)).extracting(ServiceCarRow::getPernr).containsExactly("T001");
        change.setPernr("T002");
        service.update(change, "ADMIN");
        assertThat(service.findMemberByIdx(find(null, "3456", null, null).get(0).getMemberIdx()).getAssgnNo()).isEqualTo(other.getAssgnNo() + 1);

        // 차량 삭제: 목록에서 빠지고 같은 번호를 다시 등록할 수 있다
        service.delete(first.getIdx(), "ADMIN");
        assertThat(find(null, null, null, null)).extracting(ServiceCarRow::getCarNum).containsExactly("34나 7890");
        assertThatThrownBy(() -> service.findMemberByIdx(member.getIdx())).isInstanceOf(BusinessException.class);
        service.insert(car("12가 3456", "C", 1, null, null), "ADMIN");
    }
}
