package com.operation.hub.scheduler;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;

import com.operation.hub.common.mapper.BatchJobMapper;
import com.operation.hub.common.service.BatchLogService;
import com.operation.hub.enums.JobType;
import com.operation.hub.api.mapper.MainDbMapper;
import com.operation.hub.model.batch.MainDb;
import com.operation.hub.api.service.MainDbService;

/**
 * 장비 반영 스케줄러를 실제 로컬 DB 로 끝까지 돌려 본다: 수신(SOURCE 교체 + 작업 등록) → MainDbScheduler.run → CFRM / 변경 이력 / 작업 완료.
 * DB 가 필요하므로 평소 ./mvnw test 에서는 건너뛰고, -Dmaindb.db-test=true 일 때만 돈다.
 * 테스트 트랜잭션이 끝나면 롤백되어 데이터는 남지 않는다. 배치 로그는 REQUIRES_NEW 라 롤백되지 않으므로 가짜로 바꾸고,
 * 예약 실행은 끈다 (테스트가 직접 부르는 scheduler 만 Y 로 바꾼다).
 */
@SpringBootTest(properties = { "siemens.operation.maindb.yn=N", "siemens.operation.dispatch.yn=N" })
@Transactional
@EnabledIfSystemProperty(named = "maindb.db-test", matches = "true")
@DisplayName("장비 반영 스케줄러 (실제 DB)")
class MainDbSchedulerDbTest {

    @Autowired private MainDbScheduler scheduler;
    @Autowired private MainDbService mainDbService;
    @Autowired private MainDbMapper mainDbMapper;
    @Autowired private BatchJobMapper batchJobMapper;
    @Autowired private JdbcTemplate jdbcTemplate;
    @MockitoBean private BatchLogService batchLogService;

    private static MainDb equipment(String equipmentNo, String cse1) {
        MainDb row = new MainDb();
        row.setEquipmentNo(equipmentNo);
        row.setEquipmentName("TEST EQUIPMENT");
        row.setSerialNo("S-" + equipmentNo);
        row.setMaterialNo("10430000");
        row.setCse1(cse1);
        return row;
    }

    private Map<String, MainDb> cfrmMap() {
        return mainDbMapper.findCfrmList().stream().collect(Collectors.toMap(MainDb::getEquipmentNo, Function.identity()));
    }

    @Test
    @DisplayName("수신 → 스케줄러 실행 → CFRM 추가 / 수정(이력) / 삭제, 작업 완료")
    void endToEnd() {
        ReflectionTestUtils.setField(scheduler, "mainDbYn", "Y");

        // 1차 수신 + 반영: CFRM 을 알려진 상태(T1, T2, T3)로 만든다
        mainDbService.insertSource(new ArrayList<>(List.of(
            equipment("ZZTEST-1", "홍길동"), equipment("ZZTEST-2", "김철수"), equipment("ZZTEST-3", "박민수"))), "SNOWFLAKE");
        scheduler.run();

        Map<String, MainDb> first = cfrmMap();
        assertThat(first).containsOnlyKeys("ZZTEST-1", "ZZTEST-2", "ZZTEST-3");
        assertThat(batchJobMapper.findJobListByType(JobType.SNOW_FLAKE.getCode())).isEmpty();
        Integer logBefore = jdbcTemplate.queryForObject("select count(*) from siemens_main_db_change_log", Integer.class);

        // 2차 수신: T1 SRS Connection Level 추가, T2 cse1 변경, T3 없음(삭제), T4 추가
        MainDb srsChanged = equipment("ZZTEST-1", "홍길동");
        srsChanged.setSrsConnectionLevel("Level 1");
        mainDbService.insertSource(new ArrayList<>(List.of(
            srsChanged, equipment("ZZTEST-2", "이영희"), equipment("ZZTEST-4", "최민호"))), "SNOWFLAKE");
        assertThat(batchJobMapper.findJobListByType(JobType.SNOW_FLAKE.getCode())).hasSize(1);

        scheduler.run();

        Map<String, MainDb> second = cfrmMap();
        assertThat(second).containsOnlyKeys("ZZTEST-1", "ZZTEST-2", "ZZTEST-4");
        assertThat(second.get("ZZTEST-1").getSrsConnectionLevel()).isEqualTo("Level 1");
        assertThat(second.get("ZZTEST-2").getCse1()).isEqualTo("이영희");
        assertThat(second.get("ZZTEST-4").getCse1()).isEqualTo("최민호");

        // 수정 이력: T1 의 srs_connection_level, T2 의 cse1
        Integer logAfter = jdbcTemplate.queryForObject("select count(*) from siemens_main_db_change_log", Integer.class);
        assertThat(logAfter - logBefore).isEqualTo(2);
        Map<String, Object> changeLog = jdbcTemplate.queryForMap(
            "select * from siemens_main_db_change_log where equipment_no = 'ZZTEST-2' order by idx desc limit 1");
        System.out.println("change_log: " + changeLog);

        // 삭제 테이블로 옮겨진 T3
        Integer deleted = jdbcTemplate.queryForObject(
            "select count(*) from siemens_main_db_cfrm_del where equipment_no = 'ZZTEST-3'", Integer.class);
        assertThat(deleted).isEqualTo(1);

        // 작업은 진행완료
        assertThat(batchJobMapper.findJobListByType(JobType.SNOW_FLAKE.getCode())).isEmpty();
        System.out.println("batch_job: " + jdbcTemplate.queryForList(
            "select idx, type, processed from siemens_batch_job order by idx desc limit 2"));

        // 다시 돌려도 진행전 작업이 없으므로 아무것도 바뀌지 않는다
        scheduler.run();
        assertThat(cfrmMap()).containsOnlyKeys("ZZTEST-1", "ZZTEST-2", "ZZTEST-4");
    }
}
