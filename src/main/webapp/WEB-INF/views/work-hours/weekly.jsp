<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- CSE/Apps 업무현황 (CS Webtool egn/egn_weekly.jsp + egn/weekly/egn_weekly_item.jsp). WorkHoursWeeklyController.
     Team 열을 병합하므로 DataTables 를 쓰지 않고 표를 직접 그린다.
     GET /work-hours/weekly/list → data: [{ team, region, korName, average, warning, whour, bhour, ehour, work ... }] --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/work-hours.css'/>">
    <title>CSE/Apps 업무현황 | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <div class="page-title"><h3>CSE/Apps 업무현황</h3></div>

    <form id="search-form">
        <div class="x_panel">
            <div class="x_content">
                <%-- 연 / 월을 고르면 주(토 ~ 금) 목록이 바뀌고, 주를 고르면 바로 조회한다. 서버에는 주의 토요일(startDate)만 보낸다 --%>
                <div class="well">
                    <div class="row g-2 justify-content-center">
                        <div class="col-lg-2 col-md-3 col-6">
                            <select class="form-select" id="search-year" aria-label="연도"></select>
                        </div>
                        <div class="col-lg-2 col-md-3 col-6">
                            <select class="form-select" id="search-month" aria-label="월"></select>
                        </div>
                        <div class="col-lg-3 col-md-4 col-12">
                            <select class="form-select" id="search-start-date" name="startDate" aria-label="주"></select>
                        </div>
                    </div>
                </div>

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
                </div>
            </div>
            <div class="x_content">
                <div class="btn-row center">
                    <button class="btn btn-success" type="submit">검색하기</button>
                    <button class="btn btn-success" type="button" id="btn-weekly-excel">엑셀 다운로드</button>
                </div>
            </div>
        </div>
    </form>

    <div class="guide-text">
        Work, TRAV, Training, Meeting, Office, Remote만 근무시간에 포함됩니다.<br>
        근무시간은 토요일-금요일을 기준으로 주 단위 집계됩니다.<br>
        평일, 주말 구분 없이 일일 근무시간 8시간 초과 시, 초과분은 연장근무시간으로 자동 계산됩니다.<br>
        주간 총근무시간이 52시간 이내이더라도, 연장근무시간은 최대 12시간을 초과할 수 없습니다.<br>
        [알림 문자 발송 기준]<br>
        1. 매일 오전 9시 기준, 근무시간 36시간 도달 시<br>
        2. 매일 오전 9시 기준, 근무시간 38시간 도달 시<br>
        3. 매일 오전 9시 기준, 연장근무시간 6시간 도달 시<br>
        4. 매일 오전 9시 기준, 연장근무시간 9시간 도달 시<br>
        5. 매일 오전 9시 기준, 이전 주간 총근무시간 52시간 초과 발생 시<br>
        6. 매월 1 – 3일(총 3번), 전월 전체 주간 총근무시간 중 52시간 초과 발생 시
    </div>

    <div class="x_panel">
        <div class="x_content">
            <%-- 표시기준: 근무시간 / 연장근무시간 (CatsDbType.WARNING) --%>
            <div class="legend">
                <span class="legend-title">표시기준</span>
                <span><i class="unit cell-warning"></i><c:out value="${earlyWarning.display}"/></span>
                <span><i class="unit cell-delay"></i><c:out value="${warning.display}"/></span>
            </div>
            <div class="table-freeze freeze-3">
                <table class="table table-striped jambo_table">
                    <thead>
                    <tr>
                        <th rowspan="2" class="fz fz-1">Team</th>
                        <th rowspan="2" class="fz fz-2">Region</th>
                        <th rowspan="2" class="fz fz-3">엔지니어</th>
                        <th rowspan="2">총근무시간</th>
                        <th rowspan="2">근무시간</th>
                        <th rowspan="2">연장근무시간</th>
                        <th>Work</th>
                        <th>TRAV</th>
                        <th>Training</th>
                        <th>Meeting</th>
                        <th>Office</th>
                        <th>Remote</th>
                        <th>SBTRAV</th>
                        <th>Break</th>
                        <th>Comp</th>
                        <th>Non Prod</th>
                    </tr>
                    <tr>
                        <th>포함</th>
                        <th>포함</th>
                        <th>포함</th>
                        <th>포함</th>
                        <th>포함</th>
                        <th>포함</th>
                        <th>제외</th>
                        <th>제외</th>
                        <th>제외</th>
                        <th>제외</th>
                    </tr>
                    </thead>
                    <tbody id="weekly-list"></tbody>
                </table>
            </div>
        </div>
    </div>
    </main>
</div>
<script>
    (function () {
        'use strict';

        // 연도 목록의 첫 해 (CS Webtool 과 같이 2018년 ~ 올해)
        const FIRST_YEAR = 2018;
        // 앞의 세 열(총근무시간, 근무시간, 연장근무시간)은 굵게
        const TOTAL_KEYS = ['whour', 'bhour', 'ehour'];
        const HOUR_KEYS = TOTAL_KEYS.concat(['work', 'trav', 'training', 'meeting', 'office', 'remote', 'sbtrav', 'breaktime', 'comp', 'nonprod']);
        const WARNING_CLASS = { EARLY_WARNING: 'cell-warning', WARNING: 'cell-delay' };

        const form = document.getElementById('search-form');
        const year = document.getElementById('search-year');
        const month = document.getElementById('search-month');
        const week = document.getElementById('search-start-date');
        const tbody = document.getElementById('weekly-list');
        const now = new Date();

        function setYearMonth() {
            for (let y = FIRST_YEAR; y <= now.getFullYear(); y++) {
                year.add(new Option(y, y, false, y === now.getFullYear()));
            }
            for (let m = 1; m <= 12; m++) {
                month.add(new Option(m + '월', m, false, m === now.getMonth() + 1));
            }
        }

        // 고른 달에 걸치는 모든 주 (토 ~ 금). 오늘이 속한 주가 있으면 그 주를 고른다
        function setWeek() {
            const last = new Date(Number(year.value), Number(month.value), 0);
            const today = siemens.util.formatDate(now, 'yyyyMMdd');
            const saturday = new Date(Number(year.value), Number(month.value) - 1, 1);
            saturday.setDate(saturday.getDate() - (saturday.getDay() + 1) % 7);

            week.replaceChildren();
            while (saturday <= last) {
                const friday = new Date(saturday.getFullYear(), saturday.getMonth(), saturday.getDate() + 6);
                const start = siemens.util.formatDate(saturday, 'yyyyMMdd');
                const current = start <= today && today <= siemens.util.formatDate(friday, 'yyyyMMdd');
                const text = siemens.util.formatDate(saturday, 'yyyy.MM.dd') + ' ~ ' + siemens.util.formatDate(friday, 'yyyy.MM.dd');
                week.add(new Option(text, start, false, current));
                saturday.setDate(saturday.getDate() + 7);
            }
        }

        function cell(className, value, rowspan) {
            return '<td class="' + className + '"' + (rowspan ? ' rowspan="' + rowspan + '"' : '') + '>' + siemens.util.escapeHtml(value) + '</td>';
        }

        // 목록은 팀 순서로 오고 팀마다 마지막 행이 팀평균이다. Team 칸은 팀의 첫 행에서 한 번만 그려 병합한다
        function render(list) {
            if (!list.length) {
                tbody.innerHTML = '<tr class="no-data"><td colspan="16">목록이 없습니다.</td></tr>';
                return;
            }
            const count = {};
            list.forEach(row => { count[row.team] = (count[row.team] || 0) + 1; });

            tbody.innerHTML = list.map(function (row, i) {
                const color = row.warning ? ' ' + WARNING_CLASS[row.warning] : '';
                const first = i === 0 || list[i - 1].team !== row.team;

                return '<tr' + (row.average ? ' class="row-total"' : '') + '>'
                    + (first ? cell('fz fz-1', row.team, count[row.team]) : '')
                    + cell('fz fz-2' + color, row.region)
                    + cell('fz fz-3' + color, row.korName)
                    + HOUR_KEYS.map(key => cell((TOTAL_KEYS.includes(key) ? 'a-bold' : '') + color, row[key].toFixed(2))).join('')
                    + '</tr>';
            }).join('');
        }

        async function load() {
            const response = await siemens.fetch.get('/work-hours/weekly/list', siemens.form.toObject(form));
            render(response.data);
        }

        year.addEventListener('change', setWeek);
        month.addEventListener('change', setWeek);
        week.addEventListener('change', load);
        form.addEventListener('submit', function (event) {
            event.preventDefault();
            load();
        });
        document.getElementById('btn-weekly-excel').addEventListener('click', async function () {
            await siemens.excel.download('/work-hours/weekly/excel', form);
        });

        setYearMonth();
        setWeek();
        load();
    })();
</script>
</body>
</html>
