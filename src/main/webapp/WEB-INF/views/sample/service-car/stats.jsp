<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- CS Webtool serviceCar/serviceCar_stats.jsp 퍼블. 조회/저장은 동작하지 않는 정적 화면. --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/service-car.css'/>">
    <title>운행기록통계 | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <div class="page-title">
        <h3>운행기록 통계</h3>
    </div>

    <form id="searchForm" method="get" action="<c:url value='/sample/service-car/stats'/>">
        <input type="hidden" name="pageNo" value="1">
        <div class="x_panel">
            <div class="x_content">
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="firstDate">기간설정</label></div><div class="siemens-fg-field"><div class="input-group siemens-period"><span class="input-group-text"><i class="bi bi-calendar3"></i></span><input type="date" class="form-control" id="firstDate" name="firstDate" value="2026-01-01"><span class="input-group-text">~</span><input type="date" class="form-control" id="lastDate" name="lastDate" value="2026-10-24" aria-label="기간 종료일"></div></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label>차량구분</label></div><div class="siemens-fg-field"><div class="siemens-radio"><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="searchType" id="searchType10" value="" checked><label class="form-check-label" for="searchType10">전체</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="searchType" id="searchType11" value="C"><label class="form-check-label" for="searchType11">회사</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="searchType" id="searchType12" value="P"><label class="form-check-label" for="searchType12">개인</label></div></div></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="searchNum">차량번호</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="searchNum" name="searchNum" placeholder="차량번호 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="searchNum2">차량사용자</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="searchNum2" name="searchNum2" placeholder="이름 또는 사번 입력"></div></div></div>
                </div>
            </div>
            <div class="x_content">
                <div class="btn-row center">
                    <button class="btn btn-success" type="submit">검색하기</button>
                    <button class="btn btn-success" type="button" id="btnExcel">다운로드</button>
                </div>
            </div>
        </div>
    </form>

    <div class="x_panel">
        <div class="x_content">
            <div class="table-responsive">
                <table class="table table-striped jambo_table" id="statsList"></table>
            </div>
        </div>
    </div>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
<script>
    (function () {
        'use strict';

        siemens.dataTable('#statsList', {
            url: '/sample/data/car-stats',
            form: '#searchForm',
            columns: [
                ['carNo', '차량번호'],
                ['carType', '차종'],
                ['kind', '차량구분'],
                ['pernr', '사번'],
                ['name', '성명'],
                ['total', '총 주행거리 (km)', { number: true }],
                ['work', '업무용 사용거리(km)', { number: true }],
                ['rate', '업무사용비율(%)'],
                ['startDate', '취득/개시일'],
                ['endDate', '처분/종료일']
            ]
        });
    })();
</script>
</body>
</html>
