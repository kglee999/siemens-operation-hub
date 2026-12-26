package com.operation.hub.domain.dispatch724;

import static org.mockito.Mockito.times;
import static org.mockito.ArgumentMatchers.eq;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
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
import com.operation.hub.domain.dispatch724.mapper.Dispatch724HistoryMapper;
import com.operation.hub.model.DispatchHistory;
import com.operation.hub.model.excel.DispatchHistoryExcelDownload;
import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.model.search.DispatchHistoryCondition;
import com.operation.hub.util.DateUtil;

// 724 CSE Dispatch History (Dispatch724HistoryController): 검색, 엑셀, 수정을 화면과 같은 요청으로 확인한다.
// DB 없이 돌도록 매퍼를 가짜로 바꾸고, 수정은 매퍼에 넘어간 값으로 확인한다. SQL 은 Dispatch724DbTest
@SpringBootTest
@AutoConfigureMockMvc
@WithUserDetails(value = "2025000", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
@DisplayName("724 CSE Dispatch History")
class Dispatch724HistoryControllerTest {

    private static final String URL = "/dispatch724/history";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private Dispatch724HistoryMapper dispatch724HistoryMapper;

    @MockitoBean
    private LoginMapper loginMapper;

    @BeforeEach
    void setUp() {
        given(loginMapper.findByPernr("2025000")).willReturn(user("2025000", "ADM"));
        given(loginMapper.findByPernr("2025001")).willReturn(user("2025001", "BAS"));
        given(loginMapper.findByPernr("2025002")).willReturn(user("2025002", "ADV"));
        given(dispatch724HistoryMapper.update(any())).willReturn(1);
    }

    private static LoginVO user(String pernr, String accessLevel) {
        LoginVO user = new LoginVO();
        user.setPernr(pernr);
        user.setAccessLevel(accessLevel);
        return user;
    }

    private static DispatchHistory history(String dispatch, String reason) {
        DispatchHistory h = new DispatchHistory();
        h.setIdx(7L);
        h.setDate("20261201");
        h.setServiceNoti("111");
        h.setDispatch(dispatch);
        h.setReason(reason);
        return h;
    }

    private ResultActions update(String noti, String dispatch, String reason, String remark) throws Exception {
        return mockMvc.perform(post(URL + "/update").with(csrf()).header("x-ajax-call", "true").contentType(MediaType.APPLICATION_JSON).content("""
                {"idx":7,"serviceNoti":"%s","cseName":"홍길동","pernr":"P1","dispatch":"%s","reason":"%s","remark":"%s"}""".formatted(noti, dispatch, reason, remark)));
    }

    private DispatchHistory updated() {
        ArgumentCaptor<DispatchHistory> captor = ArgumentCaptor.forClass(DispatchHistory.class);
        verify(dispatch724HistoryMapper).update(captor.capture());
        return captor.getValue();
    }

    // ---------------------------------------------------------------- 권한

    @Test
    @WithAnonymousUser
    @DisplayName("권한: 로그인하지 않으면 로그인 화면으로")
    void pageNeedsLogin() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isFound()).andExpect(redirectedUrl("/user/login"));
    }

    @Test
    @WithUserDetails(value = "2025001", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("권한: Basic 은 검색과 엑셀까지, 수정은 403")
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
        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(view().name("dispatch724/history"));
        mockMvc.perform(get(URL + "/list")).andExpect(status().isOk());
        mockMvc.perform(get(URL + "/excel")).andExpect(status().isOk());

        update("111", "완료", "", "").andExpect(status().isForbidden());
        verify(dispatch724HistoryMapper, never()).findByIdx(anyLong());
        verify(dispatch724HistoryMapper, never()).update(any());
    }

    // ---------------------------------------------------------------- 조회

    @Test
    @DisplayName("목록: 기간은 yyyyMMdd 로 바꾸고, 저장된 글자는 원래 글자로 돌려준다")
    void list() throws Exception {
        DispatchHistory row = history("완료", null);
        row.setRemark("A &amp; B");
        row.setCreatedAt(LocalDateTime.of(2026, 12, 1, 9, 0));
        given(dispatch724HistoryMapper.findAll(any())).willReturn(List.of(row));
        given(dispatch724HistoryMapper.countAll(any())).willReturn(120);

        mockMvc.perform(get(URL + "/list").param("firstDate", "2026-12-01").param("lastDate", "2026-12-15").param("bl", "CT").param("funcLoc", "A&B").param("offset", "100").param("limit", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].remark").value("A & B"))
                .andExpect(jsonPath("$.data.list[0].createdAt").value("2026-12-01 09:00:00"))
                .andExpect(jsonPath("$.data.totalCount").value(120));

        ArgumentCaptor<DispatchHistoryCondition> search = ArgumentCaptor.forClass(DispatchHistoryCondition.class);
        verify(dispatch724HistoryMapper).findAll(search.capture());
        assertThat(search.getValue().getFirstDate()).isEqualTo("20261201");
        assertThat(search.getValue().getLastDate()).isEqualTo("20261215");
        assertThat(search.getValue().getFuncLoc()).isEqualTo("A&B");
        assertThat(search.getValue().getBlSearch()).isNotNull();
        assertThat(search.getValue().getOffset()).isEqualTo(100);
    }

    @Test
    @DisplayName("목록: 기간이 없거나 날짜가 아니면 이번 달")
    void listDefaultPeriod() throws Exception {
        mockMvc.perform(get(URL + "/list").param("firstDate", "").param("lastDate", "abc")).andExpect(status().isOk());

        ArgumentCaptor<DispatchHistoryCondition> search = ArgumentCaptor.forClass(DispatchHistoryCondition.class);
        verify(dispatch724HistoryMapper).findAll(search.capture());
        LocalDate now = LocalDate.now();
        assertThat(search.getValue().getFirstDate()).isEqualTo(DateUtil.toYmd(now.withDayOfMonth(1)));
        assertThat(search.getValue().getLastDate()).isEqualTo(DateUtil.toYmd(now.withDayOfMonth(now.lengthOfMonth())));
    }

    @Test
    @DisplayName("엑셀: 화면과 같은 18개 열")
    void excel() throws Exception {
        DispatchHistoryExcelDownload row = new DispatchHistoryExcelDownload();
        row.setDate("2026-12-01");
        row.setSeq(2);
        row.setUpdatedByNm("홍길동");
        given(dispatch724HistoryMapper.findExcelList(any())).willReturn(List.of(row));

        byte[] file = mockMvc.perform(get(URL + "/excel")).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(file))) {
            Row header = workbook.getSheetAt(0).getRow(2);
            Row body = workbook.getSheetAt(0).getRow(3);
            assertThat((int) header.getLastCellNum()).isEqualTo(18);
            assertThat(header.getCell(0).getStringCellValue()).isEqualTo("Dispatch Date");
            assertThat(body.getCell(7).getNumericCellValue()).isEqualTo(2);
            assertThat(body.getCell(17).getStringCellValue()).isEqualTo("홍길동");
        }
    }

    // ---------------------------------------------------------------- 수정

    @Test
    @DisplayName("수정: Noti 가 그대로면 그 행만 바꾸고, 쓰지 않는 불가사유는 비운다")
    void updateRow() throws Exception {
        given(dispatch724HistoryMapper.findByIdx(7L)).willReturn(history("불가", "Leave"));

        update("111", "완료", "Leave", "방문").andExpect(status().isOk()).andExpect(jsonPath("$.data.idx").value(7));

        assertThat(updated().getReason()).isNull();
        assertThat(updated().getRemark()).isEqualTo("방문");
        assertThat(updated().getUpdatedBy()).isEqualTo("2025000");
        verify(dispatch724HistoryMapper, never()).updateNotiByNoti(any(), any(), anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("수정: Noti 를 바꾸면 앞뒤 하루의 같은 Noti 이력도 바꾼다")
    void updateNoti() throws Exception {
        DispatchHistory before = history("완료", null);
        given(dispatch724HistoryMapper.findByIdx(7L)).willReturn(before);

        update("222", "완료", "", "").andExpect(status().isOk());

        verify(dispatch724HistoryMapper).updateNotiByNoti(before, "222", "20261130", "20261202", "2025000");
    }

    @Test
    @DisplayName("수정: 지금 목록에 없는 예전 불가사유는 그대로 둘 수 있다")
    void updateKeepsOldReason() throws Exception {
        given(dispatch724HistoryMapper.findByIdx(7L)).willReturn(history("불가", "예전 사유"));

        update("111", "불가", "예전 사유", "").andExpect(status().isOk());
        assertThat(updated().getReason()).isEqualTo("예전 사유");
    }

    @Test
    @DisplayName("수정: 없는 이력, 잘못된 값은 400 이고 저장하지 않는다. Escalation 값은 Manager 이력에만")
    void updateRejectsInvalid() throws Exception {
        update("111", "완료", "", "").andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("DATA_NOT_FOUND"));

        given(dispatch724HistoryMapper.findByIdx(7L)).willReturn(history("완료", null));
        update("11a", "완료", "", "").andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("INVALID_PARAM"));
        update("111", "", "", "").andExpect(status().isBadRequest());
        update("111", "불가", "없는 사유", "").andExpect(status().isBadRequest());
        update("111", "Escalation 완료", "", "").andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("DISPATCH_INVALID"));
        verify(dispatch724HistoryMapper, never()).update(any());

        given(dispatch724HistoryMapper.findByIdx(7L)).willReturn(history("Escalation 불가", null));
        update("111", "Escalation 완료", "", "").andExpect(status().isOk());
    }

    // ---------------------------------------------------------------- 경계

    @Test
    @DisplayName("수정: Remark 는 완료, Escalation 불가, 불가 + 기타 일 때만 남는다")
    void updateRemarkRule() throws Exception {
        given(dispatch724HistoryMapper.findByIdx(7L)).willReturn(history("Escalation 불가", null));

        update("111", "완료", "", "a").andExpect(status().isOk());
        update("111", "불가", "기타", "b").andExpect(status().isOk());
        update("111", "불가", "Leave", "c").andExpect(status().isOk());
        update("111", "Escalation 완료", "", "d").andExpect(status().isOk());
        update("111", "Escalation 불가", "", "e").andExpect(status().isOk());

        ArgumentCaptor<DispatchHistory> captor = ArgumentCaptor.forClass(DispatchHistory.class);
        verify(dispatch724HistoryMapper, times(5)).update(captor.capture());
        assertThat(captor.getAllValues()).extracting(DispatchHistory::getRemark).containsExactly("a", "b", null, null, "e");
    }

    @Test
    @DisplayName("수정: Noti 를 비우면 null 로 저장하고 같은 묶음도 비운다. 원래 Noti 가 없던 이력은 다른 이력을 바꾸지 않는다")
    void updateEmptyNoti() throws Exception {
        DispatchHistory before = history("완료", null);
        given(dispatch724HistoryMapper.findByIdx(7L)).willReturn(before);
        update("", "완료", "", "").andExpect(status().isOk());
        assertThat(updated().getServiceNoti()).isNull();
        verify(dispatch724HistoryMapper).updateNotiByNoti(before, null, "20261130", "20261202", "2025000");

        DispatchHistory empty = history("완료", null);
        empty.setServiceNoti(null);
        given(dispatch724HistoryMapper.findByIdx(7L)).willReturn(empty);
        update("333", "완료", "", "").andExpect(status().isOk());
        verify(dispatch724HistoryMapper, never()).updateNotiByNoti(any(), eq("333"), anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("수정: idx 는 필수")
    void updateNeedsIdx() throws Exception {
        mockMvc.perform(post(URL + "/update").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"dispatch\":\"완료\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("INVALID_PARAM"));
        verify(dispatch724HistoryMapper, never()).update(any());
    }

    @Test
    @DisplayName("목록: 한 페이지 건수가 1000 을 넘으면 400")
    void listRejectsBadLimit() throws Exception {
        mockMvc.perform(get(URL + "/list").param("limit", "5000")).andExpect(status().isBadRequest());
        verify(dispatch724HistoryMapper, never()).findAll(any());
    }
}
