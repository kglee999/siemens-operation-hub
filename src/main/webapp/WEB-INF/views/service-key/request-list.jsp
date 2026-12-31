<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%-- SK Request List (서비스키 요청 관리). 목록은 임시 데이터이고 저장은 아직 구현하지 않았다.
     - Advanced / Admin 만 열람. SK Request 에서 요청된 건이 모두 넘어온다 (월 단위 조회, 최대 5년 보관).
     - 메인 필터: Team, Company, Functional Location, Serial No, 발행여부. 나머지 열은 열 제목의 ▼ 필터.
     - Admin 만 발행여부를 바꿀 수 있고(그 외 항목은 수정 불가), 바꾼 값은 SK Request 에도 반영된다.
     - SK Request 보다 Service by / Application by / Warr End Date / Maint End Date 가 더 보인다. --%>
<sec:authorize access="principal.isAdmin()" var="editable"/>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/egn-schedule.css'/>">
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/request.css'/>">
    <title>SK Request List | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <div class="page-title">
        <h3>SK Request List</h3>
    </div>

    <%-- 위: 조회 월 (바꾸면 바로 조회). 아래: 검색 조건 (다른 메뉴와 같은 구성, 검색하기를 눌러 조회) --%>
    <form id="search-form" novalidate>
        <div class="x_panel">
            <div class="x_content">
                <div class="ts-date-nav" id="dateNav">
                    <button type="button" class="ts-date-btn" data-nav="prev" aria-label="이전 달"><i class="bi bi-caret-left-fill"></i></button>
                    <label class="ts-date" for="baseMonth">
                        <span id="baseMonthText">2026년 4월</span>
                        <input type="month" id="baseMonth" value="2026-04" aria-label="조회 월">
                    </label>
                    <button type="button" class="ts-date-btn" data-nav="next" aria-label="다음 달"><i class="bi bi-caret-right-fill"></i></button>
                </div>
            </div>
            <div class="x_content">
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-team">Team</label></div><div class="siemens-fg-field">
                        <select class="form-select" id="search-team" name="team">
                            <option value="">전체</option>
                            <option>CSE</option>
                            <option>APP</option>
                            <option>RSC</option>
                            <option>Partner</option>
                            <option>KMR</option>
                            <option>DAEHO</option>
                        </select>
                    </div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-company">Company</label></div><div class="siemens-fg-field">
                        <select class="form-select" id="search-company" name="company">
                            <option value="">전체</option>
                            <option>SHL</option>
                            <option>DONGBO</option>
                            <option>KMR</option>
                            <option>DAEHO</option>
                        </select>
                    </div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-fl">FL</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-fl" name="fl" placeholder="FL 입력" maxlength="10"></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-sn">Serial No</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-sn" name="sn" placeholder="Serial No 입력" maxlength="10"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-status">발행여부</label></div><div class="siemens-fg-field">
                        <select class="form-select" id="search-status" name="status">
                            <option value="">전체</option>
                            <option>발행 전</option>
                            <option>확인 중</option>
                            <option>발행완료</option>
                            <option>승인불가</option>
                        </select>
                    </div></div></div>
                </div>
            </div>
            <div class="x_content">
                <div class="btn-row center">
                    <button class="btn btn-success" type="submit">검색하기</button>
                    <button class="btn btn-success" type="button" id="btnExcel">엑셀 다운로드</button>
                    <button class="btn btn-dark" type="button" id="btn-reset">초기화</button>
                </div>
            </div>
        </div>
    </form>

    <div class="btn-row end ts-list-bar">
        <span class="ts-count">총 <strong id="listCount">0</strong>건</span>
    </div>
    <div class="x_panel">
        <div class="x_content">
            <table class="table table-striped jambo_table" id="tableList" data-editable="${editable}"></table>
        </div>
    </div>
    </main>
</div>
<script>
    (function () {
        'use strict';

        const STATUS = ['발행 전', '확인 중', '발행완료', '승인불가'];

        const form = document.getElementById('search-form');
        const baseMonth = document.getElementById('baseMonth');

        // ----- 목록. 발행여부만 Admin 이 바꿀 수 있다 -----
        const editable = document.getElementById('tableList').dataset.editable === 'true';
        const table = siemens.dataTable('#tableList', {
            url: '/service-key/request-list/list',
            count: '#listCount',
            scroll: 560,
            filter: true,
            empty: '요청 내역이 없습니다.',
            columns: [
                ['date', 'Date'], ['time', 'Time'], ['team', 'Team'], ['company', 'Company'], ['name', 'Name'], ['pernr', 'Personnel No'],
                ['type', 'SK Type'], ['level', 'Level'], ['bl', 'BL'], ['hospital', '병원명'], ['equip', '장비명'],
                ['fl', 'Functional Location'], ['sn', 'Serial No'], ['active', 'Active'], ['serviceBy', 'Service by'],
                ['appBy', 'Application by'], ['contract', 'Contract Status'], ['dongle', 'Dongle ID'],
                ['warrEnd', 'Warr End Date'], ['maintEnd', 'Maint End Date'],
                ['status', '발행여부', editable ? { className: 'req-state', select: STATUS } : { className: 'req-state' }]
            ],
            // 발행여부 변경 (샘플은 화면의 값만 바꾼다)
            onEdit: function () { siemens.alert('발행여부를 변경했습니다.'); }
        });

        // ----- 검색: 조회 월은 바꾸면 바로, 나머지는 검색하기(Enter)를 누를 때의 조건으로 거른다. FL, Serial No 는 일부만 입력해도 찾는다 -----
        let search;

        function load() {
            search = siemens.form.toObject(form);
            table.draw();
        }

        table.search.fixed('searchForm', function (text, r) {
            return r.date.substring(0, 7) === baseMonth.value && (!search || (
                ['team', 'company', 'status'].every(function (name) { return !search[name] || r[name] === search[name]; }) &&
                r.fl.indexOf(search.fl.trim()) >= 0 &&
                r.sn.indexOf(search.sn.trim()) >= 0));
        });
        form.addEventListener('submit', function (event) {
            event.preventDefault();
            load();
        });
        // 초기화: 조회 월은 그대로 두고 검색 조건과 열 필터만 비운다
        document.getElementById('btn-reset').addEventListener('click', function () {
            const month = baseMonth.value;
            form.reset();
            baseMonth.value = month;
            table.clearColumnFilters();
            load();
        });
        load();

        // ----- 조회 월 이동 -----
        siemens.dateNav('#dateNav', { onChange: function () { table.draw(); } });
    })();
</script>
</body>
</html>
