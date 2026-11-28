<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Team Schedule (팀 스케쥴 관리) 퍼블. 샘플 데이터만 표시하는 정적 화면.
     - Manager / Admin 권한만 접근. Manager 는 조회만, Admin 은 CSE/APP 을 대신해 등록·수정 (New Schedule 버튼, 행 클릭).
     - 목록은 My Schedule 에서 등록된 스케쥴이며, 여기서 대신 등록·수정한 내용도 My Schedule 에 그대로 보인다.
     - 모든 열 제목에 엑셀 자동 필터 모양의 열 필터(siemens.dataTable 의 filter 옵션)가 붙는다. --%>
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

    <div class="x_panel">
        <div class="x_content">
            <div class="ts-date-nav" id="dateNav">
                <button type="button" class="ts-date-btn" data-nav="prev" aria-label="이전 날"><i class="bi bi-caret-left-fill"></i></button>
                <label class="ts-date" for="baseDate">
                    <span id="baseDateText">2026년 4월 17일</span>
                    <input type="date" id="baseDate" value="2026-04-17" aria-label="기준일">
                </label>
                <button type="button" class="ts-date-btn" data-nav="next" aria-label="다음 날"><i class="bi bi-caret-right-fill"></i></button>
            </div>

            <form id="searchForm" class="ts-filter" onsubmit="return false;">
                <span class="ts-filter-title">Filter</span>
                <select class="form-select" name="team" aria-label="Team">
                    <option value="">Team</option>
                    <option>CSE</option>
                    <option>APP</option>
                </select>
                <select class="form-select" name="region" aria-label="Region">
                    <option value="">Region</option>
                    <option>SG</option>
                    <option>RW</option>
                </select>
                <select class="form-select" name="modality" aria-label="Modality">
                    <option value="">Modality</option>
                    <option>CT</option>
                    <option>MR</option>
                    <option>XP</option>
                </select>
                <select class="form-select" name="work" aria-label="Work Type">
                    <option value="">Work Type</option>
                    <option>Service</option>
                    <option>Leave</option>
                    <option>Compen</option>
                    <option>Office</option>
                    <option>Training</option>
                    <option>OJT</option>
                    <option>Mobile Work</option>
                </select>
                <button type="button" class="btn btn-default" id="btnReset">초기화</button>
            </form>
        </div>
    </div>

    <div class="btn-row end mb-1">
        <span class="ts-count">총 <strong id="tsCount">0</strong>건</span>
        <%-- Admin 권한에만 표시 --%>
        <button type="button" class="btn btn-success" id="btnNew">New Schedule</button>
    </div>
    <div class="x_panel">
        <div class="x_content">
            <div class="ts-table-wrap">
                <table class="table table-striped jambo_table ts-table" id="tableList"></table>
            </div>
        </div>
    </div>

    <jsp:include page="/WEB-INF/views/sample/egn/_schedule-modal.jsp">
        <jsp:param name="team" value="Y"/>
    </jsp:include>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
<script>
    (function () {
        'use strict';

        // 표시 순서대로의 열 [키, 제목]. region / modality 는 상단 Filter 용으로만 쓴다.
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

        const form = document.getElementById('searchForm');
        const baseDate = document.getElementById('baseDate');

        // ----- 목록: 페이징 없이 세로 스크롤. 모든 열에 열 필터 -----
        const table = siemens.dataTable('#tableList', {
            url: '/sample/data/schedule-all',
            count: '#tsCount',
            scroll: 560,
            filter: true,
            empty: '조회된 스케쥴이 없습니다.',
            columns: COLS.map(function (c) {
                return ELLIPSIS[c[0]] ? c.concat({ className: 'ms-ellipsis', ellipsis: true }) : c;
            }),
            // 행을 누르면 수정 (Admin)
            onRowClick: function (r) { scheduleModal.open(r); }
        });

        // 최근 날짜부터 다시 그린다
        function setRows(list) {
            list.sort(function (a, b) { return (b.date + b.start).localeCompare(a.date + a.start); });
            table.clear().rows.add(list).draw();
        }

        // 상단 Filter (Team / Region / Modality / Work Type) + 기준일 이전 스케쥴만
        table.bindFilter(form, function (r) {
            return r.date <= baseDate.value && siemens.form.matches(form, r, ['team', 'region', 'modality', 'work']);
        }, { reset: '#btnReset' });

        // ----- 기준일 이동 -----
        siemens.dateNav('#dateNav', { onChange: function () { table.draw(); } });

        // ----- 등록 / 수정 / 삭제 (Admin) -----
        document.getElementById('btnNew').addEventListener('click', function () { scheduleModal.open({ date: baseDate.value }); });
        // 샘플은 화면의 목록만 바꾼다. 실제 화면은 서버에 저장한 뒤 table.reload() 로 다시 조회한다
        scheduleModal.onSave = function (r, isNew) {
            const list = table.rows().data().toArray();
            setRows(isNew ? list.concat(row(r)) : list);
        };
        scheduleModal.onDelete = function (r) {
            setRows(table.rows().data().toArray().filter(function (x) { return x !== r; }));
        };
    })();
</script>
</body>
</html>
