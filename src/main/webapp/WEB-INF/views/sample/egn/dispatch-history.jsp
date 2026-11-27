<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- CS Webtool operation/history/list.jsp 퍼블. 조회/엑셀/수정은 동작하지 않는 정적 화면. --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <title>Dispatch History | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col operation-page" role="main">
        <div class="page-title">
            <h3>Dispatch History</h3>
        </div>

        <form id="searchForm" method="get" action="<c:url value='/sample/egn/dispatch-history'/>">
            <div class="x_panel">
                <div class="x_content">
                    <div class="siemens-row">
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="dateFrom">조회기간</label></div><div class="siemens-fg-field"><div class="input-group siemens-period"><span class="input-group-text"><i class="bi bi-calendar3"></i></span><input type="date" class="form-control" id="dateFrom" name="dateFrom" value="2026-11-01"><span class="input-group-text">~</span><input type="date" class="form-control" name="dateTo" value="2026-11-19" aria-label="조회 종료일"></div></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="bl">BL</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="bl" name="bl" placeholder="BL 입력 (예: CT, MR)"></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="func_loc">Functional Location</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="func_loc" name="func_loc" placeholder="Functional Location 입력"></div></div></div>
                    </div>
                    <div class="siemens-row">
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="serial_no">Serial No</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="serial_no" name="serial_no" placeholder="Serial No 입력"></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="cse_name">CSE Name</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="cse_name" name="cse_name" placeholder="CSE 이름 입력"></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="pernr">Personnel No</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="pernr" name="pernr" placeholder="사번 입력"></div></div></div>
                    </div>
                    <div class="siemens-row">
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="service_noti">Service(Noti)</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="service_noti" name="service_noti" placeholder="Noti 번호 입력"></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="dispatch">Dispatch</label></div><div class="siemens-fg-field"><select class="form-select" id="dispatch" name="dispatch"><option value="">전체</option><option>완료</option><option>불가</option><option>Escalation 완료</option><option>Escalation 불가</option></select></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="reason">불가사유</label></div><div class="siemens-fg-field"><select class="form-select" id="reason" name="reason"><option value="">전체</option><option>다른서비스</option><option>Leave</option><option>Training</option><option>Standby불가</option><option>기타</option></select></div></div></div>
                    </div>
                </div>
                <div class="x_content">
                    <div class="btn-row center">
                        <button class="btn btn-success" type="submit">검색하기</button>
                        <button class="btn btn-success" type="button">엑셀받기</button>
                        <button class="btn btn-dark" type="reset">초기화</button>
                    </div>
                </div>
            </div>
        </form>

        <%-- 이력 테이블 (검색 영역과 분리) --%>
        <div class="x_panel">
            <div class="x_content">
                <div class="table-responsive">
                    <table class="table table-striped jambo_table text-nowrap" id="dispatchHistory"></table>
                </div>
            </div>
        </div>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
<script>
    (function () {
        'use strict';

        var REASON = ['다른서비스', 'Leave', 'Training', 'Standby불가', '기타'];

        // 불가사유는 Dispatch 가 '불가', Remark 는 불가사유가 '기타' 일 때만 입력
        siemens.dataTable('#dispatchHistory', {
            url: '/sample/data/dispatch-history',
            form: '#searchForm',
            columns: [
                ['date', 'Dispatch Date', { input: { readonly: true, title: '클릭하여 날짜 변경' }, inputClass: 'hDate' }],
                ['hospital', 'Hospital Name'],
                ['equip', 'Equipment Name'],
                ['fl', 'Functional Location', { input: true, inputClass: 'hFloc' }],
                ['sn', 'Serial No', { input: true, inputClass: 'hSerial' }],
                ['cse', 'CSE Name', { input: true, inputClass: 'hCse' }],
                ['pernr', 'Personnel No', { input: true, inputClass: 'hNo' }],
                ['workHours', '근무시간'],
                ['overHours', '연장근무시간'],
                ['noti', 'Service(Noti)', { input: true, inputClass: 'hNoti' }],
                ['dispatch', 'Dispatch', { select: ['완료', '불가'], inputClass: 'hDispatch' }],
                ['reason', '불가사유', { select: REASON, blank: '선택', inputClass: 'hReason', disabled: function (r) { return r.dispatch !== '불가'; } }],
                ['remark', 'Remark', { input: true, inputClass: 'hRemark', disabled: function (r) { return r.reason !== '기타'; } }],
                ['createDate', 'Create Date'],
                ['createBy', 'Create by'],
                ['updateBy', 'Update by'],
                [null, '수정', { defaultContent: '<button type="button" class="btn btn-success btn-sm">수정</button>' }]
            ],
            // 쓸 수 없게 된 항목은 값을 비운다
            onEdit: function (r) {
                if (r.dispatch !== '불가') r.reason = '';
                if (r.reason !== '기타') r.remark = '';
            }
        });
    })();
</script>
</body>
</html>
