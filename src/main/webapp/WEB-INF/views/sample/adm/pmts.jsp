<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- CS Webtool adm/adm_pmts.jsp 퍼블: PM/TS 그룹 관리(DI). 검색/저장/엑셀 업로드는 동작하지 않는 정적 화면.
     그리드는 Handsontable 6.2.2(siemens.grid)로 샘플 데이터만 표시한다. --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <%@ include file="/WEB-INF/views/include/grid-head.jsp" %>
    <title>PM/TS 그룹 관리 | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
        <div class="page-title">
            <h3>PM/TS 그룹 관리(DI)</h3>
        </div>

        <form id="searchForm" method="get" action="<c:url value='/sample/adm/pmts'/>">
            <div class="x_panel">
                <div class="x_content">
                    <div class="siemens-row">
                        <div class="siemens-col siemens-col-4"><div class="siemens-fg"><div class="siemens-fg-label"><label for="searchType1">연도</label></div><div class="siemens-fg-field">
                            <select id="searchType1" name="searchType1" class="form-select"><option>2026</option><option>2025</option><option>2024</option></select>
                        </div></div></div>
                        <div class="siemens-col siemens-col-4"><div class="siemens-fg"><div class="siemens-fg-label"><label for="searchType2">Modality</label></div><div class="siemens-fg-field">
                            <select id="searchType2" name="searchType2" class="form-select"><option value="">전체</option><option>AX</option><option>CT</option><option>MR</option><option>MI</option></select>
                        </div></div></div>
                        <div class="siemens-col siemens-col-4"><div class="siemens-fg"><div class="siemens-fg-label"><label for="searchType3">지역</label></div><div class="siemens-fg-field">
                            <select id="searchType3" name="searchType3" class="form-select"><option value="">전체</option><option>SG</option><option>RE</option><option>RW</option></select>
                        </div></div></div>
                        <div class="siemens-col siemens-col-4"><div class="siemens-fg"><div class="siemens-fg-label"><label for="searchType4">그룹</label></div><div class="siemens-fg-field">
                            <select id="searchType4" name="searchType4" class="form-select"><option value="">전체</option><option>PM</option><option>TS</option></select>
                        </div></div></div>
                    </div>
                </div>
                <div class="x_content">
                    <div class="btn-row center">
                        <button class="btn btn-success" type="submit">검색하기</button>
                    </div>
                </div>
            </div>
        </form>

        <div class="btn-row end mb-1">
            <button class="btn btn-success" type="button">저장하기</button>
            <button class="btn btn-success" type="button" data-bs-toggle="modal" data-bs-target="#pmtsExcelModal">엑셀업로드</button>
        </div>

        <div class="x_panel">
            <div class="x_content">
                <div class="table-responsive">
                    <div id="grid_1"></div>
                </div>
            </div>
        </div>

        <jsp:include page="/WEB-INF/views/sample/adm/_pmts-modal.jsp"/>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
<%@ include file="/WEB-INF/views/include/grid-scripts.jsp" %>
<script>
    (function () {
        'use strict';

        const source = ['PM', 'TS'];
        const people = [['20000001', '김철수'], ['20000002', '이영희'], ['20000003', '박민수'], ['20000004', '최지원'], ['20000005', '정하늘'], ['20000006', '강서준']];
        const data = people.map(function (p, i) {
            const row = { emplNumP58: p[0], cse: p[1] };
            for (let m = 1; m <= 12; m++) row['month' + m] = (i + m) % 3 === 0 ? 'TS' : 'PM';
            return row;
        });
        const columns = [
            { data: 'emplNumP58', width: 110, editor: false, readOnly: true },
            { data: 'cse', width: 190, editor: false, readOnly: true }
        ];
        const headers = ['사번', 'CSE'];
        for (let m = 1; m <= 12; m++) {
            columns.push({ data: 'month' + m, width: 98, type: 'dropdown', source: source });
            headers.push(m + '월');
        }
        siemens.grid('#grid_1', {
            data: data,
            columns: columns,
            colHeaders: headers,
            height: 650
        });
    })();
</script>
</body>
</html>
