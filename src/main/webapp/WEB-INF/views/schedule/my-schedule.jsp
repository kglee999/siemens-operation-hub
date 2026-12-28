<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c"      uri="jakarta.tags.core"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags"%>
<sec:authentication var="principal" property="principal" />

<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/egn-schedule.css'/>">
    <title>My Schedule | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <div class="page-title">
        <h3>My Schedule</h3>
    </div>

    <div class="x_panel ms-panel">
        <div class="x_content">
            <div class="ms-head">
                <div class="ms-toolbar">
                    <div class="ms-toolbar-left">
                        <button type="button" class="btn btn-success" id="btnNew"><i class="bi bi-plus-lg"></i>New Schedule</button>
                    </div>
                    <div class="ms-nav">
                        <button type="button" class="ms-nav-btn" id="btnPrev" aria-label="이전 달"><i class="bi bi-chevron-left"></i></button>
                        <div class="dropdown">
                            <button type="button" class="ms-title" id="msTitle" data-bs-toggle="dropdown" data-bs-auto-close="outside" aria-expanded="false">
                                <span id="msTitleText">2026년 4월</span><i class="bi bi-chevron-down"></i>
                            </button>
                            <div class="dropdown-menu ms-month-menu" aria-labelledby="msTitle">
                                <div class="ms-year">
                                    <button type="button" class="ms-nav-btn sm" id="btnYearPrev" aria-label="이전 해"><i class="bi bi-chevron-left"></i></button>
                                    <strong id="msYear">2026</strong>
                                    <button type="button" class="ms-nav-btn sm" id="btnYearNext" aria-label="다음 해"><i class="bi bi-chevron-right"></i></button>
                                </div>
                                <div class="ms-months" id="msMonths"></div>
                            </div>
                        </div>
                        <button type="button" class="ms-nav-btn" id="btnNext" aria-label="다음 달"><i class="bi bi-chevron-right"></i></button>
                    </div>
                    <div class="ms-toolbar-right">
                        <button type="button" class="btn btn-default" id="btnToday"><i class="bi bi-calendar-check"></i>Today</button>
                    </div>
                </div>

                <%-- Work Type 별 이번 달 건수 (취소 제외). 스크립트가 채운다 --%>
                <div class="legend ms-legend" id="msLegend"></div>
            </div>

            <div id="calendar" class="ms-calendar"></div>
        </div>
    </div>

    <div class="x_panel ms-panel">
        <div class="x_content">
            <div class="ms-list-title">
                <h2>Schedule List</h2>
                <small><span id="msListMonth">2026년 4월</span> · 총 <b id="msListCount">0</b>건</small>
            </div>
            <div class="ms-table-wrap">
                <table class="table table-striped jambo_table ms-table" id="tableList"></table>
            </div>
        </div>
    </div>

    <%-- 샘플: ?myTeam=APP 이면 APP 사용자의 등록 화면 (기본 CSE) --%>
    <jsp:include page="/WEB-INF/views/sample/egn/_schedule-modal.jsp">
        <jsp:param name="myTeam" value="${param.myTeam}"/>
    </jsp:include>
    </main>
</div>
<script>
    (function () {
        'use strict';

        // 샘플 기준일 (실제 화면에서는 오늘)
        const TODAY = '2026-04-17';
        // Work Type
        const TYPES = ['Service', 'Leave', 'Compen', 'Office', 'Training', 'OJT', 'Mobile Work'];
        // Work Type 별 색상 (디자인 가이드 RGB)
        const COLORS = { Service: '#ec6602', Leave: '#808080', Compen: '#3abfed', Office: '#009a38', Training: '#009999', OJT: '#e7001d', 'Mobile Work': '#ffd200' };

        // 조회한 스케쥴 전체 (목록이 가지고 있다). 달력·목록을 만드는 도중의 콜백이 먼저 참조하므로 cal, table 은 위에서 선언한다
        let cal, table;

        // 하단 테이블 표시



        // 달력 표시
        cal = siemens.calendar('#calendar', {
            headerToolbar: false,
            initialDate: TODAY,
            now: TODAY,
            fixedWeekCount: false,
            dayMaxEvents: false,
            displayEventTime: false,
            eventOrder: 'start',
            eventClass: 'ms-ev',
            // 요일 줄 / 날짜 칸에 주말·다른 달 표시용 클래스
            dayHeaderClass: function (info) { return 'ms-head' + weekendClass(info.date.getDay()); },
            dayCellClass: function (info) { return 'ms-day' + weekendClass(info.date.getDay()) + (info.isOther ? ' ms-other' : ''); },
            dayCellTopContent: function (info) { return info.dayNumberText.replace('일', ''); },   // '17일' → '17'
            events: toEvents(),
            eventClick: function (info) { scheduleModal.open(info.event.extendedProps.row); },
            dateClick: function (info) { scheduleModal.open({ date: info.dateStr.substring(0, 10) }); },
            datesSet: function () { if (cal) onMonthChange(); }   // 첫 렌더 때는 cal 이 아직 없음 (아래에서 직접 호출)
        });




        // 스케쥴 등록
        document.getElementById('btnNew').addEventListener('click', async function () {
            await siemens.modal.open('/schedule/my/form');
        });
        // Work Type → 색 클래스 (Mobile Work → ws-mobile-work)
        function wsClass(work) { return 'ws-' + work.toLowerCase().replace(/\s+/g, '-'); }


        const esc = siemens.util.escapeHtml;
        // HHmm → HH:mm (없으면 빈 문자열)
        function hm(t) { return t ? t.substring(0, 2) + ':' + t.substring(2) : ''; }
        // 달력 일정 시각: yyyy-MM-dd + 시간 (시간이 없으면 시작은 0시, 종료는 그날 끝)
        function at(date, time, isEnd) { return date + 'T' + (time ? hm(time) : (isEnd ? '23:59' : '00:00')); }
        const titleText = document.getElementById('msTitleText');
        const yearText = document.getElementById('msYear');
        const monthsBox = document.getElementById('msMonths');
        let menuYear = 2026;



        function allRows() { return table ? table.rows().data().toArray() : []; }

        // ----- 달력 -----
        function toEvents() {
            return allRows().filter(function (r) { return r.statusNm !== '취소'; }).map(function (r) {
                return {
                    title: r.workTypeNm === 'Service' ? r.serviceNm : r.workTypeNm,
                    start: at(r.startDateInput, r.startTime, false), end: at(r.endDateInput, r.endTime, true),
                    color: COLORS[r.workTypeNm], contrastColor: '#111',
                    extendedProps: { row: r }
                };
            });
        }

        function weekendClass(dow) {
            return dow === 0 ? ' ms-sun' : dow === 6 ? ' ms-sat' : '';
        }

        // 달력에 보이는 연월 (yyyy-MM)
        function currentYm() {
            const d = cal.getDate();
            return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0');
        }

        // ----- 목록 (달력에 보이는 달): DataTables, 페이징 없이 세로 스크롤 -----
        // 스케쥴은 한 번 조회해서 달력과 목록이 함께 쓴다. 서버가 그 달에 걸치는 것만 돌려주므로 화면에서 다시 거르지 않는다
        // 조회 조건은 달력에 보이는 연·월 (MyScheduleController.list). 조회한 연월은 loadedYm 에 남겨 달이 바뀔 때만 다시 조회한다
        let loadedYm = null;
        table = siemens.dataTable('#tableList', {
            url: '/schedule/my/list',
            params: function () {
                const d = cal.getDate();
                loadedYm = currentYm();
                return { year: String(d.getFullYear()), month: String(d.getMonth() + 1).padStart(2, '0') };
            },
            count: '#msListCount',   // 목록 건수 (열 필터 적용 후)
            scroll: 420,
            empty: '등록된 스케쥴이 없습니다.',
            columns: [
                ['startDateInput', 'Start Date'],
                ['endDateInput', 'End Date'],
                ['startTime', 'Start Time', { render: function (v, type) { return type !== 'display' ? hm(v) : esc(hm(v)); } }],
                ['endTime', 'End Time', { render: function (v, type) { return type !== 'display' ? hm(v) : esc(hm(v)); } }],
                ['workTypeNm', 'Work Type', { render: function (v, type) { return type !== 'display' || !v ? (v || '') : '<span class="ms-badge ' + esc(wsClass(v)) + '">' + esc(v) + '</span>'; } }],
                ['serviceNm', 'Service'],
                ['hospitalName', 'Hospital Name', { className: 'ms-ellipsis', ellipsis: true }],
                ['equipmentName', 'Equipment Name'],
                // 장비를 Functional Location 으로 찾은 경우의 검색 값
                ['searchKey', 'Functional Location', { render: function (v, type, r) {
                    const text = r.searchType === 'FUNC_LOC' ? (v || '') : '';
                    return type !== 'display' ? text : esc(text);
                } }],
                ['contractStatus', 'Contract Status'],
                ['notiReleaseNm', 'Noti Release'],
                ['notiNo', 'Noti No.'],
                ['description', 'Description', { className: 'ms-ellipsis a-left', ellipsis: true }],
                ['statusNm', 'Real-time Monitor', { filter: true }]
            ],
            createdRow: function (tr, r) { tr.classList.toggle('ms-cancel', r.statusNm === '취소'); },
            onLoad: function () { refresh(); },
            // 행을 누르면 수정
            onRowClick: function (r) { scheduleModal.open(r); }
        });

        // 달력에 보이는 달의 목록과 Work Type 별 건수 (취소 제외)
        function renderTable() {
            const counts = {};
            allRows().forEach(function (r) {
                if (r.statusNm !== '취소') counts[r.workTypeNm] = (counts[r.workTypeNm] || 0) + 1;
            });
            table.draw();
            document.getElementById('msLegend').innerHTML = TYPES.map(function (t) {
                const n = counts[t] || 0;
                return '<span class="ms-chip' + (n ? '' : ' zero') + '"><i class="unit ' + wsClass(t) + '"></i>' + t + '<b>' + n + '</b></span>';
            }).join('');
        }

        // 스케쥴이 바뀌면 (조회, 등록, 수정, 삭제) 시간 순으로 달력과 목록을 다시 그린다
        function refresh(list) {
            list = (list || allRows()).sort(function (a, b) { return (a.startDate + (a.startTime || '')).localeCompare(b.startDate + (b.startTime || '')); });
            table.clear().rows.add(list);
            cal.removeAllEvents();
            cal.addEventSource(toEvents());
            renderTable();
        }

        // ----- 상단 월 이동 -----
        function onMonthChange() {
            const d = cal.getDate();
            titleText.textContent = d.getFullYear() + '년 ' + (d.getMonth() + 1) + '월';   // 2026년 4월
            document.getElementById('msListMonth').textContent = titleText.textContent;
            menuYear = d.getFullYear();
            renderMonths();
            // 다른 달로 옮기면 그 달을 다시 조회한다 (조회가 끝나면 onLoad 가 달력·목록을 다시 그린다)
            if (loadedYm !== currentYm()) {
                table.reload();
                return;
            }
            renderTable();
        }

        function renderMonths() {
            const d = cal.getDate();
            yearText.textContent = menuYear;
            let html = '';
            for (let m = 0; m < 12; m++) {
                const active = menuYear === d.getFullYear() && m === d.getMonth();
                html += '<button type="button" class="ms-month' + (active ? ' active' : '') + '" data-month="' + m + '">' + (m + 1) + '월</button>';
            }
            monthsBox.innerHTML = html;
        }

        document.getElementById('btnPrev').addEventListener('click', function () { cal.prev(); });
        document.getElementById('btnNext').addEventListener('click', function () { cal.next(); });
        document.getElementById('btnToday').addEventListener('click', function () { cal.gotoDate(TODAY); });
        document.getElementById('btnYearPrev').addEventListener('click', function () { menuYear--; renderMonths(); });
        document.getElementById('btnYearNext').addEventListener('click', function () { menuYear++; renderMonths(); });

        monthsBox.addEventListener('click', function (e) {
            const btn = e.target.closest('[data-month]');
            if (!btn) return;
            cal.gotoDate(new Date(menuYear, Number(btn.dataset.month), 1));
            bootstrap.Dropdown.getOrCreateInstance(document.getElementById('msTitle')).hide();
        });

        scheduleModal.onSave = function (r, isNew) {
            refresh(isNew ? allRows().concat(r) : null);
        };

        onMonthChange();
    })();
</script>
</body>
</html>
