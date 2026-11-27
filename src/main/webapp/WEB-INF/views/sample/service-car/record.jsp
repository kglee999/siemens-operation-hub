<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- CS Webtool serviceCar/serviceCar_record.jsp 퍼블. 조회/저장은 동작하지 않는 정적 화면. --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/service-car.css'/>">
    <title>운행기록부 | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <div class="page-title">
        <h3>운행기록부</h3>
    </div>

    <form id="searchForm" method="get" action="<c:url value='/sample/service-car/record'/>">
        <div class="x_panel">
            <div class="x_content">
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="carArray">차량선택</label></div><div class="siemens-fg-field"><select class="form-select" id="carArray" name="car_array"><option value="">차량선택</option><option value="C0012_1" selected>12가 3456</option><option value="C0027_2">34나 7890</option></select></div></div></div>
                    <div class="siemens-col siemens-col-2"><div class="siemens-fg"><div class="siemens-fg-label"><label for="firstDate">기간설정</label></div><div class="siemens-fg-field"><div class="input-group siemens-period"><span class="input-group-text"><i class="bi bi-calendar3"></i></span><input type="date" class="form-control" id="firstDate" name="firstDate" value="2026-10-01"><span class="input-group-text">~</span><input type="date" class="form-control" id="lastDate" name="lastDate" value="2026-10-24" aria-label="기간 종료일"></div></div></div></div>
                </div>
            </div>
            <div class="x_content">
                <div class="btn-row center">
                    <button class="btn btn-success" type="submit" id="btnSearch">검색하기</button>
                    <button class="btn btn-success" type="button" id="btnExcel">다운로드</button>
                </div>
            </div>
        </div>
    </form>

    <div class="btn-row end mb-1">
        <button class="btn btn-success" type="button" id="btnExcelUpload" data-bs-toggle="modal" data-bs-target="#svcRecordExcelModal">엑셀 업로드</button>
    </div>
    <div class="x_panel">
        <div class="x_content">
            <%-- 세로 스크롤(제목 줄·합계 고정). 합계 줄은 tfoot --%>
            <div class="svc-record-wrap">
                <table class="table table-striped jambo_table svc-record-table" id="tableList">
                    <tfoot>
                    <tr class="row-total svc-sum">
                        <td colspan="3" rowspan="2"></td>
                        <td colspan="3">과세기간 총 주행거리(km)</td>
                        <td colspan="3">과세기간 업무용 사용거리(km)</td>
                        <td colspan="2">업무사용비율(%)</td>
                    </tr>
                    <tr class="svc-sum svc-sum-value">
                        <td colspan="3" id="sumDriving">1,508</td>
                        <td colspan="3" id="sumWork">1,460</td>
                        <td colspan="2" id="sumRate">96.82 %</td>
                    </tr>
                    </tfoot>
                </table>
            </div>
        </div>
    </div>
    <jsp:include page="/WEB-INF/views/sample/service-car/_record-excel-modal.jsp"/>
    <jsp:include page="/WEB-INF/views/sample/service-car/_record-add-modal.jsp"/>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
<script>
    (function () {
        'use strict';

        siemens.dataTable('#tableList', {
            url: '/sample/data/car-record',
            form: '#searchForm',
            scroll: 600,
            columns: [
                ['date', '사용일자', { className: 'col-date' }],
                ['dept', '부서', { className: 'col-dept' }],
                ['name', '성명', { className: 'col-name' }],
                ['before', '주행 전 계기판<br>거리(km)', { number: true }],
                ['after', '주행 후 계기판<br>거리(km)', { number: true }],
                ['drive', '주행거리(km)', { number: true }],
                ['commute', '출/퇴근용(km)', { number: true }],
                ['work', '일반업무용(km)', { number: true }],
                ['personal', '개인업무용(km)', { number: true }],
                ['remark', '비고', { className: 'col-remark a-left' }],
                [null, '', { className: 'col-btn',
                    defaultContent: '<button type="button" class="btn btn-info btn-record-input" data-bs-toggle="modal" data-bs-target="#svcRecordAddModal">입력</button>' }]
            ],
            createdRow: function (tr, r) { tr.dataset.id = r.id; }
        });
    })();
</script>
</body>
</html>
