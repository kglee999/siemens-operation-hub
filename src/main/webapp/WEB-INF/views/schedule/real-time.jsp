<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Real-time 모니터링 (CS Webtool egn/egn_real.jsp). 구성은 CS Webtool 과 같다:
     제목 → 검색(기간설정, 조직설정, 검색하기) → 표시항목 범례 → 타임라인 (이름 열 180px, 30분 칸, 높이 600px).
     타임라인은 라이브러리 없이 HTML/CSS 로 그린다 (FullCalendar 의 리소스 타임라인은 유료 기능). 그리기와 주기 갱신은 assets/js/real-time.js 의 siemens.realtime.timeline 이 한다.
     GET /schedule/real-time/list → data: { now, date, resources: [{ idx, title, pmts }], events: [{ resourceId, eventType, title, start, end, updatedAt }] } --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/real-time.css'/>">
    <script src="<c:url value='/assets/js/real-time.js'/>"></script>
    <title>Real-time 모니터링 | Operation Hub</title>
</head>
<body class="nav-md${popup ? ' real-time-popup' : ''}">
<div class="main_container">
    <c:if test="${not popup}">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>
    </c:if>

    <main class="right_col" role="main">
        <div class="page-title">
            <h3>Real-time 모니터링<c:if test="${popup}"> <small><c:out value="${today}"/></small></c:if></h3>
        </div>

        <%-- 팝업: 검색 조건 없이 준 날짜와 사번만 --%>
        <c:if test="${popup}">
        <form id="search-form" hidden>
            <input type="hidden" name="date" value="<c:out value='${today}'/>">
            <input type="hidden" name="pernrList" value="<c:out value='${pernrList}'/>">
        </form>
        </c:if>
        <c:if test="${not popup}">
        <form id="search-form" novalidate>
            <div class="x_panel">
                <div class="x_content">
                    <div class="siemens-row">
                        <div class="siemens-col siemens-col-2"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-date">기간설정</label></div><div class="siemens-fg-field">
                            <input type="date" class="form-control real-time-date" id="search-date" name="date" value="<c:out value='${today}'/>" required>
                        </div></div></div>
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
                        <div class="siemens-col"><button class="btn btn-success" type="submit" id="btn-search">검색하기</button></div>
                    </div>
                </div>
            </div>
        </form>
        </c:if>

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
                <%-- 타임라인의 틀. 공통 함수(assets/js/real-time.js)는 사람 줄(.real-time-rows)만 다시 채우고, 현재시각 선과 빈 목록 문구는 보이기 / 숨기기만 한다 --%>
                <div class="real-time" id="real-time-list">
                    <div class="real-time-inner">
                        <div class="real-time-row real-time-head">
                            <div class="real-time-name">모니터링</div>
                            <div class="real-time-track real-time-hours">
                                <%-- 시간 눈금 글자: 오전 7시, 오후 1시 (CS Webtool 의 FullCalendar 한국어 표기) --%>
                                <c:forEach var="h" begin="0" end="23"><div class="real-time-hour">${h lt 12 ? '오전' : '오후'} ${h % 12 == 0 ? 12 : h % 12}시</div></c:forEach>
                            </div>
                        </div>
                        <div class="real-time-rows" id="real-time-rows"></div>
                        <div class="real-time-now" id="real-time-now" hidden></div>
                    </div>
                    <div class="real-time-empty" id="real-time-empty" hidden>조회된 데이터가 없습니다.</div>
                </div>
            </div>
        </div>
    </main>
</div>

<%-- 한 사람의 줄: 이름 + 일정이 놓이는 트랙 --%>
<template id="real-time-row-template">
    <div class="real-time-row">
        <div class="real-time-name"></div>
        <div class="real-time-track"></div>
    </div>
</template>

<%-- 일정 막대 하나. 글자는 줄바꿈(\n)으로 나눈 텍스트로 넣는다 --%>
<template id="real-time-event-template">
    <div class="real-time-event"></div>
</template>
<script>
    (function () {
        'use strict';

        const form = document.getElementById('search-form');

        // 타임라인 그리기와 30초 주기 갱신은 공통 함수(real-time.js)가 한다. 화면은 검색만 다룬다
        const timeline = siemens.realtime.timeline('#real-time-list', { url: '/schedule/real-time/list', form: form });

        form.addEventListener('submit', async function (event) {
            event.preventDefault();
            if (!form.elements.date.value) {
                await siemens.alert('기간을 입력하세요.');
                return;
            }
            await timeline.load();
        });

        // 날짜를 바꾸면 바로 조회한다 (CS Webtool 의 날짜 선택과 같다)
        form.elements.date.addEventListener('change', function () {
            if (form.elements.date.value) timeline.load();
        });
    })();
</script>
</body>
</html>
