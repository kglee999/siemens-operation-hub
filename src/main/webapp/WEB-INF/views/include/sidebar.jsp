<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%-- 좌측 메뉴(menu_side). 1 Depth = collapse 토글, 2 Depth = child_menu. 하위 메뉴가 없으면 1 Depth 가 바로 링크.
     active 처리는 common.js 가 location.pathname 과 링크 href 를 비교해서 한다. --%>
<aside class="left_col">
    <div class="scroll-view">
        <div class="nav_title">
            <a href="<c:url value='/'/>" class="site_title"><img src="<c:url value='/assets/image/logo_color.png'/>" alt="Siemens Healthineers"></a>
        </div>

        <nav id="sidebar-menu">
            <ul class="side-menu">
                <li>
                    <a data-bs-toggle="collapse" href="#menu-schedule" role="button" aria-expanded="false" aria-controls="menu-schedule">
                        <i class="bi bi-calendar3"></i><span class="menu-label">Schedule</span>
                        <i class="bi bi-chevron-down chevron"></i>
                    </a>
                    <div class="collapse" id="menu-schedule">
                        <ul class="child_menu">
                            <li><a href="<c:url value='/schedule/my'/>">My Schedule</a></li>
                            <sec:authorize access="isAuthenticated() and principal.isAdvanced()"><li><a href="<c:url value='/schedule/team'/>">Team Schedule</a></li></sec:authorize>
                            <li><a href="<c:url value='/schedule/real-time'/>">Real-time Monitor</a></li>
                        </ul>
                    </div>
                </li>

                <li>
                    <a data-bs-toggle="collapse" href="#menu-52h" role="button" aria-expanded="false" aria-controls="menu-52h">
                        <i class="bi bi-clock-history"></i><span class="menu-label">52 Hours Tracker</span>
                        <i class="bi bi-chevron-down chevron"></i>
                    </a>
                    <div class="collapse" id="menu-52h">
                        <ul class="child_menu">
                            <li><a href="<c:url value='/work-hours/weekly'/>">CSE/Apps 업무현황</a></li>
                            <li><a href="<c:url value='/work-hours/daily'/>">CSE/Apps 일별현황</a></li>
                        </ul>
                    </div>
                </li>

                <li>
                    <a data-bs-toggle="collapse" href="#menu-sk" role="button" aria-expanded="false" aria-controls="menu-sk">
                        <i class="bi bi-key"></i><span class="menu-label">Service Key</span>
                        <i class="bi bi-chevron-down chevron"></i>
                    </a>
                    <div class="collapse" id="menu-sk">
                        <ul class="child_menu">
                            <li><a href="<c:url value='/service-key/request'/>">SK Request</a></li>
                            <sec:authorize access="isAuthenticated() and principal.isAdvanced()"><li><a href="<c:url value='/service-key/request-list'/>">SK Request List</a></li></sec:authorize>
                        </ul>
                    </div>
                </li>

                <li>
                    <a data-bs-toggle="collapse" href="#menu-ruh" role="button" aria-expanded="false" aria-controls="menu-ruh">
                        <i class="bi bi-activity"></i><span class="menu-label">RUH</span>
                        <i class="bi bi-chevron-down chevron"></i>
                    </a>
                    <div class="collapse" id="menu-ruh">
                        <ul class="child_menu">
                            <li><a href="<c:url value='/ruh/triggering'/>">RUH Triggering</a></li>
                            <sec:authorize access="isAuthenticated() and principal.isAdvanced()"><li><a href="<c:url value='/ruh/triggering-list'/>">RUH Triggering List</a></li></sec:authorize>
                        </ul>
                    </div>
                </li>

                <li>
                    <a data-bs-toggle="collapse" href="#menu-car" role="button" aria-expanded="false" aria-controls="menu-car">
                        <i class="bi bi-car-front"></i><span class="menu-label">Car Mileage</span>
                        <i class="bi bi-chevron-down chevron"></i>
                    </a>
                    <div class="collapse" id="menu-car">
                        <ul class="child_menu">
                            <li><a href="<c:url value='/service-car/record'/>">운행기록부</a></li>
                            <sec:authorize access="isAuthenticated() and principal.isCarAdmin()"><li><a href="<c:url value='/service-car/manage'/>">차량관리</a></li></sec:authorize>
                            <sec:authorize access="isAuthenticated() and principal.isCarAdmin()"><li><a href="<c:url value='/service-car/stats'/>">운행기록통계</a></li></sec:authorize>
                        </ul>
                    </div>
                </li>

                <li>
                    <a data-bs-toggle="collapse" href="#menu-dispatch" role="button" aria-expanded="false" aria-controls="menu-dispatch">
                        <i class="bi bi-person-check"></i><span class="menu-label">CSE Dispatch</span>
                        <i class="bi bi-chevron-down chevron"></i>
                    </a>
                    <div class="collapse" id="menu-dispatch">
                        <ul class="child_menu">
                            <li><a href="<c:url value='/dispatch/cse'/>">Available CSE Search</a></li>
                            <li><a href="<c:url value='/dispatch/history'/>">Dispatch History</a></li>
                        </ul>
                    </div>
                </li>

                <li>
                    <a data-bs-toggle="collapse" href="#menu-724" role="button" aria-expanded="false" aria-controls="menu-724">
                        <i class="si-noti"></i><span class="menu-label">724 CSE Dispatch</span>
                        <i class="bi bi-chevron-down chevron"></i>
                    </a>
                    <div class="collapse" id="menu-724">
                        <ul class="child_menu">
                            <li><a href="<c:url value='/dispatch724/cse-list'/>">724 CSE List</a></li>
                            <sec:authorize access="isAuthenticated() and principal.canManageDuty('CT', 'SG')"><li><a href="<c:url value='/dispatch724/duty/ct/sg'/>">724 당직관리(CT-SG)</a></li></sec:authorize>
                            <sec:authorize access="isAuthenticated() and principal.canManageDuty('CT', 'RW')"><li><a href="<c:url value='/dispatch724/duty/ct/rw'/>">724 당직관리(CT-RW)</a></li></sec:authorize>
                            <li><a href="<c:url value='/dispatch724/cse'/>">724 CSE Dispatch</a></li>
                            <li><a href="<c:url value='/dispatch724/history'/>">724 CSE Dispatch History</a></li>
                        </ul>
                    </div>
                </li>

                <%-- Main DB: Snowflake 에서 받은 장비 정보 (siemens_main_db_cfrm) 조회, MainDbController --%>
                <li>
                    <a href="<c:url value='/snowflake/mainDb'/>">
                        <i class="bi bi-database"></i><span class="menu-label">Main DB</span>
                    </a>
                </li>

                <li>
                    <a href="#" id="btn-my-account">
                        <i class="bi bi-person-circle"></i><span class="menu-label">My Account</span>
                    </a>
                </li>

                <li>
                    <a href="<c:url value='/admin/skill-dashboard'/>">
                        <i class="bi bi-ui-checks"></i><span class="menu-label">Skill Dashboard</span>
                    </a>
                </li>

                <li>
                    <a data-bs-toggle="collapse" href="#menu-adm" role="button" aria-expanded="false" aria-controls="menu-adm">
                        <i class="si-admin"></i><span class="menu-label">Admin</span>
                        <i class="bi bi-chevron-down chevron"></i>
                    </a>
                    <div class="collapse" id="menu-adm">
                        <ul class="child_menu">
                            <sec:authorize access="isAuthenticated() and principal.isAdvanced()"><li><a href="<c:url value='/admin/hr-table'/>">HR Table</a></li></sec:authorize>
                            <li><a href="<c:url value='/admin/pmts'/>">PM/TS 그룹 관리</a></li>
                        </ul>
                    </div>
                </li>
            </ul>
        </nav>

        <%-- 메뉴 맨 아래: 개인정보 처리방침 / Terms of Use (CS Webtool 과 같은 주소, 새 창으로 연다) --%>
        <div class="navbar_footer">
            <a href="https://www.siemens-healthineers.com/kr/siemens-website-privacy-policy/customer-visits" class="link-util" target="_blank" rel="noopener">개인정보 처리방침</a>
            <a href="https://www.siemens-healthineers.com/kr/terms-of-use" class="link-util" target="_blank" rel="noopener">Terms of Use</a>
        </div>
    </div>
</aside>
