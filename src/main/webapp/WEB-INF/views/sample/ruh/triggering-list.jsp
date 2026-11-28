<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- RUH Triggering List 퍼블. 샘플 데이터만 표시하는 정적 화면.
     - Advanced / Admin 만 열람. RUH Triggering 에서 요청된 건이 모두 넘어온다 (최대 5년 보관).
     - 메인 필터: Team, Region, Modality (시안 기준). 나머지 열은 열 제목의 ▼ 필터.
     - Admin 만 Admin Check(처리 전 / 확인중 / 완료)를 바꿀 수 있고, '완료'로 바꾸면 요청자에게 완료 메일이 발송된다 (서버 처리). --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/egn-schedule.css'/>">
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/request.css'/>">
    <title>RUH Triggering List | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <div class="page-title">
        <h3>RUH Triggering List</h3>
    </div>

    <div class="x_panel">
        <div class="x_content">
            <div class="ts-date-nav" id="dateNav">
                <button type="button" class="ts-date-btn" data-nav="prev" aria-label="이전 날"><i class="bi bi-caret-left-fill"></i></button>
                <label class="ts-date" for="baseDate">
                    <span id="baseDateText">2026-04-17</span>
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
                    <option>RSC</option>
                    <option>Partner</option>
                    <option>KMR</option>
                    <option>DAEHO</option>
                </select>
                <select class="form-select" name="region" aria-label="Region">
                    <option value="">Region</option>
                    <option>SG</option>
                    <option>RE</option>
                    <option>RW</option>
                </select>
                <select class="form-select" name="modality" aria-label="Modality">
                    <option value="">Modality</option>
                    <option>CT</option>
                    <option>MR</option>
                    <option>XP</option>
                </select>
                <button type="button" class="btn btn-default" id="btnReset">초기화</button>
            </form>
        </div>
    </div>

    <div class="btn-row end mb-1">
        <span class="ts-count">총 <strong id="listCount">0</strong>건</span>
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

        const CHECK = ['처리 전', '확인중', '완료'];

        const form = document.getElementById('searchForm');
        const baseDate = document.getElementById('baseDate');

        // ----- 목록. Admin Check 만 Admin 이 바꿀 수 있다 -----
        const table = siemens.dataTable('#tableList', {
            url: '/sample/data/ruh-triggering',
            count: '#listCount',
            scroll: 560,
            filter: true,
            empty: '요청 내역이 없습니다.',
            columns: [
                ['date', 'Date'], ['team', 'Team'], ['company', 'Company'], ['name', 'Name'], ['pernr', 'Personnel No'],
                ['trigDate', 'Triggering Date'], ['trigTime', 'Triggering Time'], ['hospital', 'Hospital Name'], ['equip', 'Equipment Name'],
                ['fl', 'Functional Location'], ['sn', 'Serial No'], ['ruhReady', 'RUH Ready'], ['notiNo', 'Noti No.'],
                ['uiNumber', 'UI Number'], ['uiStatus', 'UI Status'],
                ['check', 'Admin Check', { className: 'req-state', select: CHECK }]
            ],
            // Admin Check 변경. 완료면 요청자에게 메일 발송 (샘플은 화면의 값만 바꾼다)
            onEdit: function (r) {
                siemens.toast(r.check === '완료' ? '완료 처리했습니다. 요청자에게 완료 메일이 발송됩니다.' : 'Admin Check를 변경했습니다.', 'success');
            }
        });

        // 기준일에 접수된 건 + 메인 필터 (Team / Region / Modality)
        table.bindFilter(form, function (r) {
            return r.date === baseDate.value && siemens.form.matches(form, r, ['team', 'region', 'modality']);
        }, { reset: '#btnReset' });

        // ----- 기준일 이동 -----
        siemens.dateNav('#dateNav', {
            format: function (d, value) { return value; },   // 2026-04-17
            onChange: function () { table.draw(); }
        });
    })();
</script>
</body>
</html>
