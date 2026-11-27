<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- CS Webtool operation/hrData/list.jsp 퍼블. 검색/목록/등록은 동작하지 않는 정적 화면. --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <title>HR Table | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col operation-page" role="main">
    <div class="page-title">
        <h3>HR Table</h3>
    </div>

    <form id="searchForm" method="get" action="<c:url value='/sample/adm/hr-table'/>">
        <input type="hidden" name="pageNo" value="1">
        <div class="x_panel">
            <div class="x_content">
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="pernr">사번</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="pernr" name="pernr" placeholder="사번 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="gid">GID</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="gid" name="gid" placeholder="GID 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="kor_name">이름</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="kor_name" name="kor_name" placeholder="한글 이름 입력"></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="team">Team</label></div><div class="siemens-fg-field"><select class="form-select" id="team" name="team"><option value="">전체</option><option>APP</option><option>CCC</option><option>CSE</option><option>Others</option></select></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="region">Region</label></div><div class="siemens-fg-field"><select class="form-select" id="region" name="region"><option value="">전체</option><option>RE</option><option>RW</option><option>SG</option></select></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="main_modality_nm">Main Modality</label></div><div class="siemens-fg-field"><select class="form-select" id="main_modality_nm" name="main_modality_nm"><option value="">전체</option><option>ATAX</option><option>CT</option><option>MI</option><option>MR</option></select></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="mobile">Mobile</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="mobile" name="mobile" placeholder="연락처 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="email">Email</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="email" name="email" placeholder="이메일 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="manager_nm">Manager</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="manager_nm" name="manager_nm" placeholder="매니저 이름 입력"></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label>Company</label></div><div class="siemens-fg-field"><div class="siemens-radio"><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="company" id="company0" value="" checked><label class="form-check-label" for="company0">All</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="company" id="company1" value="SHS"><label class="form-check-label" for="company1">Siemens</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="company" id="company2" value="PTN"><label class="form-check-label" for="company2">Partner</label></div></div></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label>Role</label></div><div class="siemens-fg-field"><div class="siemens-radio"><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="role" id="role0" value="" checked><label class="form-check-label" for="role0">All</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="role" id="role1" value="STF"><label class="form-check-label" for="role1">Staff</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="role" id="role2" value="MGR"><label class="form-check-label" for="role2">Manager</label></div></div></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label>Access Level</label></div><div class="siemens-fg-field"><div class="siemens-radio"><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="access_level" id="access_level0" value="" checked><label class="form-check-label" for="access_level0">All</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="access_level" id="access_level1" value="BAS"><label class="form-check-label" for="access_level1">Basic</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="access_level" id="access_level2" value="ADV"><label class="form-check-label" for="access_level2">Advanced</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="access_level" id="access_level3" value="ADM"><label class="form-check-label" for="access_level3">Admin</label></div></div></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label>Standby</label></div><div class="siemens-fg-field"><div class="siemens-radio"><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="standby_yn" id="standby_yn0" value="" checked><label class="form-check-label" for="standby_yn0">All</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="standby_yn" id="standby_yn1" value="1"><label class="form-check-label" for="standby_yn1">ON</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="standby_yn" id="standby_yn2" value="0"><label class="form-check-label" for="standby_yn2">OFF</label></div></div></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label>Status</label></div><div class="siemens-fg-field"><div class="siemens-radio"><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="status" id="status0" value="" checked><label class="form-check-label" for="status0">All</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="status" id="status1" value="1"><label class="form-check-label" for="status1">On</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="status" id="status2" value="0"><label class="form-check-label" for="status2">Hold</label></div></div></div></div></div>
                </div>
            </div>
            <div class="x_content">
                <div class="btn-row center">
                    <button class="btn btn-success" type="submit">검색하기</button>
                    <button class="btn btn-success" type="button">엑셀받기</button>
                    <button class="btn btn-dark" type="reset">초기화</button>
                </div>
            </div>
        </div>
    </form>

    <div class="btn-row end mb-1">
        <button class="btn btn-success" type="button" data-bs-toggle="modal" data-bs-target="#hrModal">추가하기</button>
    </div>
    <div class="x_panel">
        <div class="x_content">
            <div class="table-responsive">
                <table class="table table-striped jambo_table text-nowrap" id="hrDataList"></table>
            </div>
        </div>
    </div>

    <jsp:include page="/WEB-INF/views/sample/adm/_hr-table-modal.jsp"/>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
<script>
    (function () {
        'use strict';

        var esc = siemens.util.escapeHtml;

        siemens.dataTable('#hrDataList', {
            url: '/sample/data/hr-table',
            form: '#searchForm',
            columns: [
                // 사번을 누르면 수정 팝업
                ['pernr', '사번', { render: function (v) { return '<a href="#" data-bs-toggle="modal" data-bs-target="#hrModal">' + esc(v) + '</a>'; } }],
                ['gid', 'GID'],
                ['nameEn', '이름(영문)'],
                ['nameKo', '이름(한글)'],
                ['company', 'Company'],
                ['team', 'Team'],
                ['region', 'Region'],
                ['subRegion', 'Sub Region'],
                ['modality', 'Main Modality'],
                ['subModality', 'Sub Modality'],
                ['role', 'Role'],
                ['mobile', 'Mobile'],
                ['email', 'Email', { className: 'a-left' }],
                ['manager', 'Manager'],
                ['accessLevel', 'Access Level'],
                ['standby', 'Standby'],
                ['standbyOff', 'Standby Off'],
                ['status', 'Status']
            ]
        });
    })();
</script>
</body>
</html>
