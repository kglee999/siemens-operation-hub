<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- My Schedule (내 스케쥴 관리) 퍼블. 샘플 데이터만 표시하는 정적 화면 (저장하면 화면의 목록만 바뀐다).
     달력: Real-time Monitor 가 "취소" 인 스케쥴을 뺀 나머지를 Work Type 색으로 표시. Service 는 Service 종류를 글자로 표시. --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/vendor/fullcalendar-7.1.3/skeleton.css'/>">
    <link rel="stylesheet" href="<c:url value='/assets/vendor/fullcalendar-7.1.3/themes/classic/theme.css'/>">
    <link rel="stylesheet" href="<c:url value='/assets/vendor/fullcalendar-7.1.3/themes/classic/palette.css'/>">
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
            <div class="ms-toolbar">
                <div class="ms-toolbar-left">
                    <button type="button" class="btn btn-success" id="btnNew"><i class="bi bi-plus-lg"></i>New Schedule</button>
                </div>
                <div class="ms-nav">
                    <button type="button" class="ms-nav-btn" id="btnPrev" aria-label="이전 달"><i class="bi bi-chevron-left"></i></button>
                    <div class="dropdown">
                        <button type="button" class="ms-title" id="msTitle" data-bs-toggle="dropdown" data-bs-auto-close="outside" aria-expanded="false">
                            <span id="msTitleText">April 2026</span><i class="bi bi-chevron-down"></i>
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

            <div id="calendar" class="ms-calendar"></div>
        </div>
    </div>

    <div class="x_panel ms-panel">
        <div class="x_content">
            <div class="ms-list-title">
                <h2>Schedule List</h2>
                <small><span id="msListMonth">April 2026</span> · 총 <b id="msListCount">0</b>건</small>
            </div>
            <div class="ms-table-wrap">
                <table class="table table-striped jambo_table ms-table" id="tableList"></table>
            </div>
        </div>
    </div>

    <jsp:include page="/WEB-INF/views/sample/egn/_schedule-modal.jsp"/>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
<script src="<c:url value='/assets/vendor/fullcalendar-7.1.3/fullcalendar.global.js'/>"></script>
<script src="<c:url value='/assets/vendor/fullcalendar-7.1.3/themes/classic/classic.global.js'/>"></script>
<script src="<c:url value='/assets/vendor/fullcalendar-7.1.3/locales/ko.global.js'/>"></script>
<script src="<c:url value='/assets/js/siemens-calendar.js'/>"></script>
<script>
    (function () {
        'use strict';

        // Work Type 별 색 (디자인 가이드 RGB)
        const COLORS = {
            Service: '#ec6602', Leave: '#808080', Compen: '#3abfed',
            Office: '#009a38', Training: '#009999', OJT: '#e7001d', 'Mobile Work': '#ffd200'
        };
        const TYPES = ['Service', 'Leave', 'Compen', 'Office', 'Training', 'OJT', 'Mobile Work'];
        // Work Type → 색 클래스 (Mobile Work → ws-mobile-work)
        function wsClass(work) { return 'ws-' + work.toLowerCase().replace(/\s+/g, '-'); }
        const MONITOR = ['등록', '숨김', '취소'];
        const TODAY = '2026-04-17';   // 샘플 기준일 (실제 화면에서는 오늘)

        const esc = siemens.util.escapeHtml;
        const titleText = document.getElementById('msTitleText');
        const yearText = document.getElementById('msYear');
        const monthsBox = document.getElementById('msMonths');
        const MONTH_NAMES = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'];
        let menuYear = 2026;

        // 조회한 스케쥴 전체 (목록이 가지고 있다). 목록을 만들기 전에 달력이 먼저 부를 수 있어 table 을 위에서 선언한다
        let table;
        function allRows() { return table ? table.rows().data().toArray() : []; }

        // ----- 달력 -----
        function toEvents() {
            return allRows().filter(function (r) { return r.monitor !== '취소'; }).map(function (r) {
                return {
                    title: r.work === 'Service' ? r.service : r.work,
                    start: r.date + 'T' + r.start, end: r.date + 'T' + r.end,
                    color: COLORS[r.work], contrastColor: '#111',
                    extendedProps: { row: r }
                };
            });
        }

        function weekendClass(dow) {
            return dow === 0 ? ' ms-sun' : dow === 6 ? ' ms-sat' : '';
        }

        const cal = siemens.calendar('#calendar', {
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

        function currentYm() {
            const d = cal.getDate();
            return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0');
        }

        // ----- 목록 (달력에 보이는 달): DataTables, 페이징 없이 세로 스크롤 -----
        // 스케쥴은 한 번 조회해서 달력과 목록이 함께 쓴다. 목록은 달력에 보이는 달만 거른다
        table = siemens.dataTable('#tableList', {
            url: '/sample/data/schedule',
            count: '#msListCount',   // 목록 건수 (열 필터 적용 후)
            scroll: 420,
            empty: '등록된 스케쥴이 없습니다.',
            columns: [
                ['date', 'Date'],
                ['start', 'Start Time'],
                ['end', 'End Time'],
                ['work', 'Work Type', { render: function (v) { return '<span class="ms-badge ' + wsClass(v) + '">' + esc(v) + '</span>'; } }],
                ['service', 'Service'],
                ['hospital', 'Hospital Name', { className: 'ms-ellipsis', ellipsis: true }],
                ['equip', 'Equipment Name'],
                ['fl', 'Functional Location'],
                ['contract', 'Contract Status'],
                ['notiRel', 'Noti Release'],
                ['notiNo', 'Noti No.'],
                ['desc', 'Description', { className: 'ms-ellipsis a-left', ellipsis: true }],
                ['monitor', 'Real-time Monitor', { className: 'ms-monitor', select: MONITOR, filter: true }]
            ],
            createdRow: function (tr, r) { tr.classList.toggle('ms-cancel', r.monitor === '취소'); },
            onLoad: function () { refresh(); },
            // Real-time Monitor 값 변경: 취소면 달력에서 빠진다
            onEdit: function () { refresh(); return false; },
            // 행을 누르면 수정
            onRowClick: function (r) { scheduleModal.open(r); }
        });
        table.search.fixed('month', function (s, r) { return r.date.substring(0, 7) === currentYm(); });

        // 달력에 보이는 달의 목록과 Work Type 별 건수
        function renderTable() {
            const ym = currentYm();
            const counts = {};
            allRows().forEach(function (r) {
                if (r.date.substring(0, 7) === ym && r.monitor !== '취소') counts[r.work] = (counts[r.work] || 0) + 1;
            });
            table.draw();
            document.getElementById('msLegend').innerHTML = TYPES.map(function (t) {
                const n = counts[t] || 0;
                return '<span class="ms-chip' + (n ? '' : ' zero') + '"><i class="unit ' + wsClass(t) + '"></i>' + t + '<b>' + n + '</b></span>';
            }).join('');
        }

        // 스케쥴이 바뀌면 (조회, 등록, 수정, 삭제) 시간 순으로 달력과 목록을 다시 그린다
        function refresh(list) {
            list = (list || allRows()).sort(function (a, b) { return (a.date + a.start).localeCompare(b.date + b.start); });
            table.clear().rows.add(list);
            cal.removeAllEvents();
            cal.addEventSource(toEvents());
            renderTable();
        }

        // ----- 상단 월 이동 -----
        function onMonthChange() {
            const d = cal.getDate();
            titleText.textContent = MONTH_NAMES[d.getMonth()] + ' ' + d.getFullYear();
            document.getElementById('msListMonth').textContent = titleText.textContent;
            menuYear = d.getFullYear();
            renderMonths();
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

        // ----- 등록 / 수정 / 삭제 -----
        document.getElementById('btnNew').addEventListener('click', function () {
            scheduleModal.open({ date: currentYm() === TODAY.substring(0, 7) ? TODAY : currentYm() + '-01' });
        });
        // 샘플은 화면의 목록만 바꾼다. 실제 화면은 서버에 저장한 뒤 table.reload() 로 다시 조회한다
        scheduleModal.onSave = function (r, isNew) {
            refresh(isNew ? allRows().concat(r) : null);
        };
        scheduleModal.onDelete = function (r) {
            refresh(allRows().filter(function (x) { return x !== r; }));
        };

        onMonthChange();
    })();
</script>
</body>
</html>
