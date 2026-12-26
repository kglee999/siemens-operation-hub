<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%-- 724 CSE Dispatch History (CS Webtool operation/history/list.jsp). 724 CSE Dispatch 에서 저장한 이력.
     검색 / 엑셀은 모두, 수정은 Admin 만 (Dispatch724HistoryController). Admin 이 아니면 값만 보이고 수정 버튼이 없다 --%>
<sec:authorize access="principal.isAdmin()" var="editable"/>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/dispatch.css'/>">
    <title>724 CSE Dispatch History | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
        <div class="page-title">
            <h3>724 CSE Dispatch History</h3>
        </div>

        <form id="search-form" novalidate>
            <div class="x_panel">
                <div class="x_content">
                    <div class="siemens-row">
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-first-date">조회기간</label></div><div class="siemens-fg-field"><div class="input-group siemens-period"><span class="input-group-text"><i class="bi bi-calendar3"></i></span><input type="date" class="form-control" id="search-first-date" name="firstDate" value="<c:out value='${firstDate}'/>"><span class="input-group-text">~</span><input type="date" class="form-control" id="search-last-date" name="lastDate" value="<c:out value='${lastDate}'/>" aria-label="조회 종료일"></div></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-bl">BL</label></div><div class="siemens-fg-field">
                            <select class="form-select" id="search-bl" name="bl">
                                <option value="">전체</option>
                                <c:forEach var="item" items="${blList}"><option value="<c:out value='${item.name()}'/>"><c:out value="${item.name()}"/></option></c:forEach>
                            </select>
                        </div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-region">Region</label></div><div class="siemens-fg-field">
                            <select class="form-select" id="search-region" name="region">
                                <option value="">전체</option>
                                <c:forEach var="item" items="${regionList}"><option value="<c:out value='${item.code}'/>"><c:out value="${item.code}"/></option></c:forEach>
                            </select>
                        </div></div></div>
                    </div>
                    <div class="siemens-row">
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-func-loc">Functional Location</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-func-loc" name="funcLoc" placeholder="Functional Location 입력"></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-serial-no">Serial No</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-serial-no" name="serialNo" placeholder="Serial No 입력"></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-service-noti">Service(Noti)</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-service-noti" name="serviceNoti" placeholder="Noti 번호 입력"></div></div></div>
                    </div>
                    <div class="siemens-row">
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-cse-name">CSE Name</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-cse-name" name="cseName" placeholder="CSE 이름 입력"></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-pernr">Personnel No</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-pernr" name="pernr" placeholder="사번 입력"></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-dispatch">Dispatch</label></div><div class="siemens-fg-field">
                            <select class="form-select" id="search-dispatch" name="dispatch">
                                <option value="">전체</option>
                                <c:forEach var="item" items="${resultList}"><option><c:out value="${item.name}"/></option></c:forEach>
                                <c:forEach var="item" items="${managerResultList}"><option><c:out value="${item.name}"/></option></c:forEach>
                            </select>
                        </div></div></div>
                    </div>
                </div>
                <div class="x_content">
                    <div class="btn-row center">
                        <button class="btn btn-success" type="submit">검색하기</button>
                        <button class="btn btn-success" type="button" id="btn-history-excel">엑셀받기</button>
                        <button class="btn btn-dark" type="reset">초기화</button>
                    </div>
                </div>
            </div>
        </form>

        <div class="x_panel">
            <div class="x_content">
                <div class="table-responsive">
                    <table class="table table-striped jambo_table text-nowrap dispatch-history" id="history-list" data-editable="${editable}"></table>
                </div>
            </div>
        </div>
    </main>
</div>
<%-- 불가사유 선택값 (스크립트가 읽는다) --%>
<template id="history-reason-template"><c:forEach var="item" items="${reasonList}"><option><c:out value="${item.name}"/></option></c:forEach></template>
<script>
    (function () {
        'use strict';

        const render = siemens.dataTable.render;
        const listTable = document.getElementById('history-list');
        const editable = listTable.dataset.editable === 'true';
        const REASON = Array.from(document.getElementById('history-reason-template').content.children).map(function (option) { return option.textContent; });
        const RESULT = ['완료', '불가'];
        const MANAGER_RESULT = ['Escalation 완료', 'Escalation 불가'];

        // 묶음(Noti + 날짜 + 장비 정보)이 같은 이어지는 줄은 앞의 7개 열을 한 칸으로 합친다
        const GROUP_COLUMNS = 7;
        const GROUP_KEYS = ['date', 'bl', 'hospitalName', 'equipmentName', 'funcLoc', 'serialNo', 'serviceNoti'];

        function canReason(row) { return row.dispatch === '불가' || row.dispatch === 'Escalation 불가'; }
        function canRemark(row) { return row.dispatch === '완료' || row.dispatch === 'Escalation 불가' || (row.dispatch === '불가' && row.reason === '기타'); }

        // Manager 의 이력인지: 조회한 값으로 한 번만 정한다 (화면에서 완료 / 불가로 바꿔도 Escalation 값을 다시 고를 수 있게)
        function isEscalation(row) {
            if (row.escalation === undefined) row.escalation = MANAGER_RESULT.includes(row.dispatch);
            return row.escalation;
        }

        // Admin 이면 입력 칸, 아니면 값만
        function input(key, title, className, disabled) {
            return [key, title, editable ? { input: true, inputClass: className, disabled: disabled } : {}];
        }

        const columns = [
            ['date', 'Dispatch Date', { render: function (v) { return siemens.util.escapeHtml(siemens.util.nvl(v, '').replace(/^(\d{4})(\d{2})(\d{2})$/, '$1.$2.$3')); } }],
            ['bl', 'BL'],
            ['hospitalName', 'Hospital Name'],
            ['equipmentName', 'Equipment Name'],
            ['funcLoc', 'Functional Location'],
            ['serialNo', 'Serial No'],
            input('serviceNoti', 'Service(Noti)', 'history-noti'),
            ['seq', '순번'],
            input('cseName', 'CSE Name', 'history-cse'),
            input('pernr', 'Personnel No', 'history-pernr'),
            ['workHour', '근무시간'],
            ['extraHour', '연장근무시간'],
            ['dispatch', 'Dispatch', !editable ? {} : {
                // Manager 의 이력만 Escalation 값을 고를 수 있다
                render: function (v, type, row) {
                    return render.select(isEscalation(row) ? RESULT.concat(MANAGER_RESULT) : RESULT, { field: 'dispatch', label: 'Dispatch', className: 'history-dispatch' })(v, type, row);
                }
            }],
            ['reason', '불가사유', !editable ? {} : {
                // 지금 목록에 없는 예전 값도 그대로 보여 준다
                render: function (v, type, row) {
                    const list = v && !REASON.includes(v) ? REASON.concat(v) : REASON;
                    return render.select(list, { field: 'reason', label: '불가사유', className: 'history-reason', blank: '선택', disabled: function (r) { return !canReason(r); } })(v, type, row);
                }
            }],
            input('remark', 'Remark', 'history-remark', function (r) { return !canRemark(r); }),
            ['createdAt', 'Create Date'],
            ['createdByNm', 'Create by'],
            ['updatedByNm', 'Update by']
        ];
        if (editable) columns.push([null, '수정', { defaultContent: '<button type="button" class="btn btn-success btn-sm history-modify">수정</button>' }]);

        const table = siemens.dataTable(listTable, {
            url: '/dispatch724/history/list',
            serverPaging: true,
            form: '#search-form',
            columns: columns,
            drawCallback: function () { mergeCells(this.api()); },
            onEdit: function (row, key) {
                if (key === 'cseName') fillFromOther(row, 'cseName', 'pernr');
                if (key === 'pernr') fillFromOther(row, 'pernr', 'cseName');
                // 쓸 수 없게 된 항목은 값을 비운다
                if (!canReason(row)) row.reason = '';
                if (!canRemark(row)) row.remark = '';
            }
        });

        // 줄마다 칸 수가 같아야 하므로 나머지 줄의 칸은 지우지 않고 숨긴다. row.head: 묶음 첫 줄의 데이터 (보이는 Service(Noti) 입력 칸의 값)
        function mergeCells(api) {
            let first = null;
            api.rows({ page: 'current' }).every(function () {
                const row = this.data();
                const key = JSON.stringify(GROUP_KEYS.map(function (name) { return row[name]; }));
                const cells = Array.from(this.node().cells).slice(0, GROUP_COLUMNS);
                if (!first || first.key !== key) {
                    first = { key: key, row: row, cells: cells, count: 1 };
                } else {
                    first.count++;
                    first.cells.forEach(function (cell) { cell.rowSpan = first.count; });
                    cells.forEach(function (cell) { cell.hidden = true; });
                }
                row.head = first.row;
            });
        }

        // CSE Name 과 Personnel No 를 맞춘다: 목록의 다른 줄에 같은 사람이 있으면 그 값을 쓴다
        function fillFromOther(row, key, otherKey) {
            const value = row[key].trim();
            const other = value && table.rows().data().toArray().find(function (item) { return item !== row && item[key] === value; });
            if (!other) return;
            row[otherKey] = other[otherKey];
            const tr = table.row(function (index, item) { return item === row; }).node();
            tr.querySelector('[data-field="' + otherKey + '"]').value = siemens.util.nvl(row[otherKey], '');
        }

        // Service(Noti) 는 숫자만 (붙여넣기 포함)
        listTable.addEventListener('input', function (event) {
            if (event.target.matches('.history-noti')) event.target.value = event.target.value.replace(/[^0-9]/g, '');
        });

        listTable.addEventListener('click', async function (event) {
            const button = event.target.closest('.history-modify');
            if (!button) return;
            const row = table.row(button.closest('tr')).data();

            await siemens.fetch.postJson('/dispatch724/history/update', {
                idx: row.idx, serviceNoti: row.head.serviceNoti, cseName: row.cseName, pernr: row.pernr,
                dispatch: row.dispatch, reason: row.reason, remark: row.remark
            });
            await siemens.alert('수정되었습니다.');
            // 같은 Service(Noti) 일괄 변경과 정렬을 반영한다. 보던 페이지는 그대로
            table.ajax.reload(null, false);
        });

        document.getElementById('btn-history-excel').addEventListener('click', async function () {
            await siemens.excel.download('/dispatch724/history/excel', '#search-form');
        });
    })();
</script>
</body>
</html>
