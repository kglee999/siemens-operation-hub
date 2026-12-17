<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 운행기록부 차량관리 (CS Webtool serviceCar/serviceCar_manage.jsp). ServiceCarManageController, 운행기록부 관리자만 --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <title>차량관리 | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <div class="page-title">
        <h3>차량 관리</h3>
    </div>

    <form id="search-form" method="get" action="<c:url value='/service-car/manage'/>">
        <div class="x_panel">
            <div class="x_content">
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label>차량구분</label></div><div class="siemens-fg-field"><div class="siemens-radio">
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="owner" id="search-owner-0" value="" checked><label class="form-check-label" for="search-owner-0">전체</label></div>
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="owner" id="search-owner-1" value="C"><label class="form-check-label" for="search-owner-1">회사</label></div>
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="owner" id="search-owner-2" value="P"><label class="form-check-label" for="search-owner-2">개인</label></div>
                    </div></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-car-num">차량번호</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-car-num" name="carNum" placeholder="차량번호 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-user-nm">차량사용자</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-user-nm" name="userNm" placeholder="이름 또는 사번 입력"></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label>입력제한(1개월)</label></div><div class="siemens-fg-field"><div class="siemens-radio">
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="limitYn" id="search-limit-yn-0" value="" checked><label class="form-check-label" for="search-limit-yn-0">전체</label></div>
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="limitYn" id="search-limit-yn-1" value="1"><label class="form-check-label" for="search-limit-yn-1">제한</label></div>
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="limitYn" id="search-limit-yn-2" value="0"><label class="form-check-label" for="search-limit-yn-2">미제한</label></div>
                    </div></div></div></div>
                </div>
            </div>
            <div class="x_content">
                <div class="btn-row center">
                    <button class="btn btn-success" type="submit">검색하기</button>
                    <button class="btn btn-success" type="button" id="btn-car-excel">다운로드</button>
                </div>
            </div>
        </div>
    </form>

    <div class="btn-row end mb-1">
        <button class="btn btn-success" type="button" id="btn-car-add">등록하기</button>
    </div>
    <div class="x_panel">
        <div class="x_content">
            <div class="table-responsive">
                <table class="table table-striped jambo_table text-nowrap" id="car-list"></table>
            </div>
        </div>
    </div>
    </main>
</div>
<script>
    (function () {
        'use strict';

        const esc = siemens.util.escapeHtml;
        // 차량 정보 열 (차량번호 ~ 입력제한)의 수: 사용자가 여러 명인 차량은 이 열들을 한 칸으로 합친다
        const CAR_COLUMNS = 6;

        const table = siemens.dataTable('#car-list', {
            url: '/service-car/manage/list',
            serverPaging: true,
            form: '#search-form',
            empty: '등록된 차량이 없습니다.',
            columns: [
                // 차량번호를 누르면 수정 팝업
                ['carNum', '차량번호', {
                    render: function (v, type, row) { return '<a href="#" class="car-modify" data-idx="' + row.idx + '">' + esc(v) + '</a>'; }
                }],
                ['carType', '차종'],
                ['ownerNm', '차량구분'],
                ['contractStartDate', '계약시작일'],
                ['contractEndDate', '계약종료일'],
                ['limitYnNm', '입력제한<br>(1개월)'],
                ['korName', '차량사용자', {
                    render: function (v, type, row) { return row.pernr ? esc((v || '') + '(' + row.pernr + ')') : ''; }
                }],
                ['startDate', '취득/개시일'],
                ['endDate', '처분/종료일'],
                ['createdAt', '등록일'],
                ['updatedAt', '수정일'],
                // 사용자가 배정된 줄에만 처분/종료 버튼
                ['memberIdx', '', {
                    render: function (v) { return v ? '<button type="button" class="btn btn-info car-member" data-idx="' + v + '">처분/종료</button>' : ''; }
                }]
            ],
            drawCallback: function () { mergeCarCells(this.api()); }
        });

        // 같은 차량이 이어지는 줄의 차량 정보 칸을 첫 줄에 합친다.
        // DataTables 는 줄마다 칸 수가 같아야 하므로 나머지 줄의 칸은 지우지 않고 숨긴다 (목록을 그릴 때마다 줄이 새로 만들어진다)
        function mergeCarCells(api) {
            let first = null;
            api.rows({ page: 'current' }).every(function () {
                const idx = this.data().idx;
                const cells = Array.from(this.node().cells).slice(0, CAR_COLUMNS);
                if (!first || first.idx !== idx) {
                    first = { idx: idx, cells: cells, count: 1 };
                    return;
                }
                first.count++;
                first.cells.forEach(function (cell) { cell.rowSpan = first.count; });
                cells.forEach(function (cell) { cell.hidden = true; });
            });
        }

        // 팝업이 저장 / 삭제하고 닫혔을 때만 목록을 다시 조회한다
        function reloadIfSaved(saved) {
            if (saved) table.reload();
        }

        document.getElementById('btn-car-excel').addEventListener('click', async function () {
            await siemens.excel.download('/service-car/manage/excel', '#search-form');
        });

        document.getElementById('btn-car-add').addEventListener('click', async function () {
            await siemens.modal.open('/service-car/manage/form', null, { onClose: reloadIfSaved });
        });

        // 차량 수정 / 사용자 처분·종료 팝업
        document.getElementById('car-list').addEventListener('click', async function (e) {
            const target = e.target.closest('.car-modify, .car-member');
            if (!target) return;
            e.preventDefault();
            const url = target.classList.contains('car-modify') ? '/service-car/manage/form' : '/service-car/manage/member/form';
            await siemens.modal.open(url, { idx: target.dataset.idx }, { onClose: reloadIfSaved });
        });
    })();
</script>
</body>
</html>
