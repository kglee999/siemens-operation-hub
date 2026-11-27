<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- CS Webtool operation/dispatch/list.jsp 퍼블. 장비 조회/저장/Real-time Monitor 는 동작하지 않는 정적 화면. --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <title>724 CSE Dispatch | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col operation-page" role="main">
        <div class="page-title">
            <h3>724 CSE Dispatch</h3>
        </div>

        <%-- 724 CSE Search --%>
        <form id="searchForm" method="get" action="<c:url value='/sample/adm/cse-dispatch-724'/>">
            <div class="row">
                <div class="col-md-6">
                    <table class="table jambo_table cse-search-table">
                        <tbody>
                        <tr>
                            <th>Functional Location</th>
                            <td class="cse-edit-cell"><input type="text" name="funcLoc" id="funcLoc" class="form-control cse-edit-input" value="KR-100-2301"></td>
                        </tr>
                        <tr>
                            <th>Serial No</th>
                            <td class="cse-edit-cell"><input type="text" name="serialNo" id="serialNo" class="form-control cse-edit-input" value="SN123456"></td>
                        </tr>
                        <tr>
                            <th>Hospital Name</th>
                            <td><span class="cse-search-text">샘플병원</span></td>
                        </tr>
                        <tr>
                            <th>Equipment Name</th>
                            <td><span class="cse-search-text">SOMATOM go.Top</span></td>
                        </tr>
                        <tr>
                            <th>Modality</th>
                            <td><span class="cse-search-text">CT</span></td>
                        </tr>
                        <tr>
                            <th>Dispatch</th>
                            <td><span class="cse-search-text">Rotation</span></td>
                        </tr>
                        </tbody>
                    </table>
                    <div class="cse-search-btn-area">
                        <button type="button" class="btn btn-primary btn-cse-search" data-bs-toggle="modal" data-bs-target="#searchResultModal"><i class="bi bi-search"></i> SEARCH</button>
                    </div>
                </div>
            </div>
        </form>

        <%-- Dispatch 방식 안내 문구 (항시 표시) --%>
        <div class="dispatch-guide">
            <div><strong>Rotation</strong>: 순번에 따라 CSE에게 순차적으로 연락하는 방식(근무시간, 연장근무시간 및 real-time monitor 확인 필요)</div>
            <div><strong>Responsible CSE</strong>: 지정된 당일 당직 CSE에게 연락하는 방식</div>
            <div><strong>1st CSE</strong>: SAP에 등록된 1st CSE → 2nd CSE 순으로 연락하는 방식(근무시간, 연장근무시간 및 real-time monitor 확인 필요)</div>
        </div>

        <%-- 버튼 영역 --%>
        <div class="btn-row end align-items-center mb-1">
            <h4 class="available-cse-title">Available CSE List</h4>
            <button type="button" class="btn btn-success">Real-time Monitor</button>
            <button type="button" class="btn btn-success">저장하기</button>
        </div>

        <div class="x_panel">
            <div class="x_content">
                <div class="table-responsive">
                    <table class="table table-striped jambo_table text-nowrap" id="dispatchList"></table>
                </div>
            </div>
        </div>

        <jsp:include page="/WEB-INF/views/sample/adm/_cse-dispatch-modal.jsp"/>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
<script>
    (function () {
        'use strict';

        var REASON = ['다른서비스', 'Leave', 'Training', '통화불가', '근무시간 40시간 초과', '연장근무시간 11시간 초과', '기타'];

        // Available CSE List. 불가사유는 Dispatch 가 '불가', Remark 는 불가사유가 '기타' 일 때만 입력
        siemens.dataTable('#dispatchList', {
            url: '/sample/data/cse-dispatch',
            columns: [
                ['no', 'No'],
                ['nameKo', '이름(한글)'],
                ['role', 'Role'],
                ['nameEn', 'Name(ENG)'],
                ['pernr', 'Personnel No'],
                ['mobile', 'Mobile'],
                ['workHours', '근무시간'],
                ['overHours', '연장근무시간'],
                ['noti', 'Service (Noti)', { input: true, inputClass: 'inpNoti' }],
                ['dispatch', 'Dispatch', { select: ['완료', '불가'], blank: '선택', inputClass: 'selDispatch' }],
                ['reason', '불가사유', { select: REASON, blank: '선택', inputClass: 'selReason', disabled: function (r) { return r.dispatch !== '불가'; } }],
                ['remark', 'Remark', { input: true, inputClass: 'inpRemark', disabled: function (r) { return r.reason !== '기타'; } }]
            ],
            // 쓸 수 없게 된 항목은 값을 비운다
            onEdit: function (r) {
                if (r.dispatch !== '불가') r.reason = '';
                if (r.reason !== '기타') r.remark = '';
            }
        });

        // 장비 선택 팝업
        siemens.dataTable('#dispatchModalList', {
            url: '/sample/data/cse-dispatch-equip',
            paging: false,
            columns: [
                ['floc', 'End User FLOC KR'],
                ['equip', 'Equipment Name'],
                ['checked', 'Check', { width: '100px', render: function (v) { return v ? '<span class="btnCheck bi bi-check-lg"></span>' : ''; } }],
                [null, '선택', { width: '80px', defaultContent: '<button type="button" class="btn btn-sm btn-success" data-bs-dismiss="modal">선택</button>' }]
            ]
        });
    })();
</script>
</body>
</html>
