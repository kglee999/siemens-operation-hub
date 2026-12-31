package com.operation.hub.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import com.operation.hub.domain.admin.mapper.HrTableMapper;
import com.operation.hub.domain.admin.mapper.PmtsMapper;
import com.operation.hub.domain.dispatch724.mapper.CseListMapper;
import com.operation.hub.domain.dispatch724.mapper.Dispatch724CseMapper;
import com.operation.hub.domain.dispatch724.mapper.Dispatch724HistoryMapper;
import com.operation.hub.domain.dispatch724.mapper.DutyMapper;
import com.operation.hub.domain.schedule.mapper.RealTimeMapper;
import com.operation.hub.domain.schedule.mapper.NotificationMapper;
import com.operation.hub.domain.schedule.mapper.ScheduleMapper;
import com.operation.hub.domain.serviceCar.mapper.ServiceCarManageMapper;
import com.operation.hub.domain.serviceCar.mapper.ServiceCarRecordMapper;
import com.operation.hub.domain.serviceCar.mapper.ServiceCarStatsMapper;
import com.operation.hub.domain.snowflake.mapper.EquipmentMapper;
import com.operation.hub.domain.workHours.mapper.WorkHoursDailyMapper;
import com.operation.hub.domain.workHours.mapper.WorkHoursWeeklyMapper;
import com.operation.hub.common.mapper.CodeMapper;
import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.util.DateUtil;

// 메뉴별 권한표: 구현된 모든 메뉴를 권한(Basic / Advanced / Admin / 운행기록부 관리자)마다 열어 보고 저장해 본다.
// 메뉴의 권한을 바꾸면 이 표도 바꾼다. 저장 내용은 각 화면의 테스트가 확인한다
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("메뉴별 권한")
class MenuPermissionTest {

    @Autowired private MockMvc mockMvc;
    @Autowired @Qualifier("requestMappingHandlerMapping") private RequestMappingHandlerMapping handlerMapping;

    // DB 없이 돌도록 매퍼를 가짜로 바꾼다
    @MockitoBean private HrTableMapper hrTableMapper;
    @MockitoBean private PmtsMapper pmtsMapper;
    @MockitoBean private CseListMapper cseListMapper;
    @MockitoBean private Dispatch724CseMapper dispatch724CseMapper;
    @MockitoBean private Dispatch724HistoryMapper dispatch724HistoryMapper;
    @MockitoBean private DutyMapper dutyMapper;
    @MockitoBean private RealTimeMapper realTimeMapper;
    @MockitoBean private ScheduleMapper scheduleMapper;
    @MockitoBean private NotificationMapper notificationMapper;
    @MockitoBean private ServiceCarManageMapper serviceCarManageMapper;
    @MockitoBean private ServiceCarRecordMapper serviceCarRecordMapper;
    @MockitoBean private ServiceCarStatsMapper serviceCarStatsMapper;
    @MockitoBean private EquipmentMapper equipmentMapper;
    @MockitoBean private WorkHoursDailyMapper workHoursDailyMapper;
    @MockitoBean private WorkHoursWeeklyMapper workHoursWeeklyMapper;
    @MockitoBean private CodeMapper codeMapper;

    // SG-CT 소속 사용자. CAR: 운행기록부 관리자인 Basic
    private static LoginVO loginUser(String role) {
        LoginVO u = new LoginVO();
        u.setIdx(1L);
        u.setPernr("P-" + role);
        u.setTeam("CSE");
        u.setRegion("SG");
        u.setMainModality("CT");
        u.setAccessLevel("CAR".equals(role) ? "BAS" : role);
        u.setCarAdminYn("CAR".equals(role) ? 1 : 0);
        return u;
    }

    private static final String[] ROLES = {"BAS", "ADV", "ADM", "CAR"};

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            // URL                               BAS    ADV    ADM    CAR
            "/schedule/my,                       true,  true,  true,  true",
            "/schedule/real-time,                true,  true,  true,  true",
            "/schedule/real-time/popup?pernrList=P1, true, true, true, true",
            "/schedule/team,                      false, true,  true,  false",
            "/schedule/team/list,                 false, true,  true,  false",
            "/service-key/request,                true,  true,  true,  true",
            "/service-key/request/list,           true,  true,  true,  true",
            "/service-key/request-list,           false, true,  true,  false",
            "/service-key/request-list/list,      false, true,  true,  false",
            "/ruh/triggering,                     true,  true,  true,  true",
            "/ruh/triggering-list,                false, true,  true,  false",
            "/ruh/triggering-list/list,           false, true,  true,  false",
            "/dispatch/cse,                       true,  true,  true,  true",
            "/dispatch/cse/list,                  true,  true,  true,  true",
            "/dispatch/history,                   true,  true,  true,  true",
            "/dispatch/history/list,              true,  true,  true,  true",
            "/admin/skill-dashboard,              true,  true,  true,  true",
            "/admin/skill-dashboard/list,         true,  true,  true,  true",
            "/work-hours/weekly,                 true,  true,  true,  true",
            "/work-hours/weekly/list,            true,  true,  true,  true",
            "/work-hours/weekly/excel,           true,  true,  true,  true",
            "/work-hours/daily,                   true,  true,  true,  true",
            "/work-hours/daily/list,              true,  true,  true,  true",
            "/work-hours/daily/excel,             true,  true,  true,  true",
            "/service-car/record,                true,  true,  true,  true",
            "/service-car/manage,                false, false, false, true",
            "/service-car/manage/list,           false, false, false, true",
            "/service-car/manage/excel,          false, false, false, true",
            "/service-car/stats,                 false, false, false, true",
            "/service-car/stats/list,            false, false, false, true",
            "/service-car/stats/excel,           false, false, false, true",
            "/dispatch724/cse-list,              true,  true,  true,  true",
            "/dispatch724/duty/ct/sg,            true,  true,  true,  true",
            "/dispatch724/duty/ct/rw,            false, true,  true,  false",
            "/dispatch724/cse,                   true,  true,  true,  true",
            "/dispatch724/cse/equipment?serialNo=1, true, true, true, true",
            "/dispatch724/cse/noti-check?serviceNoti=1, false, false, true, false",
            "/dispatch724/history,               true,  true,  true,  true",
            "/dispatch724/history/list,          true,  true,  true,  true",
            "/dispatch724/history/excel,         true,  true,  true,  true",
            "/snowflake/mainDb,                  true,  true,  true,  true",
            "/snowflake/mainDb/list,             true,  true,  true,  true",
            "/schedule/notification/list?equipmentNo=1, true, true, true, true",
            "/snowflake/mainDb/search?searchType=SERIAL_NO&searchKey=1, true, true, true, true",
            "/admin/hr-table,                    false, true,  true,  false",
            "/admin/hr-table/list,               false, true,  true,  false",
            "/admin/hr-table/excel,              false, true,  true,  false",
            "/admin/pmts,                        true,  true,  true,  true",
            "/admin/pmts/list?year=2026,         true,  true,  true,  true"
    })
    @DisplayName("조회")
    void view(String url, boolean bas, boolean adv, boolean adm, boolean car) throws Exception {
        boolean[] allowed = {bas, adv, adm, car};
        for (int i = 0; i < ROLES.length; i++) {
            int status = mockMvc.perform(get(url).with(user(loginUser(ROLES[i])))).andReturn().getResponse().getStatus();
            assertThat(status).as(ROLES[i] + " " + url).isEqualTo(allowed[i] ? 200 : 403);
        }
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', value = {
            "/admin/hr-table/delete      | {}                      | false | false | true | false",
            "/dispatch724/cse-list/save  | {'date':'TODAY','list':[]} | false | false | true | false",
            "/dispatch724/cse/save       | {'equipmentNo':'E','date':'TODAY','serviceNoti':'1','list':[{'pernr':'P1','dispatch':'완료'}]} | false | false | true | false",
            "/dispatch724/history/update | {'idx':1,'dispatch':'완료'} | false | false | true | false",
            "/admin/pmts/save            | {'year':'2026','list':[]} | true  | true  | true | true"
    }, quoteCharacter = '`')
    @DisplayName("저장: 권한이 없으면 403, 있으면 권한 외의 이유로만 거절된다")
    void save(String url, String body, boolean bas, boolean adv, boolean adm, boolean car) throws Exception {
        String json = body.replace('\'', '"').replace("TODAY", DateUtil.operationDay());
        boolean[] allowed = {bas, adv, adm, car};
        for (int i = 0; i < ROLES.length; i++) {
            int status = mockMvc.perform(post(url).with(user(loginUser(ROLES[i]))).with(csrf()).header("x-ajax-call", "true")
                    .contentType(MediaType.APPLICATION_JSON).content(json)).andReturn().getResponse().getStatus();
            if (allowed[i]) assertThat(status).as(ROLES[i] + " " + url).isIn(200, 400);
            else assertThat(status).as(ROLES[i] + " " + url).isEqualTo(403);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"/schedule/my", "/schedule/real-time", "/schedule/real-time/popup?pernrList=P1", "/work-hours/weekly", "/work-hours/daily", "/service-car/record", "/service-car/manage",
            "/service-car/stats", "/dispatch724/cse-list", "/dispatch724/duty/ct/sg", "/dispatch724/cse", "/dispatch724/history",
            "/snowflake/mainDb", "/admin/hr-table", "/admin/pmts",
            "/schedule/team", "/service-key/request", "/service-key/request-list", "/ruh/triggering",
            "/ruh/triggering-list", "/dispatch/cse", "/dispatch/history", "/admin/skill-dashboard"})
    @DisplayName("로그인하지 않으면 로그인 화면으로")
    void needsLogin(String url) throws Exception {
        mockMvc.perform(get(url)).andExpect(status().isFound()).andExpect(redirectedUrl("/user/login"));
    }

    @Test
    @DisplayName("@PreAuthorize 가 없는 POST 는 Basic 에게 열어 둔 것뿐이다 (새 저장 기능에 권한을 빠뜨리면 실패한다)")
    void postWithoutPermission() {
        Set<String> open = new TreeSet<>();
        handlerMapping.getHandlerMethods().forEach((info, method) -> {
            if (!method.getBeanType().getPackageName().startsWith("com.operation.hub.domain")) return;
            if (!info.getMethodsCondition().getMethods().contains(RequestMethod.POST)) return;
            if (!method.hasMethodAnnotation(PreAuthorize.class)) open.addAll(info.getPatternValues());
        });
        assertThat(open).containsExactlyInAnyOrder(
                "/admin/pmts/save", "/admin/pmts/excel-upload",
                // 당직은 본인 Region / Modality 인지 DutyService 가 행마다 확인한다
                "/dispatch724/duty/save", "/dispatch724/duty/excel-upload",
                // 이름 채우기 (조회)
                "/dispatch724/cse-list/rotation-cse", "/dispatch724/cse-list/responsible-cse",
                // 본인의 배정인지 ServiceCarRecordService 가 확인한다
                "/service-car/record/save", "/service-car/record/excel-upload",
                // 담당자를 로그인 사용자로 ScheduleService 가 채운다
                "/schedule/my/insert", "/schedule/my/update", "/schedule/my/delete");
    }
}
