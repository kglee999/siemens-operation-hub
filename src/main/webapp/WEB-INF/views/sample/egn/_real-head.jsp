<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Real-time 모니터링 비교 페이지 공용. CS Webtool egn/egn_real.jsp 와 같은 구성:
     제목 → 검색(기간설정, 조직설정, 검색하기) → 표시항목 범례. 그 아래 타임라인은 각 페이지가 그린다.
     방식 선택 탭과 갱신 상태 줄은 비교용으로만 있는 것 (방식을 정하면 지운다).
     param: mode(plain | vis | ec), desc(방식 설명)
     사용(화면 스크립트에서):  realMonitor.start(function (data, first) { ...그리기... });
       data = { now, date, resources: [{id, name, team, pmts}], events: [{resourceId, eventType, title, start, end, color, lines, html}] } --%>
<div class="page-title">
    <h3>Real-time 모니터링</h3>
</div>

<ul class="nav nav-tabs rt-tabs">
    <li class="nav-item"><a class="nav-link ${param.mode eq 'plain' ? 'active' : ''}" href="<c:url value='/sample/egn/real-plain'/>">1. 직접 구현 (HTML/CSS)</a></li>
    <li class="nav-item"><a class="nav-link ${param.mode eq 'vis' ? 'active' : ''}" href="<c:url value='/sample/egn/real-vis'/>">2. vis-timeline</a></li>
    <li class="nav-item"><a class="nav-link ${param.mode eq 'ec' ? 'active' : ''}" href="<c:url value='/sample/egn/real-ec'/>">3. EventCalendar</a></li>
    <li class="rt-status"><c:out value="${param.desc}"/> · 마지막 갱신 <b id="rtUpdated">-</b> (30초마다)</li>
</ul>

<form id="searchForm" onsubmit="return false;">
    <div class="x_panel">
        <div class="x_content">
            <div class="siemens-row">
                <div class="siemens-col siemens-col-2"><div class="siemens-fg"><div class="siemens-fg-label"><label for="currentDate">기간설정</label></div><div class="siemens-fg-field">
                    <input type="date" class="form-control rt-date" id="currentDate" name="date" required>
                </div></div></div>
            </div>
            <div class="siemens-row">
                <div class="siemens-col siemens-col-2"><div class="siemens-fg"><div class="siemens-fg-label"><label>조직설정</label></div><div class="siemens-fg-field"><div class="siemens-selects">
                    <select class="form-select" name="team" aria-label="Team"><option value="">Team</option><option>APP</option><option>CCC</option><option>CSE</option><option>Others</option></select>
                    <select class="form-select" name="region" aria-label="Region"><option value="">Region</option><option>RE</option><option>RW</option><option>SG</option></select>
                    <select class="form-select" name="modality" aria-label="Main Modality"><option value="">Main Modality</option><option>ATAX</option><option>CT</option><option>MI</option><option>MR</option></select>
                </div></div></div></div>
                <div class="siemens-col"><button class="btn btn-success" type="button" id="btnSearch">검색하기</button></div>
            </div>
        </div>
    </div>
</form>
<script>
    window.realMonitor = (function () {
        'use strict';

        const INTERVAL = 30000;   // 갱신 주기(ms)

        // 일정 종류별 색 (CS Webtool egn_real.jsp 와 같은 값)
        const COLORS = {
            WORKING: '#0067bd', OSR: '#0067bd', TRAV_TO: '#f6b266', OFFICE_STANDBY: '#5ba044',
            OFFICE_NOT_STANDBY: '#2f4f4f', COMPEN: '#61cef7', LEAVE: '#acacac'
        };

        function minutes(iso) { return Number(iso.substring(11, 13)) * 60 + Number(iso.substring(14, 16)); }

        // 일정 글자: 제목 / 시작 - 종료 / 걸린 시간 (CS Webtool 과 같은 3줄)
        function decorate(e) {
            const diff = minutes(e.end) - minutes(e.start);
            const h = Math.floor(diff / 60), m = diff % 60;
            const esc = siemens.util.escapeHtml;
            e.color = COLORS[e.eventType] || '#3788d8';
            e.lines = [e.title, e.start.substring(11, 16) + ' - ' + e.end.substring(11, 16), h === 0 ? m + '분' : m === 0 ? h + '시간' : h + '시간 ' + m + '분'];
            e.html = e.lines.map(esc).join('<br>');
            return e;
        }

        return {
            // 시간 눈금 글자: 오전 7시, 오후 1시 (FullCalendar 한국어 표기)
            hourLabel: function (h) { return (h < 12 ? '오전 ' : '오후 ') + (h % 12 === 0 ? 12 : h % 12) + '시'; },
            minutes: minutes,

            // 마우스를 올리면 일정 내용을 보여 준다 (CS Webtool 의 popover)
            popover: function (el, html) {
                return new bootstrap.Popover(el, { content: html, html: true, trigger: 'hover', placement: 'top', container: 'body' });
            },

            // 데이터를 조회해서 render(data, first) 를 부르고, 그 뒤 주기적으로 다시 조회한다.
            // first: 처음 그리거나 검색하기를 눌렀을 때 true (현재시각 위치로 스크롤할 때 쓴다).
            // 조회는 siemens.fetch (fetch). 주기 조회는 로딩 표시를 끄고, 실패해도 다음 주기에 다시 시도한다.
            start: function (render) {
                const form = document.getElementById('searchForm');
                form.elements.date.value = siemens.util.today('yyyy-MM-dd');

                async function load(first) {
                    let data;
                    try {
                        data = await siemens.fetch.get('/sample/egn/real/data', siemens.form.toObject(form), { loading: first === true, handleError: false });
                    } catch (e) {
                        document.getElementById('rtUpdated').textContent = '조회 실패';
                        return;
                    }
                    document.querySelectorAll('.popover').forEach(function (p) { p.remove(); });
                    data.events.forEach(decorate);
                    document.getElementById('rtUpdated').textContent = data.now.substring(11);
                    render(data, first === true);
                }
                document.getElementById('btnSearch').addEventListener('click', async function () {
                    if (!form.elements.date.value) {
                        await siemens.alert('기간을 입력하세요.');
                        return;
                    }
                    await load(true);
                });
                setInterval(load, INTERVAL);
                return load(true);
            }
        };
    })();
</script>

<div class="x_panel">
    <div class="x_content">
        <div class="legend">
            <span class="legend-title">표시항목</span>
            <span><i class="now"></i>현재시각</span>
            <span><i class="unit bg-osr"></i>Working</span>
            <span><i class="unit bg-sums"></i>Travel To</span>
            <span><i class="unit bg-osr"></i>OSR</span>
            <span><i class="unit" style="background-color:#5ba044;"></i>Office(Standby)</span>
            <span><i class="unit" style="background-color:#2f4f4f;"></i>Office(Standby불가)</span>
            <span><i class="unit bg-trav"></i>Compen</span>
            <span><i class="unit bg-etc"></i>Training&amp;Leave</span>
        </div>
