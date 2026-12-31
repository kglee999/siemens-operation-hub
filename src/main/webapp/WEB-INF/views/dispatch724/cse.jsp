<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%-- 724 CSE Dispatch (CS Webtool operation/dispatch/list.jsp).
     장비 조회 → Available CSE List → Service (Noti) 와 연락 결과(Dispatch)를 넣고 저장 → 724 CSE Dispatch History.
     조회는 모두, 저장은 Admin 만 (Dispatch724CseController). Admin 이 아니면 입력 칸이 막히고 저장하기 / Retry Dispatch 가 보이지 않는다 --%>
<sec:authorize access="principal.isAdmin()" var="editable"/>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/dispatch.css'/>">
    <script src="<c:url value='/assets/js/real-time.js'/>"></script>
    <title>724 CSE Dispatch | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
        <div class="page-title">
            <h3>724 CSE Dispatch</h3>
        </div>

        <form id="search-form" novalidate>
            <table class="table jambo_table cse-search-table">
                <tbody>
                <tr>
                    <th><label for="search-func-loc">Functional Location</label></th>
                    <td><input type="text" name="funcLoc" id="search-func-loc" class="form-control cse-edit-input" autocomplete="off"></td>
                </tr>
                <tr>
                    <th><label for="search-serial-no">Serial No</label></th>
                    <td><input type="text" name="serialNo" id="search-serial-no" class="form-control cse-edit-input" autocomplete="off"></td>
                </tr>
                <tr><th>Hospital Name</th><td><span id="equipment-hospital-name" class="cse-search-text"></span></td></tr>
                <tr><th>Equipment Name</th><td><span id="equipment-name" class="cse-search-text"></span></td></tr>
                <tr><th>Modality</th><td><span id="equipment-bl" class="cse-search-text"></span></td></tr>
                <tr><th>Dispatch</th><td><span id="equipment-dispatch-type" class="cse-search-text"></span></td></tr>
                </tbody>
            </table>
            <div class="cse-search-btn-area">
                <button type="submit" class="btn btn-primary btn-cse-search"><i class="bi bi-search"></i> SEARCH</button>
            </div>
        </form>

        <%-- Dispatch 방식 안내 --%>
        <div class="dispatch-guide">
            <div><strong>Rotation</strong>: 순번에 따라 CSE에게 순차적으로 연락하는 방식(근무시간, 연장근무시간 및 real-time monitor 확인 필요)</div>
            <div><strong>Responsible CSE</strong>: 지정된 당일 당직 CSE에게 연락하는 방식</div>
            <div><strong>1st CSE</strong>: SAP에 등록된 1st CSE → 2nd CSE 순으로 연락하는 방식(근무시간, 연장근무시간 및 real-time monitor 확인 필요)</div>
        </div>

        <div class="btn-row end align-items-center">
            <h4 class="available-cse-title">Available CSE List</h4>
            <button type="button" class="btn btn-success" id="btn-real-time">Real-time Monitor</button>
            <c:if test="${editable}">
                <button type="button" class="btn btn-success" id="btn-retry">Retry Dispatch</button>
                <button type="button" class="btn btn-success" id="btn-save">저장하기</button>
            </c:if>
        </div>

        <div class="x_panel">
            <div class="x_content">
                <div class="table-responsive">
                    <%-- data-date: Dispatch Date (운영일). 저장할 때 서버의 운영일과 비교한다 --%>
                    <table class="table table-striped jambo_table text-nowrap dispatch-list" id="dispatch-list" data-date="<c:out value='${today}'/>" data-editable="${editable}">
                        <thead>
                        <tr>
                            <th>순번</th><th>이름(한글)</th><th>Role</th><th>Name(ENG)</th><th>Personnel No</th><th>Mobile</th>
                            <th>근무시간</th><th>연장근무시간</th><th>Service (Noti)</th><th>Dispatch</th><th>불가사유</th><th>Remark</th>
                        </tr>
                        </thead>
                        <tbody id="dispatch-rows"></tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>
</div>

<%-- 한 사람의 줄. Service (Noti) 는 첫 줄에만 입력하고 나머지 줄은 그 값을 보여 준다 --%>
<template id="dispatch-row-template">
    <tr>
        <td data-text="no"></td><td data-text="korName"></td><td data-text="roleNm"></td><td data-text="name"></td><td data-text="pernr"></td><td data-text="mobile"></td>
        <td data-text="workHour"></td><td data-text="extraHour"></td>
        <td><input type="text" class="form-control form-control-sm dispatch-noti" maxlength="20" inputmode="numeric" autocomplete="off" aria-label="Service (Noti)"><span class="dispatch-noti-text"></span></td>
        <td><select class="form-select form-select-sm dispatch-result" data-key="dispatch" aria-label="Dispatch">
            <option value="">선택</option>
            <c:forEach var="item" items="${resultList}"><option value="<c:out value='${item.name}'/>"><c:out value="${item.name}"/></option></c:forEach>
        </select></td>
        <td><select class="form-select form-select-sm dispatch-reason" data-key="reason" aria-label="불가사유">
            <option value="">선택</option>
            <c:forEach var="item" items="${reasonList}"><option value="<c:out value='${item.name}'/>"><c:out value="${item.name}"/></option></c:forEach>
        </select></td>
        <td><input type="text" class="form-control form-control-sm dispatch-remark" data-key="remark" maxlength="1000" autocomplete="off" aria-label="Remark"></td>
    </tr>
</template>
<%-- Manager 줄의 Dispatch 선택값 --%>
<template id="dispatch-manager-template">
    <option value="">선택</option>
    <c:forEach var="item" items="${managerResultList}"><option value="<c:out value='${item.name}'/>"><c:out value="${item.name}"/></option></c:forEach>
</template>

<%-- 장비 선택 (같은 Functional Location / Serial No 의 장비가 여러 건일 때) --%>
<div class="modal" id="equipment-modal" tabindex="-1" aria-labelledby="equipment-modal-title" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-dialog-scrollable">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title" id="equipment-modal-title">장비 선택 <small class="text-navy">장비를 선택하시면 병원명이 자동으로 입력됩니다.</small></h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <table class="table table-bordered cse-modal-table">
                    <thead><tr><th>End User FLOC KR</th><th>Equipment Name</th><th>Serial No</th><th>선택</th></tr></thead>
                    <tbody id="equipment-rows"></tbody>
                </table>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
            </div>
        </div>
    </div>
</div>
<script>
    (function () {
        'use strict';

        const esc = siemens.util.escapeHtml;
        const form = document.getElementById('search-form');
        const listTable = document.getElementById('dispatch-list');
        const rowsBox = document.getElementById('dispatch-rows');
        const equipmentModal = document.getElementById('equipment-modal');
        const editable = listTable.dataset.editable === 'true';

        // 고른 장비, 모든 줄에 같은 Service (Noti), 줄 목록 (서버가 준 사람 + dispatch / reason / remark)
        let equipment = null;
        let noti = '';
        let rows = [];

        // ---------------------------------------------------------------- 목록 그리기

        function showMessage(text) {
            rowsBox.innerHTML = `<tr><td colspan="12">\${esc(text)}</td></tr>`;
        }

        // 불가사유: 일반 줄의 "불가" 일 때만. Remark: 완료, 불가사유가 기타, Manager 의 Escalation 불가
        function canReason(row) { return !row.manager && row.dispatch === '불가'; }
        function canRemark(row) {
            return row.manager ? row.dispatch === 'Escalation 불가' : row.dispatch === '완료' || (row.dispatch === '불가' && row.reason === '기타');
        }

        // 줄의 입력 칸을 값과 맞춘다. 쓸 수 없게 된 칸은 비운다
        function syncRow(tr, row) {
            if (!noti) row.dispatch = '';
            if (!canReason(row)) row.reason = '';
            if (!canRemark(row)) row.remark = '';

            const enabled = { dispatch: noti !== '', reason: canReason(row), remark: canRemark(row) };
            tr.querySelectorAll('[data-key]').forEach(function (field) {
                field.value = row[field.dataset.key];
                field.disabled = !editable || !enabled[field.dataset.key];
            });
            tr.querySelector('.dispatch-noti-text').textContent = tr.rowIndex === 1 ? '' : noti;
        }

        function render() {
            const template = document.getElementById('dispatch-row-template');
            const nodes = rows.map(function (row, index) {
                const tr = template.content.firstElementChild.cloneNode(true);
                const texts = Object.assign({}, row, { no: index + 1, workHour: row.workHour.toFixed(1), extraHour: row.extraHour.toFixed(1) });

                tr.querySelectorAll('[data-text]').forEach(function (cell) { cell.textContent = siemens.util.nvl(texts[cell.dataset.text], ''); });
                tr.querySelector('[data-text="workHour"]').classList.toggle('hour-over', row.workHour >= 40);
                tr.querySelector('[data-text="extraHour"]').classList.toggle('hour-over', row.extraHour >= 11);
                tr.classList.toggle('manager-row', row.manager);
                if (row.manager) tr.querySelector('.dispatch-result').replaceChildren(document.getElementById('dispatch-manager-template').content.cloneNode(true));

                const notiInput = tr.querySelector('.dispatch-noti');
                if (index === 0) {
                    notiInput.value = noti;
                    notiInput.disabled = !editable;
                } else {
                    notiInput.remove();
                }
                return tr;
            });
            rowsBox.replaceChildren(...nodes);
            nodes.forEach(function (tr, index) { syncRow(tr, rows[index]); });
        }

        rowsBox.addEventListener('input', function (event) {
            if (!event.target.matches('.dispatch-noti')) return;
            // 숫자만 (붙여넣기 포함)
            noti = event.target.value.replace(/[^0-9]/g, '');
            if (event.target.value !== noti) event.target.value = noti;
            Array.from(rowsBox.rows).forEach(function (tr, index) { syncRow(tr, rows[index]); });
        });

        rowsBox.addEventListener('change', function (event) {
            const key = event.target.dataset.key;
            if (!key) return;
            const tr = event.target.closest('tr');
            const row = rows[tr.sectionRowIndex];
            row[key] = event.target.value.trim();
            syncRow(tr, row);
        });

        // ---------------------------------------------------------------- 장비 조회

        function clearEquipment() {
            equipment = null;
            noti = '';
            rows = [];
            ['equipment-hospital-name', 'equipment-name', 'equipment-bl', 'equipment-dispatch-type'].forEach(function (id) { document.getElementById(id).textContent = ''; });
            showMessage('장비를 조회하면 엔지니어 목록이 표시됩니다.');
        }

        // 장비가 정해지면 정보를 채우고 연락할 사람을 조회한다
        async function selectEquipment(item) {
            clearEquipment();
            form.elements.funcLoc.value = siemens.util.nvl(item.funcLoc, '');
            form.elements.serialNo.value = siemens.util.nvl(item.serialNo, '');
            document.getElementById('equipment-hospital-name').textContent = siemens.util.nvl(item.hospitalName, '');
            document.getElementById('equipment-name').textContent = siemens.util.nvl(item.equipmentName, '');
            document.getElementById('equipment-bl').textContent = siemens.util.nvl(item.bl, '');

            const response = await siemens.fetch.get('/dispatch724/cse/engineer', { equipmentNo: item.equipmentNo });

            equipment = item;
            document.getElementById('equipment-dispatch-type').textContent = response.data.dispatchType;
            rows = response.data.list.map(function (engineer) { return Object.assign(engineer, { dispatch: '', reason: '', remark: '' }); });
            if (rows.length) render();
            else showMessage('조회된 엔지니어가 없습니다.');
        }

        form.addEventListener('submit', async function (event) {
            event.preventDefault();
            const params = siemens.form.toObject(form);
            if (!params.funcLoc.trim() && !params.serialNo.trim()) {
                await siemens.alert('Functional Location 또는 Serial No 를 입력하세요.');
                return;
            }

            const list = (await siemens.fetch.get('/dispatch724/cse/equipment', params)).data;
            if (list.length === 0) {
                clearEquipment();
                await siemens.alert('조회된 장비가 없습니다.');
                return;
            }
            if (list.length === 1) {
                await selectEquipment(list[0]);
                return;
            }

            // 여러 건이면 고르게 한다
            const box = document.getElementById('equipment-rows');
            box.innerHTML = list.map(function (item) {
                return `
                    <tr>
                        <td>\${esc(item.hospitalName)}</td>
                        <td>\${esc(item.equipmentName)}</td>
                        <td>\${esc(item.serialNo)}</td>
                        <td><button type="button" class="btn btn-sm btn-success">선택</button></td>
                    </tr>`;
            }).join('');
            box.onclick = async function (e) {
                if (!e.target.closest('button')) return;
                siemens.modal.close(equipmentModal);
                await selectEquipment(list[e.target.closest('tr').sectionRowIndex]);
            };
            await siemens.modal.stack(equipmentModal);
        });

        // ---------------------------------------------------------------- 버튼

        // 목록에 있는 사람들의 그 날 일정을 팝업창으로 본다
        document.getElementById('btn-real-time').addEventListener('click', async function () {
            if (!rows.length) {
                await siemens.alert('엔지니어 목록을 먼저 조회하세요.');
                return;
            }
            siemens.realtime.open(listTable.dataset.date, rows.map(function (row) { return row.pernr; }));
        });

        if (editable) {
            // 통화불가인 CSE 를 새 순번으로 다시 넣는다 (Manager 는 항상 마지막). 이미 다시 넣은 줄은 건너뛴다
            document.getElementById('btn-retry').addEventListener('click', async function () {
                if (!rows.length) {
                    await siemens.alert('엔지니어 목록을 먼저 조회하세요.');
                    return;
                }
                const targets = rows.filter(function (row) { return !row.manager && !row.retried && row.dispatch === '불가' && row.reason === '통화불가'; });
                if (!targets.length) {
                    await siemens.alert('불가사유가 "통화불가" 인 CSE 가 없습니다.');
                    return;
                }

                const added = targets.map(function (row) {
                    const copy = Object.assign({}, row, { dispatch: '', reason: '', remark: '' });
                    row.retried = true;
                    return copy;
                });
                const managerIndex = rows.findIndex(function (row) { return row.manager; });
                rows.splice(managerIndex < 0 ? rows.length : managerIndex, 0, ...added);
                render();
            });

            // 저장: Dispatch 를 고른 줄만 이력으로 등록한다
            document.getElementById('btn-save').addEventListener('click', async function () {
                const targets = rows.filter(function (row) { return row.dispatch; });
                const noReason = rows.findIndex(function (row) { return canReason(row) && !row.reason; });
                const message = !equipment ? '장비를 먼저 조회하세요.'
                    : !noti ? 'Service (Noti) 를 입력하세요.'
                    : noReason >= 0 ? '순번 ' + (noReason + 1) + ' : 불가사유를 선택하세요.'
                    : !targets.length ? 'Dispatch 를 선택한 행이 없습니다.' : '';
                if (message) {
                    await siemens.alert(message);
                    return;
                }

                const duplicated = (await siemens.fetch.get('/dispatch724/cse/noti-check', { serviceNoti: noti })).data;
                if (!await siemens.confirm(duplicated ? '동일한 노티 번호가 있습니다.\n진행하시겠습니까?' : '저장하시겠습니까?')) return;

                await siemens.fetch.postJson('/dispatch724/cse/save', {
                    equipmentNo: equipment.equipmentNo,
                    date: listTable.dataset.date,
                    serviceNoti: noti,
                    list: targets.map(function (row) {
                        return {
                            pernr: row.pernr, korName: row.korName, manager: row.manager, workHour: row.workHour, extraHour: row.extraHour,
                            dispatch: row.dispatch, reason: row.reason, remark: row.remark
                        };
                    })
                });
                form.reset();
                clearEquipment();
                await siemens.alert('저장되었습니다.');
            });
        }

        clearEquipment();
    })();
</script>
</body>
</html>
