package com.operation.hub.domain.dispatch724;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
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
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.operation.hub.util.DateUtil;
import com.operation.hub.common.mapper.LoginMapper;
import com.operation.hub.domain.dispatch724.mapper.CseListMapper;
import com.operation.hub.model.CseDispatch;
import com.operation.hub.model.CseDispatchType;
import com.operation.hub.domain.dispatch724.service.CseListService;
import com.operation.hub.model.principal.LoginVO;

// 724 CSE List (CseListController): 화면, 조회, 자동 채우기, 저장을 화면과 같은 요청으로 확인하고, 스케줄러가 쓰는 복사(copyLatest)는 서비스로 확인한다.
// DB 없이 돌도록 매퍼를 가짜로 바꾸고, 저장은 매퍼에 넘어간 값으로 확인한다
@SpringBootTest
@AutoConfigureMockMvc
@WithUserDetails(value = "2025000", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
@DisplayName("724 CSE List")
class CseListControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CseListService cseListService;

    @MockitoBean
    private CseListMapper cseListMapper;

    @MockitoBean
    private LoginMapper loginMapper;

    // 저장할 수 있는 날짜 (운영일 당일)
    private final String today = DateUtil.operationDay();

    @BeforeEach
    void setUp() {
        // 2025000 은 저장할 수 있는 Admin, 2025001 은 조회만 하는 Basic
        given(loginMapper.findByPernr("2025000")).willReturn(user("2025000", "ADM"));
        given(loginMapper.findByPernr("2025001")).willReturn(user("2025001", "BAS"));

        given(cseListMapper.findHrListByName("홍길동")).willReturn(List.of(hr(11L, "1001", "Gildong Hong", "홍길동")));
        given(cseListMapper.findHrListByName("Chulsoo Kim")).willReturn(List.of(hr(12L, "1002", "Chulsoo Kim", "김철수")));
    }

    private static LoginVO user(String pernr, String accessLevel) {
        LoginVO user = new LoginVO();
        user.setPernr(pernr);
        user.setAccessLevel(accessLevel);
        return user;
    }

    private static CseDispatch hr(Long hrIdx, String pernr, String name, String korName) {
        CseDispatch d = new CseDispatch();
        d.setHrIdx(hrIdx);
        d.setPernr(pernr);
        d.setName(name);
        d.setKorName(korName);
        return d;
    }

    private static CseDispatch dispatch(String date, String region, String subRegion, String modality, String pernr, String korName) {
        return new CseDispatch(date, region, subRegion, modality, pernr, null, korName, null, null);
    }

    // ---------------------------------------------------------------- 권한

    @Test
    @WithUserDetails(value = "2025001", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("권한: Basic 은 당일도 조회만 (editable false), 저장은 403")
    void basicIsReadOnly() throws Exception {
        mockMvc.perform(get("/dispatch724/cse-list/list").param("date", today))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.editable").value(false));

        mockMvc.perform(post("/dispatch724/cse-list/save").with(csrf()).header("x-ajax-call", "true")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"" + today + "\",\"list\":[]}"))
                .andExpect(status().isForbidden());

        verify(cseListMapper, never()).insertType(any(), any());
    }

    // ---------------------------------------------------------------- 화면 / 조회

    @Test
    @DisplayName("화면: 그리드에서 고를 값(Region, CSE Main Modality, Dispatch 이름)을 넣는다")
    void page() throws Exception {
        mockMvc.perform(get("/dispatch724/cse-list"))
                .andExpect(status().isOk())
                .andExpect(view().name("dispatch724/cse-list"))
                .andExpect(model().attribute("optionsJson", containsString("\"dispatchTypeList\":[\"Rotation\",\"Responsible CSE\",\"1st CSE\"]")))
                .andExpect(model().attribute("optionsJson", containsString("\"RE\":[\"대구\",\"부산\"]")))
                .andExpect(model().attribute("optionsJson", containsString("\"modalityList\":[\"ATAX\",\"CT\",\"MR\",\"MI\"]")));
    }

    @Test
    @DisplayName("조회: 당일은 수정 가능. Rotation 은 저장된 엔지니어의 한글명 (한글명이 없으면 빼고 앞으로 채운다), Responsible CSE 는 그 날짜의 724 당직 관리에서 순번이 가장 앞인 한글명 있는 사람")
    void listToday() throws Exception {
        given(cseListMapper.findTypeList(today)).willReturn(List.of(
                new CseDispatchType(today, "SG", "", "CT", "RSP", null),
                new CseDispatchType(today, "RE", "부산", "CT", "ROT", null),
                new CseDispatchType(today, "SG", "", "MR", "CSE", null)));
        CseDispatch english = dispatch(today, "RE", "부산", "CT", "1003", null);
        english.setName("John Doe");
        given(cseListMapper.findAll(today)).willReturn(List.of(
                english,
                dispatch(today, "RE", "부산", "CT", "1001", "홍길동"),
                dispatch(today, "RE", "부산", "CT", "1004", "이영희"),
                dispatch(today, "SG", "", "MR", "1002", "김철수")));
        given(cseListMapper.findResponsibleList(today, "SG", "CT")).willReturn(List.of(hr(31L, "3001", "No Kor", null), hr(32L, "3002", "Duty One", "당직1"), hr(33L, "3003", "Duty Two", "당직2")));

        mockMvc.perform(get("/dispatch724/cse-list/list").param("date", today))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.date").value(today))
                .andExpect(jsonPath("$.data.editable").value(true))
                .andExpect(jsonPath("$.data.list", hasSize(3)))
                .andExpect(jsonPath("$.data.list[0].dispatchType").value("Responsible CSE"))
                .andExpect(jsonPath("$.data.list[0].engineer1").value("당직1"))
                .andExpect(jsonPath("$.data.list[0].engineer2").doesNotExist())
                .andExpect(jsonPath("$.data.list[1].subRegion").value("부산"))
                .andExpect(jsonPath("$.data.list[1].dispatchType").value("Rotation"))
                .andExpect(jsonPath("$.data.list[1].engineer1").value("홍길동"))
                .andExpect(jsonPath("$.data.list[1].engineer2").value("이영희"))
                .andExpect(jsonPath("$.data.list[1].engineer3").doesNotExist())
                .andExpect(jsonPath("$.data.list[2].dispatchType").value("1st CSE"))
                .andExpect(jsonPath("$.data.list[2].engineer1").value("김철수"));
    }

    @Test
    @DisplayName("조회: 배정표가 없는 날짜는 그 앞의 마지막 배정표를 보여 주고, 당일이 아니면 수정 불가")
    void listUsesLatestDate() throws Exception {
        given(cseListMapper.findTypeList("20990101")).willReturn(List.of());
        given(cseListMapper.findAll("20990101")).willReturn(List.of());
        given(cseListMapper.findLatestDate("20990101")).willReturn("20981231");
        given(cseListMapper.findTypeList("20981231")).willReturn(List.of(new CseDispatchType("20981231", "SG", "", "CT", "ROT", null)));
        given(cseListMapper.findAll("20981231")).willReturn(List.of(dispatch("20981231", "SG", "", "CT", "1001", "홍길동")));

        mockMvc.perform(get("/dispatch724/cse-list/list").param("date", "20990101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.date").value("20990101"))
                .andExpect(jsonPath("$.data.editable").value(false))
                .andExpect(jsonPath("$.data.list[0].engineer1").value("홍길동"));
    }

    @Test
    @DisplayName("조회: 날짜는 숫자만 남기고, 없거나 여덟 자리가 아니면 오늘(운영일)")
    void listDate() throws Exception {
        mockMvc.perform(get("/dispatch724/cse-list/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.date").value(today))
                .andExpect(jsonPath("$.data.list", hasSize(0)));

        mockMvc.perform(get("/dispatch724/cse-list/list").param("date", "2026-12-11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.date").value("20261211"));

        mockMvc.perform(get("/dispatch724/cse-list/list").param("date", "abc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.date").value(today));
    }

    // ---------------------------------------------------------------- 자동 채우기

    @Test
    @DisplayName("Rotation: 724 Standby Staff CSE 의 한글명 (Sub Region 없으면 '' 로 찾고, 한글명이 없는 사람은 빼고, 최대 8명)")
    void rotationCse() throws Exception {
        List<CseDispatch> people = new java.util.ArrayList<>();
        for (int i = 1; i <= 10; i++) people.add(hr((long) i, "P" + i, "Eng " + i, i == 2 ? null : "엔지니어" + i));
        given(cseListMapper.findRotationList("SG", "", "CT", "S")).willReturn(people);

        mockMvc.perform(post("/dispatch724/cse-list/rotation-cse").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"region\":\"SG\",\"subRegion\":\"\",\"modality\":\"CT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(8)))
                .andExpect(jsonPath("$.data[0]").value("엔지니어1"))
                .andExpect(jsonPath("$.data[1]").value("엔지니어3"))
                .andExpect(jsonPath("$.data[7]").value("엔지니어9"));

        mockMvc.perform(post("/dispatch724/cse-list/rotation-cse").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"region\":\"XX\",\"modality\":\"CT\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("INVALID_PARAM"));
    }

    @Test
    @DisplayName("Responsible CSE: 그 날짜의 724 당직 관리에서 순번이 가장 앞인 한 명 (없으면 빈 목록)")
    void responsibleCse() throws Exception {
        given(cseListMapper.findResponsibleList("20261211", "RW", "CT")).willReturn(List.of(hr(32L, "3002", "Duty One", "당직1"), hr(33L, "3003", "Duty Two", "당직2")));

        mockMvc.perform(post("/dispatch724/cse-list/responsible-cse").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"20261211\",\"region\":\"RW\",\"modality\":\"CT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", contains("당직1")));

        mockMvc.perform(post("/dispatch724/cse-list/responsible-cse").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"20261212\",\"region\":\"RW\",\"modality\":\"CT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));
    }

    // ---------------------------------------------------------------- 저장

    @Test
    @DisplayName("저장: 타입과 엔지니어를 목록 순서대로 넣고 빠진 것만 지운다. 응답은 배정한 사람들의 idx")
    void saveReplacesDispatch() throws Exception {
        mockMvc.perform(post("/dispatch724/cse-list/save").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"date":"%s","list":[
                                  {"region":"SG","subRegion":"","modality":"CT","dispatchType":"Rotation","engineer1":" 홍길동 ","engineer2":"","engineer3":"Chulsoo Kim","engineer4":"홍길동"},
                                  {"region":"RE","subRegion":"부산","modality":"MR","dispatchType":"1st CSE"},
                                  {"region":"","modality":""}]}""".formatted(today)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(true))
                .andExpect(jsonPath("$.data.idxList", contains(11, 12)));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<CseDispatchType>> types = ArgumentCaptor.forClass(List.class);
        verify(cseListMapper).deleteTypeExcept(eq(today), any());
        verify(cseListMapper).insertType(eq(today), types.capture());
        assertThat(types.getValue()).extracting(CseDispatchType::getRegion, CseDispatchType::getSubRegion, CseDispatchType::getMainModality, CseDispatchType::getDispatchType, CseDispatchType::getCreatedBy)
                .containsExactly(tuple("SG", "", "CT", "ROT", "2025000"), tuple("RE", "부산", "MR", "CSE", "2025000"));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<CseDispatch>> engineers = ArgumentCaptor.forClass(List.class);
        verify(cseListMapper).deleteExcept(eq(today), any());
        verify(cseListMapper).insert(eq(today), engineers.capture());
        assertThat(engineers.getValue()).extracting(CseDispatch::getPernr, CseDispatch::getKorName, CseDispatch::getCreatedBy)
                .containsExactly(tuple("1001", "홍길동", "2025000"), tuple("1002", "김철수", "2025000"));
    }

    // 저장 요청을 보내고, 400 CSE_LIST_INVALID 와 안내 문구를 확인한다
    private void expectInvalid(String rows, String text) throws Exception {
        mockMvc.perform(post("/dispatch724/cse-list/save").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"" + today + "\",\"list\":[" + rows + "]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.result").value(false))
                .andExpect(jsonPath("$.message").value("CSE_LIST_INVALID"))
                .andExpect(jsonPath("$.data").value(text));
    }

    @Test
    @DisplayName("저장: 잘못된 값이 있으면 첫 오류에서 멈추고 (BusinessException) 아무것도 저장하지 않는다")
    void saveStopsAtFirstError() throws Exception {
        given(cseListMapper.findHrListByName("없는사람")).willReturn(List.of());
        given(cseListMapper.findHrListByName("김민수")).willReturn(List.of(hr(21L, "2001", "Minsoo Kim", "김민수"), hr(22L, "2002", "Minsu Kim", "김민수")));
        given(cseListMapper.findHrListByName("사번없음")).willReturn(List.of(hr(23L, "", "No Pernr", "사번없음")));

        // 앞 행의 오류만 돌려준다 (뒤의 중복 행은 보지 않는다)
        expectInvalid("""
                {"region":"SG","modality":"CT","dispatchType":"Rotation","engineer1":"없는사람","engineer2":"김민수"},
                {"region":"SG","modality":"CT","dispatchType":"Rotation"}""", "등록되지 않은 사용자입니다. (없는사람)");
        expectInvalid("{\"region\":\"SG\",\"modality\":\"CT\",\"dispatchType\":\"Rotation\",\"engineer1\":\"김민수\"}", "동명이인이 존재합니다. (김민수)");
        expectInvalid("{\"region\":\"SG\",\"modality\":\"CT\",\"dispatchType\":\"Rotation\",\"engineer1\":\"사번없음\"}", "사번이 등록되지 않은 사용자입니다. (사번없음)");
        expectInvalid("""
                {"region":"SG","modality":"CT","dispatchType":"Rotation"},
                {"region":"SG","modality":"CT","dispatchType":"1st CSE"}""", "중복된 행이 있습니다. (SG / - / CT)");
        expectInvalid("{\"region\":\"XX\",\"modality\":\"CT\",\"dispatchType\":\"Rotation\"}", "존재하지 않는 Region 입니다. (XX)");
        expectInvalid("{\"region\":\"RE\",\"subRegion\":\"서울\",\"modality\":\"MR\",\"dispatchType\":\"Rotation\"}", "존재하지 않는 Sub Region 입니다. (서울)");
        expectInvalid("{\"region\":\"RW\",\"modality\":\"D&A\",\"dispatchType\":\"Rotation\"}", "존재하지 않는 Modality 입니다. (D&amp;A)");
        expectInvalid("{\"region\":\"RW\",\"modality\":\"CT\",\"dispatchType\":\"Other\"}", "DISPATCH 값이 올바르지 않습니다. (Other)");

        verify(cseListMapper, never()).deleteTypeExcept(anyString(), any());
        verify(cseListMapper, never()).insertType(anyString(), any());
        verify(cseListMapper, never()).insert(anyString(), any());
    }

    @Test
    @DisplayName("저장: 목록이 비면 \"저장할 데이터가 없습니다.\", 빈 행만 있으면 그 날짜의 배정표를 모두 지운다")
    void saveEmpty() throws Exception {
        mockMvc.perform(post("/dispatch724/cse-list/save").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"" + today + "\",\"list\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("CSE_LIST_INVALID"))
                .andExpect(jsonPath("$.data").value("저장할 데이터가 없습니다."));
        verify(cseListMapper, never()).deleteTypeExcept(anyString(), any());

        mockMvc.perform(post("/dispatch724/cse-list/save").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"" + today + "\",\"list\":[{\"region\":\"\",\"modality\":\"\"}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.idxList", hasSize(0)));
        verify(cseListMapper).deleteTypeExcept(today, List.of());
        verify(cseListMapper).deleteExcept(today, List.of());
        verify(cseListMapper, never()).insertType(anyString(), any());
        verify(cseListMapper, never()).insert(anyString(), any());
    }

    @Test
    @DisplayName("저장: 당일(운영일)이 아니면 400 CSE_LIST_NOT_EDITABLE_DATE")
    void saveRejectsOtherDate() throws Exception {
        mockMvc.perform(post("/dispatch724/cse-list/save").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"20990101\",\"list\":[{\"region\":\"SG\",\"modality\":\"CT\",\"dispatchType\":\"Rotation\"}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("CSE_LIST_NOT_EDITABLE_DATE"));

        verify(cseListMapper, never()).insertType(anyString(), any());
    }

    // ---------------------------------------------------------------- 스케줄러 복사

    @Test
    @DisplayName("배정표 복사: 오늘 배정표가 없으면 마지막 배정표(타입 + 엔지니어)를 system 으로 복사하고, 있으면 아무것도 하지 않는다")
    void copyLatest() {
        given(cseListMapper.countTypeByDate("20990102")).willReturn(0);
        given(cseListMapper.findLatestDate("20990102")).willReturn("20990101");
        given(cseListMapper.findAll("20990101")).willReturn(List.of(dispatch("20990101", "SG", "", "CT", "1001", "홍길동")));

        assertThat(cseListService.copyLatest("20990102")).isTrue();
        verify(cseListMapper).insertTypeCopy("20990101", "20990102");
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<CseDispatch>> engineers = ArgumentCaptor.forClass(List.class);
        verify(cseListMapper).insert(eq("20990102"), engineers.capture());
        assertThat(engineers.getValue()).extracting(CseDispatch::getPernr, CseDispatch::getCreatedBy).containsExactly(tuple("1001", "system"));

        given(cseListMapper.countTypeByDate("20990103")).willReturn(3);
        assertThat(cseListService.copyLatest("20990103")).isFalse();
        verify(cseListMapper, never()).insertTypeCopy(anyString(), eq("20990103"));
    }
}
