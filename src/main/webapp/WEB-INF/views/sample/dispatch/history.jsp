<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- CSE Dispatch > Dispatch History 퍼블. 샘플 데이터만 표시하는 정적 화면.
     - Available CSE Search 에서 저장한 건이 쌓인다. 월 단위 조회, 모든 열은 열 제목의 ▼ 로 거른다.
     - 삭제는 없다. 행을 누르면 수정 팝업이 열린다 (Overtime / Working Hours / Office Hours 는 저장한 때의 값이라 고칠 수 없다). --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/egn-schedule.css'/>">
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/dispatch.css'/>">
    <title>Dispatch History | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <div class="page-title">
        <h3>Dispatch History</h3>
    </div>

    <div class="x_panel">
        <div class="x_content">
            <div class="ts-date-nav mb-0" id="date-nav">
                <button type="button" class="ts-date-btn" data-nav="prev" aria-label="이전 달"><i class="bi bi-caret-left-fill"></i></button>
                <label class="ts-date" for="base-month">
                    <span>2026년 5월</span>
                    <input type="month" id="base-month" value="2026-05" aria-label="조회 월">
                </label>
                <button type="button" class="ts-date-btn" data-nav="next" aria-label="다음 달"><i class="bi bi-caret-right-fill"></i></button>
            </div>
        </div>
    </div>

    <div class="btn-row end ts-list-bar">
        <span class="ts-count">총 <strong id="history-count">0</strong>건</span>
        <button type="button" class="btn btn-success" id="btn-excel">엑셀 다운로드</button>
    </div>
    <div class="x_panel">
        <div class="x_content">
            <table class="table table-striped jambo_table cse-history-list" id="history-list"></table>
        </div>
    </div>

    <%-- 수정 팝업 --%>
    <div class="modal" id="history-modal" tabindex="-1" aria-labelledby="history-modal-title" aria-hidden="true" data-bs-backdrop="static">
        <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">
            <form class="modal-content" id="history-form" novalidate>
                <div class="modal-header">
                    <h5 class="modal-title" id="history-modal-title">Dispatch History 수정</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
                </div>
                <div class="modal-body cse-history-form">
                    <div class="siemens-row">
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="history-form-visit-date">Visit Date</label></div><div class="siemens-fg-field"><input type="date" class="form-control" id="history-form-visit-date" name="visitDate"></div></div></div>
                    </div>
                    <%-- Functional Location ↔ Serial No, CSE Name ↔ Personnel No 는 한쪽을 고치면 다른 쪽이 자동으로 바뀐다 --%>
                    <div class="siemens-row">
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="history-form-fl">Functional Location</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="history-form-fl" name="fl" maxlength="20" autocomplete="off"></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="history-form-sn">Serial No</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="history-form-sn" name="sn" maxlength="20" autocomplete="off"></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="history-form-hospital">Hospital Name</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="history-form-hospital" name="hospital" readonly></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="history-form-equip">Equipment Name</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="history-form-equip" name="equip" readonly></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="history-form-cse">CSE Name</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="history-form-cse" name="cse" maxlength="50" autocomplete="off"></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="history-form-pernr">Personnel No</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="history-form-pernr" name="pernr" maxlength="10" autocomplete="off"></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="history-form-overtime">Overtime</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="history-form-overtime" name="overtime" readonly></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="history-form-work-hours">Working Hours</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="history-form-work-hours" name="workHours" readonly></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="history-form-office-hours">Office Hours</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="history-form-office-hours" name="officeHours" readonly></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="history-form-noti">Service (Noti)</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="history-form-noti" name="noti" maxlength="50"></div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="history-form-dispatch">Dispatch</label></div><div class="siemens-fg-field">
                            <select class="form-select" id="history-form-dispatch" name="dispatch">
                                <option>완료</option>
                                <option>불가</option>
                                <option>취소</option>
                            </select>
                        </div></div></div>
                        <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="history-form-reason">불가사유</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="history-form-reason" name="reason" maxlength="200"></div></div></div>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="submit" class="btn btn-success">저장</button>
                    <button type="button" class="btn btn-dark" data-bs-dismiss="modal">취소</button>
                </div>
            </form>
        </div>
    </div>
    </main>
</div>
<script>
    (function () {
        'use strict';

        const EDIT_FIELDS = ['visitDate', 'hospital', 'equip', 'fl', 'sn', 'cse', 'pernr', 'noti', 'dispatch', 'reason'];

        const baseMonth = document.getElementById('base-month');
        const form = document.getElementById('history-form');
        const fields = form.elements;
        const modal = bootstrap.Modal.getOrCreateInstance('#history-modal');
        let editing = null;   // 수정 중인 행
        let valid = {};       // 팝업의 마지막으로 맞았던 장비 / CSE 값

        const table = siemens.dataTable('#history-list', {
            url: '/sample/data/dispatch-cse-history',
            count: '#history-count',
            scroll: 560,
            filter: true,
            empty: 'Dispatch 내역이 없습니다.',
            columns: [
                ['visitDate', 'Visit Date'], ['hospital', 'Hospital Name'], ['equip', 'Equipment Name'], ['fl', 'Functional Location'], ['sn', 'Serial No'],
                ['cse', 'CSE Name'], ['pernr', 'Personnel No'], ['overtime', 'Overtime'], ['workHours', 'Working Hours'], ['officeHours', 'Office Hours'],
                ['noti', 'Service (Noti)'], ['dispatch', 'Dispatch'], ['reason', '불가사유'],
                ['updateDate', 'Update Date'], ['updateTime', 'Update Time'], ['updateBy', 'Update by']
            ],
            onRowClick: function (row) {
                editing = row;
                valid = Object.assign({}, row);
                EDIT_FIELDS.concat('overtime', 'workHours', 'officeHours').forEach(function (name) { fields[name].value = row[name]; });
                syncReason();
                modal.show();
            }
        });

        // ----- 조회 월 -----
        table.search.fixed('month', function (text, r) { return r.visitDate.substring(0, 7) === baseMonth.value; });
        siemens.dateNav('#date-nav', { onChange: function () { table.draw(); } });
        table.draw();

        // ----- 수정 -----
        // 불가사유는 Dispatch 가 '불가' 일 때만 입력
        function syncReason() {
            siemens.form.enable(fields.reason, fields.dispatch.value === '불가');
        }
        fields.dispatch.addEventListener('change', syncReason);

        // 번호(이름)를 고치면 짝이 되는 칸을 채운다. 없는 값이면 고치기 전으로 되돌린다.
        // 샘플은 목록에 있는 장비 / CSE 에서 찾는다. 실제로는 서버에서 조회한다
        function mapFields(key, names) {
            fields[key].addEventListener('change', function () {
                const value = fields[key].value.trim();
                const found = table.rows().data().toArray().find(function (r) { return r[key] === value; });
                if (!found) {
                    fields[key].value = valid[key];
                    siemens.alert('찾을 수 없는 값입니다. 다시 확인해 주세요.');
                    return;
                }
                names.forEach(function (name) {
                    fields[name].value = found[name];
                    valid[name] = found[name];
                });
            });
        }
        mapFields('fl', ['fl', 'sn', 'hospital', 'equip']);
        mapFields('sn', ['fl', 'sn', 'hospital', 'equip']);
        mapFields('cse', ['cse', 'pernr']);
        mapFields('pernr', ['cse', 'pernr']);

        form.addEventListener('submit', async function (event) {
            event.preventDefault();
            if (!fields.visitDate.value) return siemens.alert('Visit Date를 선택하세요.');
            if (!fields.noti.value.trim()) return siemens.alert('Service (Noti)를 입력하세요.');
            if (fields.dispatch.value === '불가' && !fields.reason.value.trim()) return siemens.alert('불가사유를 입력하세요.');
            if (!await siemens.confirm('저장하시겠습니까?')) return;

            // 샘플은 화면의 목록만 바꾼다. 실제 화면은 서버에 저장한 뒤 다시 조회한다 (Update by 는 로그인 사용자)
            EDIT_FIELDS.forEach(function (name) { editing[name] = fields[name].value.trim(); });
            editing.updateDate = siemens.util.today('yyyy-MM-dd');
            editing.updateTime = siemens.util.today('HH:mm');
            await siemens.alert('저장했습니다.');
            modal.hide();
            table.rows().invalidate().draw(false);
        });
    })();
</script>
</body>
</html>
