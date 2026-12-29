package com.operation.hub.domain.serviceCar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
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
import com.operation.hub.model.ServiceCar;
import com.operation.hub.model.ServiceCarMember;
import com.operation.hub.model.ServiceCarRecord;
import com.operation.hub.model.ServiceCarRecordRow;
import com.operation.hub.model.ServiceCarRow;
import com.operation.hub.model.search.ServiceCarCondition;
import com.operation.hub.model.ServiceCarStatsRow;
import com.operation.hub.model.search.ServiceCarRecordCondition;
import com.operation.hub.model.search.ServiceCarStatsCondition;
import com.operation.hub.domain.serviceCar.service.ServiceCarManageService;
import com.operation.hub.domain.serviceCar.service.ServiceCarRecordService;
import com.operation.hub.domain.serviceCar.service.ServiceCarStatsService;
import com.operation.hub.util.DateUtil;

/**
 * 차량관리, 운행기록부, 운행기록통계의 SQL 을 실제 로컬 DB 로 확인한다. DB 가 필요하므로 -Dservice-car.db-test=true 일 때만 돈다.
 * table.sql 의 DDL 로 같은 이름의 임시 테이블(이 연결에서만 보인다)을 만들어 쓰므로 실제 테이블과 데이터는 바뀌지 않는다.
 */
@SpringBootTest
@Transactional
@EnabledIfSystemProperty(named = "service-car.db-test", matches = "true")
@DisplayName("차량관리 (실제 DB, 임시 테이블)")
class ServiceCarManageDbTest {

    private static final List<String> TABLES = List.of("siemens_hr_data", "siemens_service_car", "siemens_service_car_member", "siemens_service_car_record");

    @Autowired private ServiceCarManageService service;
    @Autowired private ServiceCarRecordService recordService;
    @Autowired private ServiceCarStatsService statsService;
    @Autowired private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() throws Exception {
        String ddl = new ClassPathResource("table.sql").getContentAsString(StandardCharsets.UTF_8);
        for (String table : TABLES) {
            Matcher m = Pattern.compile("CREATE TABLE (?:IF NOT EXISTS )?" + table + " (\\(.*?\\n\\)[^;]*);", Pattern.DOTALL).matcher(ddl);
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
        assertThat(cars.get(0).getCreatedAt()).isNotNull();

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

    private long record(long memberIdx, String useDate, Integer before, int work, int company, int personal, String pernr) {
        ServiceCarRecord r = new ServiceCarRecord();
        r.setMemberIdx(memberIdx);
        r.setUseDate(useDate);
        if (before != null) r.setBeforePanelKm(BigDecimal.valueOf(before));
        r.setWorkKm(BigDecimal.valueOf(work));
        r.setCompanyWorkKm(BigDecimal.valueOf(company));
        r.setPersonalWorkKm(BigDecimal.valueOf(personal));
        recordService.save(r, pernr);
        return r.getIdx();
    }

    private ServiceCarRecordRow.ListResponse records(long memberIdx, String firstDate, String lastDate, String pernr) {
        ServiceCarRecordCondition search = new ServiceCarRecordCondition();
        search.setMemberIdx(memberIdx);
        search.setFirstDate(firstDate);
        search.setLastDate(lastDate);
        return recordService.findAll(search, pernr);
    }

    private List<ServiceCarStatsRow> stats(String firstDate, String lastDate, String owner, String carNum, String userNm) {
        ServiceCarStatsCondition search = new ServiceCarStatsCondition();
        search.setFirstDate(firstDate);
        search.setLastDate(lastDate);
        search.setOwner(owner);
        search.setCarNum(carNum);
        search.setUserNm(userNm);
        List<ServiceCarStatsRow> list = statsService.findAll(search);
        assertThat(statsService.countAll(search)).isEqualTo(list.size());
        assertThat(statsService.findExcelList(search)).hasSize(list.size());
        return list;
    }

    @Test
    @DisplayName("운행기록: 등록 → 수정 → 다음 사용자가 누적 거리를 이어받음 → 지워진 날 다시 입력 → 배정 삭제")
    void recordScenario() {
        LocalDate today = LocalDate.now();
        String d1 = DateUtil.toYmd(today.minusDays(3));
        String d2 = DateUtil.toYmd(today.minusDays(2));
        String d3 = DateUtil.toYmd(today.minusDays(1));
        jdbcTemplate.update("update siemens_hr_data set team = 'CSE', region = 'SG' where pernr = 'T001'");

        ServiceCar car = car("12가 3456", "C", 1, "T001", d1);
        car.setContractStartDate(DateUtil.toYmd(today.minusYears(1)));
        car.setContractEndDate(DateUtil.toYmd(today.plusYears(1)));
        service.insert(car, "ADMIN");
        car.setPernr("T002");
        car.setStartDate(d3);
        service.update(car, "ADMIN");

        ServiceCarMember first = recordService.findMemberList("T001").get(0);
        ServiceCarMember second = recordService.findMemberList("T002").get(0);
        assertThat(first.getDeptName()).isEqualTo("CSE SG");
        assertThat(first.getKorName()).isEqualTo("홍길동");
        assertThat(first.getLimitYn()).isEqualTo(1);
        assertThat(first.getFirstAssgn()).isTrue();
        assertThat(second.getFirstAssgn()).isFalse();
        assertThat(second.getDeptName()).isEmpty();

        // 등록하고 같은 날을 고치면 한 행이 바뀐다
        long idx = record(first.getIdx(), d1, 1000, 10, 10, 0, "T001");
        record(first.getIdx(), d2, null, 5, 0, 5, "T001");
        assertThat(record(first.getIdx(), d1, 2000, 10, 20, 0, "T001")).isEqualTo(idx);
        assertThat(liveRecords()).isEqualTo(2);

        // 전기차 충전량: 소수까지 저장하고, 입력하지 않은 날은 비어 있다
        ServiceCarRecord charge = recordService.findByUseDate(first, d1);
        assertThat(charge.getChargeKwh()).isNull();
        charge.setChargeKwh(new BigDecimal("32.55"));
        recordService.save(charge, "T001");
        assertThat(records(first.getIdx(), d1, d2, "T001").list()).extracting(ServiceCarRecordRow::getChargeKwh)
                .containsExactly(new BigDecimal("32.55"), null);

        ServiceCarRecordRow.ListResponse list = records(first.getIdx(), d1, d2, "T001");
        assertThat(list.list()).extracting(r -> r.getBeforePanelKm().intValue()).containsExactly(2000, 2030);
        assertThat(list.list()).extracting(r -> r.getAfterPanelKm().intValue()).containsExactly(2030, 2040);
        assertThat(list.sum().getDrivingSum()).isEqualByComparingTo("40");
        assertThat(list.sum().getWorkSum()).isEqualByComparingTo("35");
        assertThat(list.sum().getWorkRate()).isEqualByComparingTo("87.5");
        assertThat(list.sum().getWorkKmSum()).isEqualByComparingTo("15");
        assertThat(list.sum().getCompanyWorkKmSum()).isEqualByComparingTo("20");
        assertThat(list.sum().getPersonalWorkKmSum()).isEqualByComparingTo("5");
        assertThat(list.sum().getChargeSum()).isEqualByComparingTo("32.55");
        // 기간 안의 기록만 더하고, 기록이 없는 기간은 0 (충전량은 null)
        assertThat(records(first.getIdx(), d2, d2, "T001").sum().getDrivingSum()).isEqualByComparingTo("10");
        ServiceCarRecordRow.ListResponse none = records(second.getIdx(), d3, d3, "T002");
        assertThat(none.list()).hasSize(1);
        assertThat(none.sum().getDrivingSum()).isEqualByComparingTo("0");
        assertThat(none.sum().getWorkRate()).isEqualByComparingTo("0");
        assertThat(none.sum().getChargeSum()).isNull();
        // 둘째 날만 조회해도 누적 거리는 같다
        assertThat(records(first.getIdx(), d2, d2, "T001").list().get(0).getBeforePanelKm()).isEqualByComparingTo("2030");

        // 다음 사용자는 앞 사용자의 누적 거리에서 시작한다. 남의 배정에는 저장할 수 없다
        record(second.getIdx(), d3, null, 3, 0, 0, "T002");
        assertThat(records(second.getIdx(), d1, d3, "T002").list()).singleElement().satisfies(r -> {
            assertThat(r.getBeforePanelKm()).isEqualByComparingTo("2040");
            assertThat(r.getAfterPanelKm()).isEqualByComparingTo("2043");
        });
        assertThatThrownBy(() -> record(first.getIdx(), d2, null, 1, 0, 0, "T002")).isInstanceOf(BusinessException.class);

        // 운행기록통계: 배정마다 기간 안 기록의 합계. 최근 배정 먼저이고, 기간에 기록이 없는 배정은 나오지 않는다
        assertThat(stats(d1, d3, null, null, null)).satisfiesExactly(
                r -> {
                    assertThat(r.getPernr()).isEqualTo("T002");
                    assertThat(r.getKorName()).isEqualTo("김민준");
                    assertThat(r.getDrivingSum()).isEqualByComparingTo("3");
                    assertThat(r.getWorkRate()).isEqualByComparingTo("100");
                    assertThat(r.getChargeSum()).isNull();
                },
                r -> {
                    assertThat(r.getCarNum()).isEqualTo("12가 3456");
                    assertThat(r.getOwnerNm()).isEqualTo("회사");
                    assertThat(r.getDrivingSum()).isEqualByComparingTo("40");
                    assertThat(r.getWorkSum()).isEqualByComparingTo("35");
                    assertThat(r.getWorkRate()).isEqualByComparingTo("87.5");
                    assertThat(r.getChargeSum()).isEqualByComparingTo("32.55");
                    assertThat(r.getStartDate()).isEqualTo(DateUtil.toInputDate(d1));
                });
        assertThat(stats(d2, d2, null, null, null)).singleElement().satisfies(r -> assertThat(r.getDrivingSum()).isEqualByComparingTo("10"));
        assertThat(stats(d1, d3, "C", "3456", "홍길동")).extracting(ServiceCarStatsRow::getPernr).containsExactly("T001");
        assertThat(stats(d1, d3, null, null, "T002")).hasSize(1);
        assertThat(stats(d1, d3, "P", null, null)).isEmpty();

        // 배정 기간을 줄여 지워진 날의 기록은, 기간을 되돌리고 다시 입력하면 되살아난다
        ServiceCarMember period = new ServiceCarMember();
        period.setIdx(first.getIdx());
        period.setStartDate(d1);
        period.setEndDate(d1);
        service.updateMember(period, "ADMIN");
        assertThat(liveRecords()).isEqualTo(2);
        period.setEndDate(d2);
        service.updateMember(period, "ADMIN");
        record(first.getIdx(), d2, null, 1, 0, 0, "T001");
        assertThat(liveRecords()).isEqualTo(3);
        assertThat(jdbcTemplate.queryForObject("select count(*) from siemens_service_car_record where deleted_by is not null", Integer.class)).isZero();

        service.deleteMember(first.getIdx(), "ADMIN");
        assertThat(recordService.findMemberList("T001")).isEmpty();
        assertThat(recordService.findMemberList("T002").get(0).getFirstAssgn()).isTrue();
    }
}
