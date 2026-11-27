<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- CS Webtool operation/duty/list.jsp 퍼블 (CT-SG / CT-RW 공용). 저장/날짜 조회/엑셀 업로드는 동작하지 않는 정적 화면.
     요청 속성 modality / region 으로 제목과 그리드 값만 바뀐다. --%>
<c:set var="modality" value="${empty modality ? 'CT' : modality}"/>
<c:set var="region" value="${empty region ? 'SG' : region}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <%@ include file="/WEB-INF/views/include/grid-head.jsp" %>
    <title>724 당직 관리 | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col operation-page" role="main">
        <div class="page-title">
            <h3>724 당직 관리 (<c:out value="${modality}"/>-<c:out value="${region}"/>)</h3>
        </div>

        <div class="btn-row end mb-1">
            <button class="btn btn-success" type="button">저장하기</button>
            <button class="btn btn-success" type="button" data-bs-toggle="modal" data-bs-target="#dutyExcelModal">엑셀업로드</button>
        </div>

        <%-- 검색 조건: 당직 날짜 --%>
        <form onsubmit="return false;">
            <div class="x_panel">
                <div class="x_content">
                    <div class="siemens-row">
                        <div class="siemens-col"><div class="siemens-fg siemens-fg-date"><div class="siemens-fg-label"><label for="dutyDate">당직 날짜</label></div><div class="siemens-fg-field"><div class="input-group siemens-date-input">
                            <span class="input-group-text"><i class="bi bi-calendar3"></i></span>
                            <input type="date" id="dutyDate" class="form-control text-center" value="2026-11-19">
                        </div></div></div></div>
                    </div>
                </div>
            </div>
        </form>

        <div class="font-guide-red">
            평일 당직은 금일 18:00 부터 익일 08:00 까지 순번에 따라 배정<br>
            주말 및 공휴일 당직은 금일 08:00 부터 익일 08:00 까지 순번에 따라 배정<br>
            예시1) 목요일 당직은 (목)18:00 ~ (금)08:00<br>
            예시2) 금요일 당직은 (금)18:00 ~ (토)08:00<br>
            예시3) 토요일 당직은 (토)08:00 ~ (일)08:00<br>
            예시4) 일요일 당직은 (일)08:00 ~ (월)08:00
        </div>

        <div class="x_panel">
            <div class="x_content">
                <div class="table-responsive">
                    <div id="grid_1" data-region="<c:out value='${region}'/>" data-modality="<c:out value='${modality}'/>"></div>
                </div>
            </div>
        </div>

        <jsp:include page="/WEB-INF/views/sample/egn/_duty-excel-modal.jsp"/>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
<%@ include file="/WEB-INF/views/include/grid-scripts.jsp" %>
<script>
    (function () {
        'use strict';

        var el = document.getElementById('grid_1');
        siemens.grid(el, {
            data: [{ duty_date: '2026-11-19', region: el.dataset.region, modality: el.dataset.modality, emplName01: '홍길동' }],
            columns: [
                { data: 'duty_date', width: 100, readOnly: true },
                { data: 'region', width: 80, readOnly: true },
                { data: 'modality', width: 80, readOnly: true },
                { data: 'emplName01', width: 100 }
            ],
            colHeaders: ['날짜', 'Region', 'Modality', '이름(한글)'],
            height: 160
        });
    })();
</script>
</body>
</html>
