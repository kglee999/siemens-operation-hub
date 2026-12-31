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
                        <%-- 스케쥴을 등록하는 팀(CSE, RSC, APP)만 --%>
                        <c:if test="${registrable}">
                            <button type="button" class="btn btn-success" id="btnNew"><i class="bi bi-plus-lg"></i>New Schedule</button>
                        </c:if>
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
                <small><span id="msListMonth"></span> · 총 <b id="msListCount">0</b>건</small>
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

        const TODAY = siemens.util.today('yyyy-MM-dd');
        // Work Type
        const TYPES = ['Service', 'Leave', 'Compen', 'Office', 'Training', 'OJT', 'Mobile Work'];
        // Work Type 별 색상 (디자인 가이드 RGB)
        const COLORS = { Service: '#ec6602', Leave: '#808080', Compen: '#3abfed', Office: '#009a38', Training: '#009999', OJT: '#e7001d', 'Mobile Work': '#ffd200' };

        // 등록 버튼 (등록하지 않는 팀이면 없다)
        const btnNew = document.getElementById('btnNew');

        // 현재 조회한 달
        let loadedYm = null;
        let table, cal;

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
            dayHeaderClass: function (info) { return 'ms-head ' + siemens.util.weekendClass(info.date.getDay()); },
            dayCellClass: function (info) { return 'ms-day ' + siemens.util.weekendClass(info.date.getDay()) + (info.isOther ? ' ms-other' : ''); },
            dayCellTopContent: function (info) { return info.dayNumberText.replace('일', ''); },   // '17일' → '17'
            events: toEvents(),
            // 일정을 누르면 수정
            eventClick: function (info) { openForm(info.event.extendedProps.row.idx); },
            dateClick: function (info) { if (btnNew) scheduleModal.open({ date: info.dateStr.substring(0, 10) }); },
            datesSet: function () { if (cal) onMonthChange(); }   // 첫 렌더 때는 cal 이 아직 없음 (아래에서 직접 호출)
        });

        // 하단 테이블 표시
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
                ['startTime', 'Start Time', { render: function (v, type) { const text = siemens.util.formatTime(v); return type !== 'display' ? text : esc(text); } }],
                ['endTime', 'End Time', { render: function (v, type) { const text = siemens.util.formatTime(v); return type !== 'display' ? text : esc(text); } }],
                ['workTypeNm', 'Work Type', { render: function (v, type) { return type !== 'display' || !v ? (v || '') : `<span class="ms-badge \${esc(wsClass(v))}">\${esc(v)}</span>`; } }],
                ['serviceNm', 'Service'],
                ['hospitalName', 'Hospital Name', { className: 'ms-ellipsis', ellipsis: true }],
                ['equipmentName', 'Equipment Name'],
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
            onRowClick: function (r) { openForm(r.idx); }
        });

        // XSS 필터 처리
        const esc = siemens.util.escapeHtml;

        // 상단 표시
        const titleText = document.getElementById('msTitleText');
        const yearText = document.getElementById('msYear');
        const monthsBox = document.getElementById('msMonths');
        let menuYear = new Date().getFullYear();

        // 달력에 보이는 연월 (yyyy-MM)
        function currentYm() {
            const d = cal.getDate();
            return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0');
        }

        // Work Type → 색 클래스 (Mobile Work → ws-mobile-work)
        function wsClass(work) {
            return 'ws-' + work.toLowerCase().replace(/\s+/g, '-');
        }

        // Data Table 에서 조회한 데이터
        function allRows() {
            return table ? table.rows().data().toArray() : [];
        }

        // 달력 데이터 조회
        function toEvents() {
            return allRows().filter(function (r) { return r.statusNm !== '취소'; }).map(function (r) {
                return {
                    title: r.workTypeNm === 'Service' ? r.serviceNm : r.workTypeNm,
                    start: siemens.util.toDateTime(r.startDateInput, r.startTime), end: siemens.util.toDateTime(r.endDateInput, r.endTime, true),
                    color: COLORS[r.workTypeNm], contrastColor: '#111',
                    extendedProps: { row: r }
                };
            });
        }
        
        // 상단 월 이동
        function onMonthChange() {
            const d = cal.getDate();
            titleText.textContent = d.getFullYear() + '년 ' + (d.getMonth() + 1) + '월';   // 2026년 4월
            document.getElementById('msListMonth').textContent = titleText.textContent;
            menuYear = d.getFullYear();
            renderMonths();
            
            if (loadedYm !== currentYm()) {
                table.reload();
                return;
            }
            renderTable();
        }

        // 상단 월 TEXT 갱신
        function renderMonths() {
            const d = cal.getDate();
            yearText.textContent = menuYear;
            let html = '';
            for (let m = 0; m < 12; m++) {
                const active = menuYear === d.getFullYear() && m === d.getMonth() ? 'active' : '';
                html += `<button type="button" class="ms-month \${active}" data-month="\${m}">\${m + 1}월</button>`;
            }
            monthsBox.innerHTML = html;
        }

        // 상단 TYPE 별 건수 표시 갱신
        function renderTable() {
            const counts = {};
            allRows().forEach(function (r) {
                if (r.statusNm !== '취소') counts[r.workTypeNm] = (counts[r.workTypeNm] || 0) + 1;
            });
            table.draw();

            document.getElementById('msLegend').innerHTML = TYPES.map(function (t) {
                const n = counts[t] || 0;
                return `<span class="ms-chip \${n ? '' : 'zero'}"><i class="unit \${wsClass(t)}"></i>\${t}<b>\${n}</b></span>`;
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

        // 각 버튼 이벤트
        document.getElementById('btnPrev').addEventListener('click', function () { cal.prev(); });
        document.getElementById('btnNext').addEventListener('click', function () { cal.next(); });
        document.getElementById('btnToday').addEventListener('click', function () { cal.gotoDate(TODAY); });
        document.getElementById('btnYearPrev').addEventListener('click', function () { menuYear--; renderMonths(); });
        document.getElementById('btnYearNext').addEventListener('click', function () { menuYear++; renderMonths(); });

        // 등록 / 수정 팝업. idx 가 있으면 수정
        async function openForm(idx) {
            await siemens.modal.open('/schedule/my/form', idx ? { idx: idx } : null, {
                // 저장했으면 목록과 달력을 다시 조회한다
                onClose: function (saved) { if (saved) table.reload(); }
            });
        }

        // 스케쥴 등록
        if (btnNew) btnNew.addEventListener('click', function () { openForm(); });

        // 상단 달력 변경
        monthsBox.addEventListener('click', function (e) {
            const btn = e.target.closest('[data-month]');
            if (!btn) return;
            cal.gotoDate(new Date(menuYear, Number(btn.dataset.month), 1));
            siemens.dropdown.close('#msTitle');
        });

        // 등록, 수정 폼에서 저장 후 목록 갱신
        scheduleModal.onSave = function (r, isNew) {
            refresh(isNew ? allRows().concat(r) : null);
        };

        onMonthChange();
    })();
</script>
</body>
</html>
