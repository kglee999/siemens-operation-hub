<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- RUH Triggering (요청). 임시 데이터로 동작하고 저장은 아직 구현하지 않았다.
     순서: Triggering Date / Time → 장비 검색·선택 → UI Number 검색·선택 (UI Status 가 RTRA 여야 함) → 최종 확인 → 저장.
     저장하면 RUH Triggering List 로 넘어가고 CCC 로 메일이 발송된다 (서버 처리). --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <%-- 저장 확인 팝업(sched-confirm-*)은 My Schedule 등록 팝업과 같은 스타일을 쓴다 --%>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/egn-schedule.css'/>">
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/request.css'/>">
    <title>RUH Triggering | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <div class="page-title">
        <h3>RUH Triggering</h3>
    </div>

    <form id="ruhForm" onsubmit="return false;">
        <div class="x_panel">
            <%-- 라벨 + 입력칸 배치는 다른 메뉴의 검색 영역과 같고, 항목마다 한 줄씩 놓는다 --%>
            <div class="x_content ruh-form">
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="trigDate">Triggering Date</label></div><div class="siemens-fg-field">
                        <input type="date" class="form-control" id="trigDate" name="trigDate">
                    </div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="trigAm">Triggering Time</label></div><div class="siemens-fg-field"><div class="siemens-radio">
                        <div class="form-check form-check-inline">
                            <input class="form-check-input" type="radio" name="trigTime" id="trigAm" value="오전">
                            <label class="form-check-label" for="trigAm">오전</label>
                        </div>
                        <div class="form-check form-check-inline">
                            <input class="form-check-input" type="radio" name="trigTime" id="trigPm" value="오후">
                            <label class="form-check-label" for="trigPm">오후</label>
                        </div>
                    </div></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col siemens-col-2"><div class="siemens-fg"><div class="siemens-fg-label"><label>System Information</label></div><div class="siemens-fg-field">
                        <jsp:include page="/WEB-INF/views/sample/com/_equip-search.jsp">
                            <jsp:param name="id" value="ruhEquip"/>
                            <jsp:param name="extra" value="Srs Connection Level"/>
                            <jsp:param name="extraKey" value="ruhReady"/>
                            <jsp:param name="box" value="Y"/>
                            <jsp:param name="notFound" value="찾을 수 없는 번호입니다. 다시 확인해 주세요."/>
                        </jsp:include>
                    </div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col siemens-col-2"><div class="siemens-fg"><div class="siemens-fg-label"><label for="uiNumber">UI Selection</label></div><div class="siemens-fg-field">
                        <div class="input-group equip-search-input">
                            <span class="input-group-text">UI Number</span>
                            <input type="text" class="form-control" id="uiNumber" name="uiNumber" maxlength="20" placeholder="CT028/22/P">
                            <button type="button" class="btn btn-success" id="btnUiSearch">Search</button>
                        </div>
                        <%-- 선택한 장비와 입력한 UI Number 가 일치하는 목록. 검색 전에는 안내 문구 --%>
                        <div class="scroll-box mt-2" id="uiResult">
                            <table class="table jambo_table">
                                <thead>
                                <tr><th>Notification No</th><th>UI Number</th><th>UI Status</th><th>Check</th></tr>
                                </thead>
                                <tbody></tbody>
                            </table>
                        </div>
                    </div></div></div>
                </div>
            </div>
            <div class="x_content">
                <div class="btn-row center">
                    <button type="submit" class="btn btn-success">저장</button>
                    <button type="button" class="btn btn-dark" id="btnReset">초기화</button>
                </div>
            </div>
        </div>
    </form>

    <%-- 저장 확인 팝업: My Schedule 등록 팝업의 저장 확인과 같은 형식. 값은 저장을 누를 때 script 가 채운다 --%>
    <div class="modal" id="ruhConfirm" tabindex="-1" aria-labelledby="ruhConfirmTitle" aria-hidden="true" data-bs-backdrop="static">
        <div class="modal-dialog modal-dialog-centered modal-dialog-scrollable modal-sm sched-confirm-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="ruhConfirmTitle">저장 확인</h5>
                </div>
                <div class="modal-body">
                    <table class="table sched-confirm-table">
                        <tbody>
                            <tr><th scope="row">Triggering Date</th><td data-key="trigDate"></td></tr>
                            <tr><th scope="row">Triggering Time</th><td data-key="trigTime"></td></tr>
                            <tr><th scope="row">Hospital Name</th><td data-key="hospital"></td></tr>
                            <tr><th scope="row">Equipment Name</th><td data-key="equip"></td></tr>
                            <tr><th scope="row">Functional Location</th><td data-key="fl"></td></tr>
                            <tr><th scope="row">Serial No</th><td data-key="sn"></td></tr>
                            <tr><th scope="row">Srs Connection Level</th><td data-key="ruhReady"></td></tr>
                            <tr><th scope="row">Noti. No</th><td data-key="notiNo"></td></tr>
                            <tr><th scope="row">UI Number</th><td data-key="uiNumber"></td></tr>
                            <tr><th scope="row">UI Status</th><td data-key="uiStatus"></td></tr>
                        </tbody>
                    </table>
                    <p class="sched-confirm-question">저장하시겠습니까?</p>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-success" id="btnConfirm">저장</button>
                    <button type="button" class="btn btn-dark" data-bs-dismiss="modal">취소</button>
                </div>
            </div>
        </div>
    </div>
    </main>
</div>
<script>
    (function () {
        'use strict';

        // 샘플 UI 목록 (장비의 Functional Location 기준). 실제로는 Search 때 서버에서 조회한다
        const UI_LIST = [
            { fl: '728-106384', notiNo: '999005639105', uiNumber: 'CT002/26/P', status: 'RTRA' },
            { fl: '728-106384', notiNo: '999005639230', uiNumber: 'CT028/22/P', status: 'OPEN' },
            { fl: '728-106555', notiNo: '999005640018', uiNumber: 'CT003/25/R', status: 'RTRA' }
        ];

        const esc = siemens.util.escapeHtml;
        const form = document.getElementById('ruhForm');
        const equip = equipSearch('ruhEquip');
        const uiBody = document.querySelector('#uiResult tbody');
        const confirmModal = document.getElementById('ruhConfirm');
        let uiFound = [];

        function resetUi() {
            uiFound = [];
            uiBody.innerHTML = `<tr><td colspan="4" class="equip-empty">장비를 선택한 뒤 UI Number를 검색해 주세요.</td></tr>`;
        }

        // 선택한 장비와 UI Number 가 일치하는 목록
        function searchUi() {
            const e = equip.value();
            if (!e) return siemens.alert('장비를 먼저 검색해서 선택하세요.');
            const v = form.elements.uiNumber.value.trim().toUpperCase();
            uiFound = UI_LIST.filter(function (u) { return u.fl === e.fl && u.uiNumber === v; });
            if (!v || !uiFound.length) {
                resetUi();
                return siemens.alert('찾을 수 없는 번호입니다. 다시 확인해 주세요.');
            }
            uiBody.innerHTML = uiFound.map(function (u, i) {
                const checked = uiFound.length === 1 ? 'checked' : '';
                return `
                    <tr>
                        <td>\${esc(u.notiNo)}</td>
                        <td>\${esc(u.uiNumber)}</td>
                        <td>\${esc(u.status)}</td>
                        <td><input class="form-check-input" type="radio" name="uiPick" value="\${i}" \${checked} aria-label="선택"></td>
                    </tr>`;
            }).join('');
        }
        document.getElementById('btnUiSearch').addEventListener('click', searchUi);
        siemens.form.onEnter(form.elements.uiNumber, searchUi);
        // 장비를 바꾸면 앞 장비로 찾은 UI 목록은 비운다
        document.getElementById('ruhEquip').addEventListener('change', resetUi);
        resetUi();

        function reset() {
            form.reset();
            equip.reset();
            resetUi();
        }
        document.getElementById('btnReset').addEventListener('click', reset);

        form.addEventListener('submit', function () {
            const date = form.elements.trigDate.value;
            const time = form.querySelector('[name=trigTime]:checked');
            const e = equip.value();
            const picked = uiBody.querySelector('input:checked');
            if (!date) return siemens.alert('Triggering Date를 선택하세요.');
            if (!time) return siemens.alert('Triggering Time을 선택하세요.');
            if (!e) return siemens.alert('장비를 검색해서 선택하세요.');
            if (!picked) return siemens.alert('UI Number를 검색해서 선택하세요.');

            const ui = uiFound[picked.value];
            if (ui.status !== 'RTRA') return siemens.alert('Remote Transferred(RTRA) 상태가 아닙니다. (요청불가)');

            // 최종 확인 팝업
            const values = {
                trigDate: date, trigTime: time.value, hospital: e.hospital, equip: e.equip, fl: e.fl, sn: e.sn, ruhReady: e.ruhReady,
                notiNo: ui.notiNo, uiNumber: ui.uiNumber, uiStatus: ui.status
            };
            confirmModal.querySelectorAll('[data-key]').forEach(function (td) { td.textContent = values[td.dataset.key]; });
            siemens.modal.show(confirmModal);
        });

        // 팝업의 저장. 실제 화면은 여기서 서버에 저장한다 (취소는 입력한 값을 그대로 두고 닫는다)
        document.getElementById('btnConfirm').addEventListener('click', function () {
            siemens.modal.close(confirmModal);
            reset();
            siemens.alert('RUH Triggering을 요청했습니다.');
        });
    })();
</script>
</body>
</html>
