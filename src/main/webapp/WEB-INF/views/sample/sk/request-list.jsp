<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- SK Request List (서비스키 요청 관리) 퍼블. 샘플 데이터만 표시하는 정적 화면.
     - Advanced / Admin 만 열람. SK Request 에서 요청된 건이 모두 넘어온다 (월 단위 조회, 최대 5년 보관).
     - 메인 필터: Team, Company, Functional Location, Serial No, 발행여부. 나머지 열은 열 제목의 ▼ 필터.
     - Admin 만 발행여부를 바꿀 수 있고(그 외 항목은 수정 불가), 바꾼 값은 SK Request 에도 반영된다.
     - SK Request 보다 Service by / Application by / Warr End Date / Maint End Date 가 더 보인다. --%>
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

            <form id="searchForm" class="ts-filter" onsubmit="return false;">
                <span class="ts-filter-title">Filter</span>
                <select class="form-select" name="team" aria-label="Team">
                    <option value="">Team</option>
                    <option>CSE</option>
                    <option>APP</option>
                    <option>RSC</option>
                    <option>Partner</option>
                    <option>KMR</option>
                    <option>DAEHO</option>
                </select>
                <select class="form-select" name="company" aria-label="Company">
                    <option value="">Company</option>
                    <option>SHL</option>
                    <option>DONGBO</option>
                    <option>KMR</option>
                    <option>DAEHO</option>
                </select>
                <input type="text" class="form-control" name="fl" placeholder="FL" aria-label="Functional Location" maxlength="10">
                <input type="text" class="form-control" name="sn" placeholder="Serial No" aria-label="Serial No" maxlength="10">
                <select class="form-select" name="status" aria-label="발행여부">
                    <option value="">발행여부</option>
                    <option>발행 전</option>
                    <option>확인 중</option>
                    <option>발행완료</option>
                    <option>승인불가</option>
                </select>
                <button type="button" class="btn btn-default" id="btnReset">초기화</button>
            </form>
        </div>
    </div>

    <div class="btn-row end mb-1">
        <span class="ts-count">총 <strong id="listCount">0</strong>건</span>
        <button type="button" class="btn btn-default" id="btnExcel">엑셀받기</button>
    </div>
    <div class="x_panel">
        <div class="x_content">
            <table class="table table-striped jambo_table" id="tableList"></table>
        </div>
    </div>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
<script>
    (function () {
        'use strict';

        const STATUS = ['발행 전', '확인 중', '발행완료', '승인불가'];

        const form = document.getElementById('searchForm');
        const baseMonth = document.getElementById('baseMonth');

        // ----- 목록. 발행여부만 Admin 이 바꿀 수 있다 -----
        const table = siemens.dataTable('#tableList', {
            url: '/sample/data/sk-request',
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
                ['status', '발행여부', { className: 'req-state', select: STATUS }]
            ],
            // 발행여부 변경 (샘플은 화면의 값만 바꾼다)
            onEdit: function () { siemens.toast('발행여부를 변경했습니다.', 'success'); }
        });

        // 조회 월 + 메인 필터 (Team / Company / FL / Serial No / 발행여부)
        table.bindFilter(form, function (r, f) {
            return r.date.substring(0, 7) === baseMonth.value &&
                siemens.form.matches(form, r, ['team', 'company', 'status']) &&
                r.fl.indexOf(f.fl.value.trim()) >= 0 &&
                r.sn.indexOf(f.sn.value.trim()) >= 0;
        }, { reset: '#btnReset' });

        // ----- 조회 월 이동 -----
        siemens.dateNav('#dateNav', { onChange: function () { table.draw(); } });
        document.getElementById('btnExcel').addEventListener('click', function () { siemens.toast('엑셀 파일을 다운로드합니다.', 'success'); });
    })();
</script>
</body>
</html>
