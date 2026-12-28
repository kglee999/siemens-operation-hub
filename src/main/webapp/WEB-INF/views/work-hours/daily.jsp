<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- CSE/Apps 일별현황 (CS Webtool egn/egn_daily.jsp). WorkHoursDailyController.
     열(날짜)이 기간에 따라 바뀌고 첫 열을 고정하므로 DataTables 를 쓰지 않고 표를 직접 그린다.
     GET /work-hours/daily/list → data: { dateList: ['yyyyMMdd'], list: [{ pernr, korName, hourList: [{ bhour, ehour }] }] } (hourList 는 dateList 순서) --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/work-hours.css'/>">
    <title>CSE/Apps 일별현황 | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <div class="page-title"><h3>CSE/Apps 일별현황</h3></div>

    <form id="search-form">
        <div class="x_panel">
            <div class="x_content">
                <div class="siemens-row">
                    <div class="siemens-col siemens-col-2"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-team">조직설정</label></div><div class="siemens-fg-field"><div class="siemens-selects">
                        <select class="form-select" id="search-team" name="team" aria-label="Team">
                            <option value="">Team</option>
                            <c:forEach var="item" items="${teamList}"><option value="<c:out value='${item.code}'/>"><c:out value="${item.code}"/></option></c:forEach>
                        </select>
                        <select class="form-select" id="search-region" name="region" aria-label="Region">
                            <option value="">Region</option>
                            <c:forEach var="item" items="${regionList}"><option value="<c:out value='${item.code}'/>"><c:out value="${item.code}"/></option></c:forEach>
                        </select>
                        <select class="form-select" id="search-main-modality" name="mainModality" aria-label="Main Modality">
                            <option value="">Main Modality</option>
                            <c:forEach var="item" items="${mainModalityList}"><option value="<c:out value='${item.code}'/>"><c:out value="${item.code}"/></option></c:forEach>
                        </select>
                    </div></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-kor-name">엔지니어명</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-kor-name" name="korName" placeholder="엔지니어명 입력"></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col siemens-col-2"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-first-date">기간</label></div><div class="siemens-fg-field"><div class="input-group siemens-period">
                        <span class="input-group-text"><i class="bi bi-calendar3"></i></span>
                        <input type="date" class="form-control" id="search-first-date" name="firstDate" value="<c:out value='${firstDate}'/>" required>
                        <span class="input-group-text">~</span>
                        <input type="date" class="form-control" id="search-last-date" name="lastDate" value="<c:out value='${lastDate}'/>" required aria-label="기간 종료일">
                    </div></div></div></div>
                </div>
            </div>
            <div class="x_content">
                <div class="btn-row center">
                    <button class="btn btn-success" type="submit">검색하기</button>
                    <button class="btn btn-success" type="button" id="btn-daily-excel">엑셀 다운로드</button>
                </div>
            </div>
        </div>
    </form>

    <div class="x_panel">
        <div class="x_content">
            <div class="table-freeze freeze-daily">
                <table class="table table-striped jambo_table">
                    <%-- 첫 줄: 날짜, 둘째 줄: 정상 / 연장. 줄(tr)은 두고 칸만 다시 그린다 (common.js 가 첫 줄의 높이를 지켜본다) --%>
                    <thead>
                    <tr id="daily-head-date"><th rowspan="2">사번(이름)</th></tr>
                    <tr id="daily-head-type"></tr>
                    </thead>
                    <tbody id="daily-list"></tbody>
                </table>
            </div>
        </div>
    </div>
    </main>
</div>
<script>
    (function () {
        'use strict';

        const WEEK = ['일', '월', '화', '수', '목', '금', '토'];

        const form = document.getElementById('search-form');
        const headDate = document.getElementById('daily-head-date');
        const headType = document.getElementById('daily-head-type');
        const tbody = document.getElementById('daily-list');

        function renderHeader(dateList) {
            headDate.innerHTML = '<th rowspan="2">사번(이름)</th>' + dateList.map(function (value) {
                const date = siemens.util.parseDate(value);
                return '<th colspan="2">' + siemens.util.formatDate(date, 'yyyy-MM-dd') + '<br>(' + WEEK[date.getDay()] + ')</th>';
            }).join('');
            headType.innerHTML = dateList.map(() => '<th>정상</th><th>연장</th>').join('');
        }

        function renderList(data) {
            if (!data.list.length) {
                tbody.innerHTML = '<tr class="no-data"><td colspan="' + (data.dateList.length * 2 + 1) + '">목록이 없습니다.</td></tr>';
                return;
            }
            tbody.innerHTML = data.list.map(function (row) {
                return '<tr><td>' + siemens.util.escapeHtml(row.pernr + ' (' + row.korName + ')') + '</td>'
                    + row.hourList.map(hour => '<td>' + hour.bhour.toFixed(2) + '</td><td>' + hour.ehour.toFixed(2) + '</td>').join('')
                    + '</tr>';
            }).join('');
        }

        async function load() {
            const response = await siemens.fetch.get('/work-hours/daily/list', siemens.form.toObject(form));
            renderHeader(response.data.dateList);
            renderList(response.data);
        }

        form.addEventListener('submit', function (event) {
            event.preventDefault();
            load();
        });
        document.getElementById('btn-daily-excel').addEventListener('click', async function () {
            if (!form.reportValidity()) return;
            await siemens.excel.download('/work-hours/daily/excel', form);
        });

        load();
    })();
</script>
</body>
</html>
