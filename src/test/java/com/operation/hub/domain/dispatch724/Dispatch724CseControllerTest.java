package com.operation.hub.domain.dispatch724;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.operation.hub.common.mapper.LoginMapper;
import com.operation.hub.domain.dispatch724.mapper.CseListMapper;
import com.operation.hub.domain.dispatch724.mapper.Dispatch724CseMapper;
import com.operation.hub.model.CseDispatchType;
import com.operation.hub.model.DispatchEngineer;
import com.operation.hub.model.DispatchEquipment;
import com.operation.hub.model.DispatchHistory;
import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.util.DateUtil;

// 724 CSE Dispatch (Dispatch724CseController): 장비 조회, Available CSE List, 저장을 화면과 같은 요청으로 확인한다.
// DB 없이 돌도록 매퍼를 가짜로 바꾸고, 저장은 매퍼에 넘어간 값으로 확인한다. SQL 은 Dispatch724DbTest
@SpringBootTest
@AutoConfigureMockMvc
@WithUserDetails(value = "2025000", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
@DisplayName("724 CSE Dispatch")
class Dispatch724CseControllerTest {

    private static final String URL = "/dispatch724/cse";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private Dispatch724CseMapper dispatch724CseMapper;

    @MockitoBean
    private CseListMapper cseListMapper;

    @MockitoBean
    private LoginMapper loginMapper;

    private final String today = DateUtil.operationDay();

    @BeforeEach
    void setUp() {
        given(loginMapper.findByPernr("2025000")).willReturn(user("2025000", "ADM"));
        given(loginMapper.findByPernr("2025001")).willReturn(user("2025001", "BAS"));
        given(loginMapper.findByPernr("2025002")).willReturn(user("2025002", "ADV"));

        // 대구(053) 의 CT 장비
        given(dispatch724CseMapper.findEquipmentByNo("E1")).willReturn(equipment("E1", "VAR CTH", "RE", "053"));
        given(cseListMapper.countTypeByDate(today)).willReturn(1);
    }

    private static LoginVO user(String pernr, String accessLevel) {
        LoginVO user = new LoginVO();
        user.setPernr(pernr);
        user.setAccessLevel(accessLevel);
        return user;
    }

    private static DispatchEquipment equipment(String equipmentNo, String bl, String csRegion, String area) {
        DispatchEquipment e = new DispatchEquipment();
        e.setEquipmentNo(equipmentNo);
        e.setBl(bl);
        e.setCsRegion(csRegion);
        e.setArea(area);
        e.setHospitalName("대구병원");
        e.setEquipmentName("SOMATOM");
        e.setFuncLoc("FL-1");
        e.setSerialNo("1001");
        return e;
    }

    private static CseDispatchType type(String region, String subRegion, String modality, String dispatchType) {
        CseDispatchType t = new CseDispatchType();
        t.setRegion(region);
        t.setSubRegion(subRegion);
        t.setMainModality(modality);
        t.setDispatchType(dispatchType);
        return t;
    }

    private static DispatchEngineer engineer(String pernr, String korName) {
        DispatchEngineer e = new DispatchEngineer();
        e.setPernr(pernr);
        e.setKorName(korName);
        return e;
    }

    private static DispatchEngineer manager(String pernr, String korName) {
        DispatchEngineer e = engineer(pernr, korName);
        e.setManager(true);
        return e;
    }

    // ---------------------------------------------------------------- 권한

    @Test
    @DisplayName("화면: Dispatch Date 는 운영일")
    void page() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isOk())
                .andExpect(view().name("dispatch724/cse"))
                .andExpect(model().attribute("today", today));
    }

    @Test
    @WithAnonymousUser
    @DisplayName("권한: 로그인하지 않으면 로그인 화면으로")
    void pageNeedsLogin() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isFound()).andExpect(redirectedUrl("/user/login"));
    }

    @Test
    @WithUserDetails(value = "2025001", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("권한: Basic 은 장비와 Available CSE List 까지 볼 수 있고 저장은 403")
    void basicIsReadOnly() throws Exception {
        assertReadOnly();
    }

    @Test
    @WithUserDetails(value = "2025002", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("권한: Advanced 도 Basic 과 같다")
    void advancedIsReadOnly() throws Exception {
        assertReadOnly();
    }

    private void assertReadOnly() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isOk());
        mockMvc.perform(get(URL + "/equipment").param("serialNo", "1001")).andExpect(status().isOk());
        mockMvc.perform(get(URL + "/engineer").param("equipmentNo", "E1")).andExpect(status().isOk());

        mockMvc.perform(get(URL + "/noti-check").param("serviceNoti", "123").header("x-ajax-call", "true")).andExpect(status().isForbidden());
        save(today, "123", row("P1", false, "완료", "", "")).andExpect(status().isForbidden());
        verify(dispatch724CseMapper, never()).insertHistory(anyList());
    }

    // ---------------------------------------------------------------- 조회

    @Test
    @DisplayName("장비 조회: 앞뒤 공백을 지우고 원래 글자로 비교한다")
    void equipmentList() throws Exception {
        given(dispatch724CseMapper.findEquipmentList("A&B", "")).willReturn(List.of(equipment("E1", "CT", "RE", "053")));

        mockMvc.perform(get(URL + "/equipment").param("funcLoc", " A&B ").param("serialNo", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].hospitalName").value("대구병원"));
    }

    @Test
    @DisplayName("장비 조회: 조건이 없으면 400")
    void equipmentNeedsCondition() throws Exception {
        mockMvc.perform(get(URL + "/equipment").param("funcLoc", " "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("DISPATCH_INVALID"))
                .andExpect(jsonPath("$.data").value("Functional Location 또는 Serial No 를 입력하세요."));
        verify(dispatch724CseMapper, never()).findEquipmentList(any(), any());
    }

    @Test
    @DisplayName("Rotation: Area 의 Sub Region 배정을 먼저 쓰고, 첫 사람의 Manager 를 마지막으로 옮기고, 이번 주 근무시간을 넣는다")
    void rotationList() throws Exception {
        CseDispatchType daegu = type("RE", "대구", "CT", "ROT");
        given(cseListMapper.findTypeList(today)).willReturn(List.of(type("RE", "", "CT", "CSE"), type("RE", "부산", "CT", "CSE"), type("RE", "대구", "MR", "CSE"), daegu));
        given(dispatch724CseMapper.findRotationList(today, daegu)).willReturn(List.of(engineer("P1", "홍길동"), engineer("P9", "매니저"), engineer("P2", "김철수")));
        given(dispatch724CseMapper.findManager("P1")).willReturn(manager("P9", "매니저"));
        DispatchEngineer hour = engineer("P2", null);
        hour.setWorkHour(41.5);
        hour.setExtraHour(3);
        String[] week = DateUtil.weekPeriod(today);
        given(dispatch724CseMapper.findHourList(List.of("P1", "P2", "P9"), week[0], week[1])).willReturn(List.of(hour));

        mockMvc.perform(get(URL + "/engineer").param("equipmentNo", "E1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.dispatchType").value("Rotation"))
                .andExpect(jsonPath("$.data.list[*].pernr", contains("P1", "P2", "P9")))
                .andExpect(jsonPath("$.data.list[*].manager", contains(false, false, true)))
                .andExpect(jsonPath("$.data.list[*].workHour", contains(0.0, 41.5, 0.0)))
                .andExpect(jsonPath("$.data.list[1].extraHour").value(3.0));
    }

    @Test
    @DisplayName("Responsible CSE: 오늘 배정표가 없으면 앞의 마지막 배정표를 쓰지만 당직은 오늘 것. Sub Region 배정이 없으면 Sub Region 없는 행")
    void responsibleList() throws Exception {
        CseDispatchType common = type("RE", "", "CT", "RSP");
        given(cseListMapper.countTypeByDate(today)).willReturn(0);
        given(cseListMapper.findLatestDate(today)).willReturn("20200101");
        given(cseListMapper.findTypeList("20200101")).willReturn(List.of(type("RE", "부산", "CT", "ROT"), common));
        given(dispatch724CseMapper.findResponsibleList(today, common)).willReturn(List.of(engineer("P3", "당직자")));

        mockMvc.perform(get(URL + "/engineer").param("equipmentNo", "E1"))
                .andExpect(jsonPath("$.data.dispatchType").value("Responsible CSE"))
                .andExpect(jsonPath("$.data.list[*].pernr", contains("P3")));
    }

    @Test
    @DisplayName("1st CSE: 장비의 1st / 2nd CSE. 배정표에 맞는 행이 없으면 빈 목록")
    void cseList() throws Exception {
        given(cseListMapper.findTypeList(today)).willReturn(List.of(type("RE", "", "CT", "CSE")));
        given(dispatch724CseMapper.findCseList("E1")).willReturn(List.of(engineer("P4", "일차"), engineer("P5", "이차")));
        mockMvc.perform(get(URL + "/engineer").param("equipmentNo", "E1"))
                .andExpect(jsonPath("$.data.dispatchType").value("1st CSE"))
                .andExpect(jsonPath("$.data.list[*].pernr", contains("P4", "P5")));

        given(cseListMapper.findTypeList(today)).willReturn(List.of(type("SG", "", "CT", "CSE")));
        mockMvc.perform(get(URL + "/engineer").param("equipmentNo", "E1"))
                .andExpect(jsonPath("$.data.dispatchType").value(""))
                .andExpect(jsonPath("$.data.list", hasSize(0)));
    }

    // ---------------------------------------------------------------- 저장

    private static String row(String pernr, boolean manager, String dispatch, String reason, String remark) {
        return """
                {"pernr":"%s","korName":"이름","manager":%s,"workHour":41.5,"extraHour":0,"dispatch":"%s","reason":"%s","remark":"%s"}"""
                .formatted(pernr, manager, dispatch, reason, remark);
    }

    private ResultActions save(String date, String noti, String... rows) throws Exception {
        return mockMvc.perform(post(URL + "/save").with(csrf()).header("x-ajax-call", "true").contentType(MediaType.APPLICATION_JSON)
                .content("{\"equipmentNo\":\"E1\",\"date\":\"" + date + "\",\"serviceNoti\":\"" + noti + "\",\"list\":[" + String.join(",", rows) + "]}"));
    }

    @SuppressWarnings("unchecked")
    private List<DispatchHistory> saved() {
        ArgumentCaptor<List<DispatchHistory>> captor = ArgumentCaptor.forClass(List.class);
        verify(dispatch724CseMapper).insertHistory(captor.capture());
        return captor.getValue();
    }

    @Test
    @DisplayName("저장: 순번 1 부터, 쓰지 않는 불가사유 / Remark 는 비우고, Rotation 이면 완료한 CSE 만 마지막 순번으로 보낸다")
    void saveRows() throws Exception {
        CseDispatchType rotation = type("RE", "", "CT", "ROT");
        given(cseListMapper.findTypeList(today)).willReturn(List.of(rotation));

        save(today, "400123",
                row("P1", false, "불가", "통화불가", "버려질 글"),
                row("P2", false, "불가", "기타", "휴가 중"),
                row("P3", false, "완료", "Leave", "방문 예정"),
                row("P9", true, "Escalation 불가", "", "연락 안 됨"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(true))
                .andExpect(jsonPath("$.data.idxList", hasSize(4)));

        assertThat(saved()).extracting(DispatchHistory::getSeq, DispatchHistory::getPernr, DispatchHistory::getDispatch, DispatchHistory::getReason, DispatchHistory::getRemark)
                .containsExactly(
                        tuple(1, "P1", "불가", "통화불가", null),
                        tuple(2, "P2", "불가", "기타", "휴가 중"),
                        tuple(3, "P3", "완료", null, "방문 예정"),
                        tuple(4, "P9", "Escalation 불가", null, "연락 안 됨"));
        assertThat(saved()).allSatisfy(h -> {
            assertThat(h.getDate()).isEqualTo(today);
            assertThat(h.getBl()).isEqualTo("VAR CTH");
            assertThat(h.getHospitalName()).isEqualTo("대구병원");
            assertThat(h.getServiceNoti()).isEqualTo("400123");
            assertThat(h.getWorkHour()).isEqualTo("41.5");
            assertThat(h.getCreatedBy()).isEqualTo("2025000");
        });
        verify(dispatch724CseMapper).updateSnToLast(today, rotation, "P3");
        verify(dispatch724CseMapper, never()).updateSnToLast(anyString(), any(), eq("P1"));
    }

    @Test
    @DisplayName("저장: 어제 ~ 오늘 같은 Noti 의 이력이 있으면 그 날짜 / 장비 / 순번에 이어서 등록한다. Rotation 이 아니면 순번을 바꾸지 않는다")
    void saveContinuesSameNoti() throws Exception {
        DispatchHistory before = new DispatchHistory();
        before.setDate("20200101");
        before.setBl("MR");
        before.setHospitalName("이전병원");
        before.setSeq(3);
        given(dispatch724CseMapper.findHistoryByNoti(eq("400123"), anyString(), anyString())).willReturn(List.of(before));
        given(cseListMapper.findTypeList(today)).willReturn(List.of(type("RE", "", "CT", "CSE")));

        mockMvc.perform(get(URL + "/noti-check").param("serviceNoti", "400123")).andExpect(jsonPath("$.data").value(true));
        mockMvc.perform(get(URL + "/noti-check").param("serviceNoti", "999")).andExpect(jsonPath("$.data").value(false));

        save(today, "400123", row("P1", false, "완료", "", "")).andExpect(status().isOk());
        assertThat(saved()).singleElement().satisfies(h -> {
            assertThat(h.getSeq()).isEqualTo(4);
            assertThat(h.getDate()).isEqualTo("20200101");
            assertThat(h.getHospitalName()).isEqualTo("이전병원");
        });
        verify(dispatch724CseMapper, never()).updateSnToLast(anyString(), any(), anyString());
    }

    @Test
    @DisplayName("저장: 잘못된 값이 하나라도 있으면 400 이고 아무것도 저장하지 않는다")
    void saveRejectsInvalid() throws Exception {
        String ok = row("P1", false, "완료", "", "");
        save("20200101", "123", ok).andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("DISPATCH_INVALID"));
        save(today, "12a", ok).andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("INVALID_PARAM"));
        save(today, "", ok).andExpect(status().isBadRequest());
        save(today, "123").andExpect(status().isBadRequest());
        save(today, "123", ok, row("P2", false, "불가", "", "")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.data").value("이름 : 불가사유를 선택하세요."));
        save(today, "123", ok, row("P2", false, "불가", "없는 사유", "")).andExpect(status().isBadRequest());
        save(today, "123", ok, row("P2", false, "Escalation 완료", "", "")).andExpect(status().isBadRequest());
        save(today, "123", ok, row("P9", true, "완료", "", "")).andExpect(status().isBadRequest());

        verify(dispatch724CseMapper, never()).insertHistory(anyList());
    }

    // ---------------------------------------------------------------- 경계

    @Test
    @DisplayName("없는 장비: 조회와 저장 모두 400")
    void unknownEquipment() throws Exception {
        given(dispatch724CseMapper.findEquipmentByNo("E1")).willReturn(null);

        mockMvc.perform(get(URL + "/engineer").param("equipmentNo", "E1")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data").value("장비 정보를 찾을 수 없습니다."));
        save(today, "123", row("P1", false, "완료", "", "")).andExpect(status().isBadRequest());
        verify(dispatch724CseMapper, never()).insertHistory(anyList());
    }

    @Test
    @DisplayName("Modality 로 바꿀 수 없는 BL 이거나 CS Region 이 없는 장비는 빈 목록")
    void equipmentWithoutDispatchType() throws Exception {
        given(cseListMapper.findTypeList(today)).willReturn(List.of(type("RE", "", "CT", "CSE")));
        for (DispatchEquipment e : List.of(equipment("E1", "US", "RE", "053"), equipment("E1", null, "RE", "053"), equipment("E1", "CT", null, "053"))) {
            given(dispatch724CseMapper.findEquipmentByNo("E1")).willReturn(e);
            mockMvc.perform(get(URL + "/engineer").param("equipmentNo", "E1")).andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.dispatchType").value(""))
                    .andExpect(jsonPath("$.data.list", hasSize(0)));
        }
    }

    @Test
    @DisplayName("Area 의 Region 이 장비의 CS Region 과 다르면 Sub Region 없는 배정을 쓴다")
    void areaOfOtherRegion() throws Exception {
        // 053(대구)은 RE 인데 장비는 SG
        given(dispatch724CseMapper.findEquipmentByNo("E1")).willReturn(equipment("E1", "CT", "SG", "053"));
        given(cseListMapper.findTypeList(today)).willReturn(List.of(type("SG", "대구", "CT", "ROT"), type("SG", "", "CT", "CSE")));

        mockMvc.perform(get(URL + "/engineer").param("equipmentNo", "E1")).andExpect(jsonPath("$.data.dispatchType").value("1st CSE"));
    }

    @Test
    @DisplayName("Manager 가 없으면 Manager 줄 없이 보여 준다")
    void withoutManager() throws Exception {
        given(cseListMapper.findTypeList(today)).willReturn(List.of(type("RE", "", "CT", "CSE")));
        given(dispatch724CseMapper.findCseList("E1")).willReturn(List.of(engineer("P4", "일차")));

        mockMvc.perform(get(URL + "/engineer").param("equipmentNo", "E1"))
                .andExpect(jsonPath("$.data.list", hasSize(1)))
                .andExpect(jsonPath("$.data.list[0].manager").value(false));
    }

    @Test
    @DisplayName("저장: 이전 이력의 장비로 등록해도 순번은 지금 조회한 장비의 배정표에서 옮긴다. 같은 사람이 두 번 완료여도 한 번만")
    void moveUsesCurrentEquipment() throws Exception {
        DispatchHistory before = new DispatchHistory();
        before.setDate(today);
        before.setBl("MR");
        before.setSeq(1);
        given(dispatch724CseMapper.findHistoryByNoti(eq("123"), anyString(), anyString())).willReturn(List.of(before));
        CseDispatchType ct = type("RE", "", "CT", "ROT");
        given(cseListMapper.findTypeList(today)).willReturn(List.of(type("RE", "", "MR", "ROT"), ct));

        save(today, "123", row("P1", false, "완료", "", ""), row("P1", false, "완료", "", ""), row("P9", true, "Escalation 완료", "", "")).andExpect(status().isOk());

        verify(dispatch724CseMapper).updateSnToLast(today, ct, "P1");
        verify(dispatch724CseMapper, never()).updateSnToLast(anyString(), any(), eq("P9"));
        assertThat(saved()).extracting(DispatchHistory::getSeq).containsExactly(2, 3, 4);
    }

    @Test
    @DisplayName("저장: Remark 는 1000자까지, Noti 는 20자리까지")
    void saveLengthLimits() throws Exception {
        save(today, "123", row("P1", false, "완료", "", "가".repeat(1001))).andExpect(status().isBadRequest());
        save(today, "1".repeat(21), row("P1", false, "완료", "", "")).andExpect(status().isBadRequest());
        verify(dispatch724CseMapper, never()).insertHistory(anyList());

        save(today, "1".repeat(20), row("P1", false, "완료", "", "가".repeat(1000))).andExpect(status().isOk());
    }
}
