package com.operation.hub.domain.dispatch724;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;

import java.util.List;

import org.mybatis.spring.SqlSessionTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import com.operation.hub.domain.dispatch724.service.Dispatch724CseService;
import com.operation.hub.domain.dispatch724.service.Dispatch724HistoryService;
import com.operation.hub.domain.schedule.mapper.RealTimeMapper;
import com.operation.hub.model.DispatchEngineer;
import com.operation.hub.model.DispatchEquipment;
import com.operation.hub.model.DispatchHistory;
import com.operation.hub.model.DispatchSaveRequest;
import com.operation.hub.model.RealTimeUser;
import com.operation.hub.model.search.DispatchHistoryCondition;
import com.operation.hub.model.search.RealTimeCondition;
import com.operation.hub.util.DateUtil;

/**
 * 724 CSE Dispatch / History 의 SQL 을 실제 로컬 DB 로 확인한다. DB 가 필요하므로 -Ddispatch.db-test=true 일 때만 돈다.
 * 실제로 없는 Region(ZZ) / 사번 / 장비를 넣어 쓰고, 테스트가 끝나면 모두 롤백한다.
 */
@SpringBootTest
@Transactional
@EnabledIfSystemProperty(named = "dispatch.db-test", matches = "true")
@DisplayName("724 CSE Dispatch / History (실제 DB, 롤백)")
class Dispatch724DbTest {

    @Autowired private Dispatch724CseService cseService;
    @Autowired private Dispatch724HistoryService historyService;
    @Autowired private RealTimeMapper realTimeMapper;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private SqlSessionTemplate sqlSessionTemplate;

    private final String today = DateUtil.operationDay();

    @BeforeEach
    void setUp() {
        String hr = "insert into siemens_hr_data (pernr, name, kor_name, role, manager, discarded) values (?, ?, ?, ?, ?, 0)";
        jdbcTemplate.update(hr, "ZT9", "Manager", "테스트매니저", "M", null);
        Long manager = jdbcTemplate.queryForObject("select idx from siemens_hr_data where pernr = 'ZT9'", Long.class);
        jdbcTemplate.update(hr, "ZT1", "One", "테스트일", "S", manager);
        jdbcTemplate.update(hr, "ZT2", "Two", "테스트이", "S", manager);

        String cfrm = "insert into siemens_main_db_cfrm (equipment_no, material_no, func_loc, serial_no, end_user_floc, end_user_floc_kr, equipment_name, bl, cs_region, active, cse1_no, cse2_no) values (?, 'ZTM', 'ZT-FL', ?, 'EN Hospital', ?, 'ZT & CT', ?, 'ZZ', ?, 'ZT2', 'ZT1')";
        jdbcTemplate.update(cfrm, "ZTE1", "ZTS1", "테스트병원", "CT", "ACTV");
        jdbcTemplate.update(cfrm, "ZTE2", "ZTS2", "", "US", "ACTV");
        jdbcTemplate.update(cfrm, "ZTE3", "ZTS3", "", "CT", "INAC");
    }

    private void dispatchType(String type) {
        // 매퍼를 거치지 않고 바꾸므로 같은 트랜잭션의 조회 캐시를 비운다
        sqlSessionTemplate.clearCache();
        jdbcTemplate.update("delete from siemens_dispatch_type where region = 'ZZ'");
        jdbcTemplate.update("insert into siemens_dispatch_type (date, region, sub_region, main_modality, dispatch_type, sn) values (?, 'ZZ', '', 'CT', ?, 0)", today, type);
    }

    private static DispatchSaveRequest.Row row(String pernr, boolean manager, String dispatch, String reason) {
        DispatchSaveRequest.Row row = new DispatchSaveRequest.Row();
        row.setPernr(pernr);
        row.setKorName(pernr);
        row.setManager(manager);
        row.setWorkHour(8);
        row.setDispatch(dispatch);
        row.setReason(reason);
        return row;
    }

    private List<DispatchHistory> find(DispatchHistoryCondition search) {
        search.setRegion("ZZ");
        search.setFirstDate(today);
        search.setLastDate(today);
        List<DispatchHistory> list = historyService.findAll(search);
        assertThat(historyService.countAll(search)).isEqualTo(list.size());
        assertThat(historyService.findExcelList(search)).hasSize(list.size());
        return list;
    }

    @Test
    @DisplayName("장비 조회 → 사람 조회(세 방식) → 저장 → 순번 이동 → 이력 검색 → 수정")
    void scenario() {
        // Active 가 아니거나 US 인 장비는 나오지 않는다
        assertThat(cseService.findEquipmentList("ZT-FL", "")).singleElement().satisfies(e -> {
            assertThat(e.getEquipmentNo()).isEqualTo("ZTE1");
            assertThat(e.getHospitalName()).isEqualTo("테스트병원");
        });
        assertThat(cseService.findEquipmentList("ZT-FL", "ZTS2")).extracting(DispatchEquipment::getEquipmentNo).isEmpty();

        // 1st CSE → 2nd CSE → Manager
        dispatchType("CSE");
        DispatchEngineer.ListResponse response = cseService.findEngineerList("ZTE1");
        assertThat(response.dispatchType()).isEqualTo("1st CSE");
        assertThat(response.list()).extracting(DispatchEngineer::getPernr, DispatchEngineer::getRoleNm, DispatchEngineer::isManager)
                .containsExactly(tuple("ZT2", "Staff", false), tuple("ZT1", "Staff", false), tuple("ZT9", "Manager", true));

        // Responsible CSE: 당직 순번이 가장 앞인 한 명
        dispatchType("RSP");
        jdbcTemplate.update("insert into siemens_duty (duty_date, region, main_modality, pernr, duty_seq) values (?, 'ZZ', 'CT', 'ZT2', 2), (?, 'ZZ', 'CT', 'ZT1', 1)", today, today);
        assertThat(cseService.findEngineerList("ZTE1").list()).extracting(DispatchEngineer::getPernr).containsExactly("ZT1", "ZT9");

        // Rotation: 순번 순서. 이번 주 근무시간 합계
        dispatchType("ROT");
        jdbcTemplate.update("insert into siemens_dispatch (date, region, sub_region, main_modality, pernr, sn) values (?, 'ZZ', '', 'CT', 'ZT1', 0), (?, 'ZZ', '', 'CT', 'ZT2', 1)", today, today);
        jdbcTemplate.update("insert into siemens_catsdb_stats (workdate, hr_idx, whour, ehour) select ?, idx, '7.5', '1.5' from siemens_hr_data where pernr = 'ZT1'", today);
        List<DispatchEngineer> rotation = cseService.findEngineerList("ZTE1").list();
        assertThat(rotation).extracting(DispatchEngineer::getPernr).containsExactly("ZT1", "ZT2", "ZT9");
        assertThat(rotation.get(0).getWorkHour()).isEqualTo(7.5);
        assertThat(rotation.get(0).getExtraHour()).isEqualTo(1.5);

        // 저장: 완료한 ZT1 이 마지막 순번으로 간다
        DispatchSaveRequest param = new DispatchSaveRequest();
        param.setEquipmentNo("ZTE1");
        param.setDate(today);
        param.setServiceNoti("99000111");
        param.setList(List.of(row("ZT1", false, "완료", null), row("ZT9", true, "Escalation 완료", null)));
        assertThat(cseService.existsRecentNoti("99000111")).isFalse();
        assertThat(cseService.save(param, "ZT9")).hasSize(2).doesNotContainNull().doesNotHaveDuplicates();
        assertThat(cseService.existsRecentNoti("99000111")).isTrue();
        assertThat(cseService.findEngineerList("ZTE1").list()).extracting(DispatchEngineer::getPernr).containsExactly("ZT2", "ZT1", "ZT9");

        // 같은 Noti 로 다시 저장하면 순번이 이어진다
        param.setList(List.of(row("ZT2", false, "불가", "통화불가")));
        cseService.save(param, "ZT9");

        // 이력 검색
        List<DispatchHistory> list = find(new DispatchHistoryCondition());
        assertThat(list).extracting(DispatchHistory::getSeq, DispatchHistory::getPernr, DispatchHistory::getDispatch)
                .containsExactly(tuple(1, "ZT1", "완료"), tuple(2, "ZT9", "Escalation 완료"), tuple(3, "ZT2", "불가"));
        assertThat(list.get(0).getEquipmentName()).isEqualTo("ZT & CT");
        assertThat(list.get(0).getCreatedByNm()).isEqualTo("테스트매니저");
        assertThat(list.get(0).getUpdatedByNm()).isNull();
        DispatchHistoryCondition search = new DispatchHistoryCondition();
        search.setBl("CT");
        search.setFuncLoc("T-F");
        search.setSerialNo("ZTS1");
        search.setServiceNoti("0001");
        search.setCseName("ZT2");
        search.setPernr("ZT2");
        search.setDispatch("불가");
        assertThat(find(search)).extracting(DispatchHistory::getSeq).containsExactly(3);
        search.setBl("MR");
        assertThat(find(search)).isEmpty();

        // 수정: Noti 를 바꾸면 같은 묶음이 함께 바뀐다
        DispatchHistory change = new DispatchHistory();
        change.setIdx(list.get(2).getIdx());
        change.setPernr("ZT2");
        change.setCseName("테스트이");
        change.setServiceNoti("99000222");
        change.setDispatch("완료");
        change.setRemark("다시 연락됨");
        historyService.update(change, "ZT1");
        assertThat(find(new DispatchHistoryCondition())).allSatisfy(h -> {
            assertThat(h.getServiceNoti()).isEqualTo("99000222");
            assertThat(h.getUpdatedByNm()).isEqualTo("테스트일");
        }).last().satisfies(h -> {
            assertThat(h.getDispatch()).isEqualTo("완료");
            assertThat(h.getReason()).isNull();
            assertThat(h.getRemark()).isEqualTo("다시 연락됨");
        });

        // Real-time Monitor 팝업: 준 사번만, 준 순서대로
        RealTimeCondition popup = new RealTimeCondition();
        popup.setDate(today);
        popup.setPernrList(List.of("ZT9", "ZT1"));
        assertThat(realTimeMapper.findUserList(popup)).extracting(RealTimeUser::getKorName).containsExactly("테스트매니저", "테스트일");
    }
}
