<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 운행기록통계 (CS Webtool serviceCar/serviceCar_stats.jsp). ServiceCarStatsController, 운행기록부 관리자만 --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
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

    <form id="search-form" method="get" action="<c:url value='/service-car/stats'/>">
        <div class="x_panel">
            <div class="x_content">
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-first-date">기간설정</label></div><div class="siemens-fg-field"><div class="input-group siemens-period"><span class="input-group-text"><i class="bi bi-calendar3"></i></span><input type="date" class="form-control" id="search-first-date" name="firstDate" value="<c:out value='${firstDate}'/>" required><span class="input-group-text">~</span><input type="date" class="form-control" id="search-last-date" name="lastDate" value="<c:out value='${lastDate}'/>" required aria-label="기간 종료일"></div></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label>차량구분</label></div><div class="siemens-fg-field"><div class="siemens-radio">
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="owner" id="search-owner-0" value="" checked><label class="form-check-label" for="search-owner-0">전체</label></div>
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="owner" id="search-owner-1" value="C"><label class="form-check-label" for="search-owner-1">회사</label></div>
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="owner" id="search-owner-2" value="P"><label class="form-check-label" for="search-owner-2">개인</label></div>
                    </div></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-car-num">차량번호</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-car-num" name="carNum" placeholder="차량번호 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-user-nm">차량사용자</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-user-nm" name="userNm" placeholder="이름 또는 사번 입력"></div></div></div>
                </div>
            </div>
            <div class="x_content">
                <div class="btn-row center">
                    <button class="btn btn-success" type="submit">검색하기</button>
                    <button class="btn btn-success" type="button" id="btn-stats-excel">엑셀 다운로드</button>
                </div>
            </div>
        </div>
    </form>

    <div class="x_panel">
        <div class="x_content">
            <div class="table-responsive">
                <table class="table table-striped jambo_table text-nowrap" id="stats-list"></table>
            </div>
        </div>
    </div>
    </main>
</div>
<script>
    (function () {
        'use strict';

        const form = document.getElementById('search-form');
        const el = form.elements;

        siemens.dataTable('#stats-list', {
            url: '/service-car/stats/list',
            serverPaging: true,
            form: form,
            empty: '조회된 운행기록 통계가 없습니다.',
            columns: [
                ['carNum', '차량번호'],
                ['carType', '차종'],
                ['ownerNm', '차량구분'],
                ['pernr', '사번'],
                ['korName', '성명'],
                ['drivingSum', '총 주행거리 (km)', { number: true }],
                ['workSum', '업무용 사용거리(km)', { number: true }],
                ['workRate', '업무사용비율(%)', {
                    render: function (v, type) {
                        return type !== 'display' ? v : siemens.util.isEmpty(v) ? '' : siemens.util.escapeHtml(v) + ' %';
                    }
                }],
                ['chargeSum', '전기차 충전량(kWh)', { number: true }],
                ['startDate', '취득/개시일'],
                ['endDate', '처분/종료일']
            ]
        });

        // 기간은 최대 1년: 한쪽 날짜를 고르면 다른 쪽에서 고를 수 있는 범위를 맞춘다
        function addYears(value, years) {
            const date = siemens.util.parseDate(value);
            date.setFullYear(date.getFullYear() + years);
            return siemens.util.formatDate(date, 'yyyy-MM-dd');
        }

        function limitPeriod() {
            if (el.lastDate.value) {
                el.firstDate.min = addYears(el.lastDate.value, -1);
                el.firstDate.max = el.lastDate.value;
            }
            if (el.firstDate.value) {
                el.lastDate.min = el.firstDate.value;
                el.lastDate.max = addYears(el.firstDate.value, 1);
            }
        }

        // 날짜를 입력하는 중(연도가 덜 들어간 값 등)에는 범위를 바꾸지 않는다
        form.addEventListener('change', function () {
            if (el.firstDate.checkValidity() && el.lastDate.checkValidity()) limitPeriod();
        });
        limitPeriod();

        // reportValidity() : 브라우저 내장 폼 검증 함수
        // required, min, max 조건 체크
        // 검증 값이 맞지 않으면 브라우저가 기본 말풍선을 표시한 뒤 false 반환
        // 검증값이 모두 일치하다면 true 반환
        document.getElementById('btn-stats-excel').addEventListener('click', async function () {
            if (!form.reportValidity()) return;
            await siemens.excel.download('/service-car/stats/excel', form);
        });
    })();
</script>
</body>
</html>
