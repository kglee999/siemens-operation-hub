<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- RUH Triggering (요청) 퍼블. 샘플 데이터로만 동작하는 정적 화면.
     순서: Triggering Date / Time → 장비 검색·선택 → UI Number 검색·선택 (UI Status 가 RTRA 여야 함) → 최종 확인 → 저장.
     저장하면 RUH Triggering List 로 넘어가고 CCC 로 메일이 발송된다 (서버 처리). --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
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
            <div class="x_content req-form req-page">
                <div class="req-row">
                    <div class="req-label"><label for="trigDate">Triggering Date</label></div>
                    <div class="req-field">
                        <input type="date" class="form-control req-date" id="trigDate" name="trigDate">
                    </div>
                </div>
                <div class="req-row">
                    <div class="req-label">Triggering Time</div>
                    <div class="req-field siemens-radio">
                        <div class="form-check form-check-inline">
                            <input class="form-check-input" type="radio" name="trigTime" id="trigAm" value="오전">
                            <label class="form-check-label" for="trigAm">오전</label>
                        </div>
                        <div class="form-check form-check-inline">
                            <input class="form-check-input" type="radio" name="trigTime" id="trigPm" value="오후">
                            <label class="form-check-label" for="trigPm">오후</label>
                        </div>
                    </div>
                </div>
                <div class="req-row">
                    <div class="req-label">장비 선택</div>
                    <div class="req-field">
                        <jsp:include page="/WEB-INF/views/sample/com/_equip-search.jsp">
                            <jsp:param name="id" value="ruhEquip"/>
                            <jsp:param name="extra" value="RUH Ready"/>
                            <jsp:param name="extraKey" value="ruhReady"/>
                            <jsp:param name="notFound" value="찾을 수 없는 번호입니다. 다시 확인해 주세요."/>
                        </jsp:include>
                    </div>
                </div>
                <div class="req-row">
                    <div class="req-label"><label for="uiNumber">UI Number</label></div>
                    <div class="req-field">
                        <div class="input-group equip-search-input">
                            <input type="text" class="form-control" id="uiNumber" name="uiNumber" maxlength="20" placeholder="CT028/22/P">
                            <button type="button" class="btn btn-success" id="btnUiSearch">Search</button>
                        </div>
                        <div class="scroll-box mt-2" id="uiResult" hidden>
                            <table class="table jambo_table">
                                <thead>
                                <tr><th>Notification No</th><th>UI Number</th><th>UI Status</th><th>Check</th></tr>
                                </thead>
                                <tbody></tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
            <div class="x_content">
                <div class="btn-row center">
                    <button type="button" class="btn btn-default" id="btnReset">초기화</button>
                    <button type="submit" class="btn btn-success">확인</button>
                </div>
            </div>
        </div>
    </form>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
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
        const uiResult = document.getElementById('uiResult');
        const uiBody = uiResult.querySelector('tbody');
        let uiFound = [];

        function resetUi() {
            uiFound = [];
            uiBody.innerHTML = '';
            uiResult.hidden = true;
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
                return '<tr><td>' + esc(u.notiNo) + '</td><td>' + esc(u.uiNumber) + '</td><td>' + esc(u.status) + '</td>' +
                    '<td><input class="form-check-input" type="radio" name="uiPick" value="' + i + '"' + (uiFound.length === 1 ? ' checked' : '') + ' aria-label="선택"></td></tr>';
            }).join('');
            uiResult.hidden = false;
        }
        document.getElementById('btnUiSearch').addEventListener('click', searchUi);
        siemens.form.onEnter(form.elements.uiNumber, searchUi);

        function reset() {
            form.reset();
            equip.reset();
            resetUi();
        }
        document.getElementById('btnReset').addEventListener('click', reset);

        form.addEventListener('submit', async function () {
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

            const summary = ['Triggering Date : ' + date + ' ' + time.value, 'Hospital Name : ' + e.hospital, 'Equipment Name : ' + e.equip,
                'Functional Location : ' + e.fl, 'Serial No : ' + e.sn, 'RUH Ready : ' + e.ruhReady, 'Noti. No : ' + ui.notiNo,
                'UI Number : ' + ui.uiNumber, 'UI Status : ' + ui.status, '', '저장하시겠습니까?'].join('\n');
            if (!await siemens.confirm(summary)) return;

            reset();
            siemens.toast('RUH Triggering을 요청했습니다.', 'success');
        });
    })();
</script>
</body>
</html>
