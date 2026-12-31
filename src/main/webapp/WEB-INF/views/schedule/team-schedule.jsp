<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%-- Team Schedule (팀 스케쥴 관리). 목록은 임시 데이터이고 저장은 아직 구현하지 않았다.
     - Basic 은 접근할 수 없고 Advanced 는 조회만, Admin 은 CSE/APP 을 대신해 등록·수정 (New Schedule 버튼, 행 클릭).
     - 목록은 My Schedule 에서 등록된 스케쥴이며, 여기서 대신 등록·수정한 내용도 My Schedule 에 그대로 보인다.
     - 모든 열 제목에 엑셀 자동 필터 모양의 열 필터(siemens.dataTable 의 filter 옵션)가 붙는다. --%>
<sec:authorize access="principal.isAdmin()" var="editable"/>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/egn-schedule.css'/>">
    <title>Team Schedule | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <div class="page-title">
        <h3>Team Schedule</h3>
    </div>

    <%-- 검색: Real-time 모니터링과 같은 구성 (기간설정, 조직설정, 검색하기) --%>
    <form id="search-form" novalidate>
        <div class="x_panel">
            <div class="x_content">
                <div class="siemens-row">
                    <div class="siemens-col siemens-col-2"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-date-from">기간설정</label></div><div class="siemens-fg-field"><div class="input-group siemens-period">
                        <span class="input-group-text"><i class="bi bi-calendar3"></i></span>
                        <input type="date" class="form-control" id="search-date-from" name="dateFrom" value="2026-04-07" required>
                        <span class="input-group-text">~</span>
                        <input type="date" class="form-control" id="search-date-to" name="dateTo" value="2026-04-17" required aria-label="기간 종료일">
                    </div></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col siemens-col-2"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-team">조직설정</label></div><div class="siemens-fg-field"><div class="siemens-selects">
                        <select class="form-select" id="search-team" name="team" aria-label="Team">
                            <option value="">Team</option>
                            <option>CSE</option>
                            <option>APP</option>
                        </select>
                        <select class="form-select" id="search-region" name="region" aria-label="Region">
                            <option value="">Region</option>
                            <option>SG</option>
                            <option>RW</option>
                        </select>
                        <select class="form-select" id="search-modality" name="modality" aria-label="Modality">
                            <option value="">Modality</option>
                            <option>CT</option>
                            <option>MR</option>
                            <option>XP</option>
                        </select>
                    </div></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-name">CSE/APP Name</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-name" name="name" placeholder="한글 이름 입력" maxlength="50"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-pernr">사번</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-pernr" name="pernr" placeholder="사번 입력" inputmode="numeric" maxlength="10"></div></div></div>
                </div>
            </div>
            <div class="x_content">
                <div class="btn-row center">
                    <button class="btn btn-success" type="submit">검색하기</button>
                    <button class="btn btn-dark" type="button" id="btn-reset">초기화</button>
                </div>
            </div>
        </div>
    </form>

    <div class="btn-row end ts-list-bar">
        <span class="ts-count">총 <strong id="tsCount">0</strong>건</span>
        <c:if test="${editable}">
            <button type="button" class="btn btn-success" id="btnNew">New Schedule</button>
        </c:if>
    </div>
    <div class="x_panel">
        <div class="x_content">
            <div class="ts-table-wrap">
                <table class="table table-striped jambo_table ts-table" id="tableList" data-editable="${editable}"></table>
            </div>
        </div>
    </div>

    <c:if test="${editable}">
        <jsp:include page="/WEB-INF/views/sample/egn/_schedule-modal.jsp">
            <jsp:param name="team" value="Y"/>
        </jsp:include>
    </c:if>
    </main>
</div>
<script>
    (function () {
        'use strict';

        // 표시 순서대로의 열 [키, 제목]. region / modality 는 검색용으로만 쓴다.
        const COLS = [
            ['date', 'Date'], ['team', 'Team'], ['name', 'Name'], ['pernr', 'Personnel No.'], ['travelTo', 'Travel to'], ['arrival', 'Arrival'],
            ['start', 'Start Time'], ['end', 'End Time'], ['work', 'Work Type'], ['service', 'Service'], ['standby', 'Standby'], ['call', '통화연결'],
            ['hospital', 'Hospital Name'], ['equip', 'Equipment Name'], ['fl', 'Functional Location'], ['contract', 'Contract Status'],
            ['salesApproval', 'Sales Approval'], ['notiRel', 'Noti Release'], ['notiNo', 'Noti No.'], ['desc', 'Description'],
            ['priority', 'Priority'], ['notiType', 'Noti Type'], ['code', 'Code'], ['customer', 'Customer Name']
        ];
        const ELLIPSIS = { hospital: 1, equip: 1, desc: 1 };

        // 새로 등록한 스케쥴의 빈 항목 채우기
        function row(o) {
            const r = { region: 'SG', modality: 'CT', monitor: '등록' };
            COLS.forEach(function (c) { r[c[0]] = ''; });
            return Object.assign(r, o);
        }

        const form = document.getElementById('search-form');
        // Admin 만 등록 / 수정할 수 있다
        const editable = document.getElementById('tableList').dataset.editable === 'true';

        // ----- 목록: 페이징 없이 세로 스크롤. 모든 열에 열 필터 -----
        const table = siemens.dataTable('#tableList', {
            url: '/schedule/team/list',
            count: '#tsCount',
            scroll: 560,
            filter: true,
            empty: '조회된 스케쥴이 없습니다.',
            columns: COLS.map(function (c) {
                return ELLIPSIS[c[0]] ? c.concat({ className: 'ms-ellipsis', ellipsis: true }) : c;
            }),
            // 행을 누르면 수정 (Admin)
            onRowClick: editable ? function (r) { scheduleModal.open(r); } : null
        });

        // 최근 날짜부터 다시 그린다
        function setRows(list) {
            list.sort(function (a, b) { return (b.date + b.start).localeCompare(a.date + a.start); });
            table.clear().rows.add(list).draw();
        }

        // ----- 검색: 검색하기(Enter)를 누를 때의 조건으로 거른다. 이름, 사번은 일부만 입력해도 찾는다 -----
        let search;

        async function load() {
            const condition = siemens.form.toObject(form);
            if (!condition.dateFrom || !condition.dateTo) {
                await siemens.alert('기간을 입력하세요.');
                return;
            }
            if (condition.dateFrom > condition.dateTo) {
                await siemens.alert('기간의 시작일이 종료일보다 늦습니다.');
                return;
            }
            search = condition;
            table.draw();
        }

        table.search.fixed('searchForm', function (text, r) {
            return !search || (r.date >= search.dateFrom && r.date <= search.dateTo &&
                ['team', 'region', 'modality'].every(function (name) { return !search[name] || r[name] === search[name]; }) &&
                r.name.indexOf(search.name.trim()) >= 0 &&
                r.pernr.indexOf(search.pernr.trim()) >= 0);
        });
        form.addEventListener('submit', function (event) {
            event.preventDefault();
            load();
        });
        document.getElementById('btn-reset').addEventListener('click', function () {
            form.reset();
            table.clearColumnFilters();
            load();
        });
        load();

        // ----- 등록 / 수정 / 삭제 (Admin) -----
        if (!editable) return;
        document.getElementById('btnNew').addEventListener('click', function () { scheduleModal.open({ date: form.elements.dateTo.value || siemens.util.today('yyyy-MM-dd') }); });
        // 샘플은 화면의 목록만 바꾼다. 실제 화면은 서버에 저장한 뒤 table.reload() 로 다시 조회한다
        scheduleModal.onSave = function (r, isNew) {
            const list = table.rows().data().toArray();
            setRows(isNew ? list.concat(row(r)) : list);
        };
    })();
</script>
</body>
</html>
