<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- RUH Triggering List. 목록은 임시 데이터이고 저장은 아직 구현하지 않았다.
     - Advanced / Admin 만 열람. RUH Triggering 에서 요청된 건이 모두 넘어온다 (최대 5년 보관).
     - 조회 월(접수일 기준) + 메인 필터: Team, Region, Modality (시안 기준). 나머지 열은 열 제목의 ▼ 필터.
     - Advanced / Admin 이 Admin Check(처리 전 / 확인중 / 완료)를 바꿀 수 있고, '완료'로 바꾸면 요청자에게 완료 메일이 발송된다 (서버 처리). --%>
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
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-region">Region</label></div><div class="siemens-fg-field">
                        <select class="form-select" id="search-region" name="region">
                            <option value="">전체</option>
                            <option>SG</option>
                            <option>RE</option>
                            <option>RW</option>
                        </select>
                    </div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-modality">Modality</label></div><div class="siemens-fg-field">
                        <select class="form-select" id="search-modality" name="modality">
                            <option value="">전체</option>
                            <option>CT</option>
                            <option>MR</option>
                            <option>XP</option>
                        </select>
                    </div></div></div>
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
        <span class="ts-count">총 <strong id="listCount">0</strong>건</span>
    </div>
    <div class="x_panel">
        <div class="x_content">
            <table class="table table-striped jambo_table" id="tableList"></table>
        </div>
    </div>
    </main>
</div>
<script>
    (function () {
        'use strict';

        const CHECK = ['처리 전', '확인중', '완료'];

        const form = document.getElementById('search-form');
        const baseMonth = document.getElementById('baseMonth');

        // ----- 목록. Admin Check 만 Admin 이 바꿀 수 있다 -----
        const table = siemens.dataTable('#tableList', {
            url: '/ruh/triggering-list/list',
            count: '#listCount',
            scroll: 560,
            filter: true,
            empty: '요청 내역이 없습니다.',
            columns: [
                ['date', 'Date'], ['team', 'Team'], ['company', 'Company'], ['name', 'Name'], ['pernr', 'Personnel No'],
                ['trigDate', 'Triggering Date'], ['trigTime', 'Triggering Time'], ['hospital', 'Hospital Name'], ['equip', 'Equipment Name'],
                ['fl', 'Functional Location'], ['sn', 'Serial No'], ['ruhReady', 'Srs Connection Level'], ['notiNo', 'Noti No.'],
                ['uiNumber', 'UI Number'], ['uiStatus', 'UI Status'],
                ['check', 'Admin Check', { className: 'req-state', select: CHECK }]
            ],
            // Admin Check 변경. 완료면 요청자에게 메일 발송 (샘플은 화면의 값만 바꾼다)
            onEdit: function (r) {
                siemens.alert(r.check === '완료' ? '완료 처리했습니다. 요청자에게 완료 메일이 발송됩니다.' : 'Admin Check를 변경했습니다.');
            }
        });

        // ----- 검색: 조회 월은 바꾸면 바로, 나머지는 검색하기를 누를 때의 조건으로 거른다. -----
        let search;

        function load() {
            search = siemens.form.toObject(form);
            table.draw();
        }

        table.search.fixed('searchForm', function (text, r) {
            return r.date.substring(0, 7) === baseMonth.value && (!search ||
                ['team', 'region', 'modality'].every(function (name) { return !search[name] || r[name] === search[name]; }));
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
