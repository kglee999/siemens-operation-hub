<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- CSE Dispatch > Available CSE Search. 임시 데이터로 동작하고 저장은 아직 구현하지 않았다. 화면 구성은 724 CSE Dispatch 와 같다.
     순서: Visit Date + 장비(Functional Location 또는 Serial No) 검색 → 배정 가능한 CSE 목록 → Service (Noti) / Dispatch / 불가사유 입력 → 저장.
     - 배정 가능한 CSE: 장비의 Area 로 찾은 Region / Sub Region 과 Material No 가 같고, Skill Dashboard 의 Dispatch 가 Yes 이며, PM/TS 가 PM 또는 TS 인 사람.
     - 저장하면 입력한 줄만 Dispatch History 로 넘어간다 (서버 처리). --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/dispatch.css'/>">
    <script src="<c:url value='/assets/js/real-time.js'/>"></script>
    <title>Available CSE Search | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <div class="page-title">
        <h3>Available CSE Search</h3>
    </div>

    <form id="search-form" novalidate>
        <table class="table jambo_table cse-search-table">
            <tbody>
            <tr>
                <th><label for="search-visit-date">Visit Date</label></th>
                <td><input type="date" name="visitDate" id="search-visit-date" class="form-control cse-edit-input"></td>
            </tr>
            <tr>
                <th><label for="search-fl">Functional Location</label></th>
                <td><input type="text" name="fl" id="search-fl" class="form-control cse-edit-input" maxlength="20" autocomplete="off"></td>
            </tr>
            <tr>
                <th><label for="search-sn">Serial No</label></th>
                <td><input type="text" name="sn" id="search-sn" class="form-control cse-edit-input" maxlength="20" autocomplete="off"></td>
            </tr>
            <%-- 장비를 찾으면 자동으로 채운다 --%>
            <tr><th>Hospital Name</th><td><span id="equip-hospital" class="cse-search-text"></span></td></tr>
            <tr><th>Equipment Name</th><td><span id="equip-name" class="cse-search-text"></span></td></tr>
            </tbody>
        </table>
        <div class="cse-search-btn-area">
            <button type="submit" class="btn btn-primary btn-cse-search"><i class="bi bi-search"></i> SEARCH</button>
        </div>
    </form>

    <div class="btn-row end align-items-center">
        <h4 class="available-cse-title">Available CSE List</h4>
        <button type="button" class="btn btn-success" id="btn-real-time">Real-time Monitor</button>
        <button type="button" class="btn btn-success" id="btn-save">저장하기</button>
    </div>
    <div class="x_panel">
        <div class="x_content">
            <div class="table-responsive">
                <table class="table table-striped jambo_table text-nowrap dispatch-list" id="cse-list"></table>
            </div>
        </div>
    </div>

    <%-- 장비 선택: Functional Location / Serial No 가 같은 장비가 여러 대일 때 --%>
    <div class="modal" id="equip-modal" tabindex="-1" aria-labelledby="equip-modal-title" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered modal-dialog-scrollable">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="equip-modal-title">장비 선택 <small class="text-navy">장비를 선택하시면 병원명이 자동으로 입력됩니다.</small></h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
                </div>
                <div class="modal-body">
                    <table class="table table-bordered cse-modal-table">
                        <thead><tr><th>End User FLOC KR</th><th>Equipment Name</th><th>Serial No</th><th>선택</th></tr></thead>
                        <tbody id="equip-list"></tbody>
                    </table>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
                </div>
            </div>
        </div>
    </div>
    </main>
</div>
<script>
    (function () {
        'use strict';

        // 샘플 장비. 실제로는 Main DB (Snowflake) 에서 조회한다
        const EQUIPS = [
            { fl: '728-103657', sn: '73271', hospital: '서울특별시 서울의료원', equip: 'SOMATOM Definition Flash', area: '02', materialNo: '8872017' },
            { fl: '728-106384', sn: '83864', hospital: '성남시의료원', equip: 'SOMATOM Definition Edge', area: '031', materialNo: '8872017' },
            { fl: '728-106384', sn: '176964', hospital: '한강병원', equip: 'Icono Biplane', area: '02', materialNo: '11327700' },
            { fl: '728-106833', sn: '92455', hospital: '좋은문화병원', equip: 'SOMATOM Definition AS', area: '051', materialNo: '8872017' }
        ];
        // 장비의 Area → CSE 의 Region / Sub Region
        const AREAS = [
            { areas: ['02', '031', '032', '033'], region: 'SG', subRegion: '' },
            { areas: ['053', '054'], region: 'RE', subRegion: '대구' },
            { areas: ['051', '052', '055'], region: 'RE', subRegion: '부산' },
            { areas: ['063', '061', '062', '042', '041', '043', '044'], region: 'RW', subRegion: '' }
        ];

        const esc = siemens.util.escapeHtml;
        const form = document.getElementById('search-form');
        const fields = form.elements;
        const hospitalText = document.getElementById('equip-hospital');
        const equipText = document.getElementById('equip-name');
        const equipList = document.getElementById('equip-list');
        let cseList = [];      // Skill Dashboard 의 CSE (샘플 전체)
        let equipFound = [];   // 검색한 번호와 같은 장비

        // ----- Available CSE List. Dispatch 는 Service (Noti) 를 입력해야, 불가사유는 Dispatch 가 '불가' 일 때만 입력 -----
        const table = siemens.dataTable('#cse-list', {
            url: '/dispatch/cse/list',
            paging: false,
            empty: '장비를 검색하면 배정 가능한 CSE가 표시됩니다.',
            columns: [
                ['no', 'No'], ['korName', 'Name(KR)'], ['engName', 'Name(EN)'], ['pmts', 'PM/TS'], ['pernr', 'Personnel No'], ['mobile', 'Mobile'],
                ['overtime', 'Overtime'], ['workHours', 'Working Hours'], ['officeHours', 'Office Hours'],
                ['trained', 'Factory Trained'], ['rbd', 'RBD'],
                ['noti', 'Service (Noti)', { input: true, inputClass: 'dispatch-noti' }],
                ['dispatch', 'Dispatch', { select: ['완료', '불가'], blank: '선택', inputClass: 'dispatch-result', disabled: function (r) { return !r.noti.trim(); } }],
                ['reason', '불가사유', { input: true, inputClass: 'dispatch-reason', disabled: function (r) { return r.dispatch !== '불가'; } }]
            ],
            // 처음에는 비워 두고, 장비를 검색하면 채운다
            onLoad: function (rows) {
                cseList = rows;
                setRows([]);
            },
            // 쓸 수 없게 된 항목은 값을 비운다
            onEdit: function (r, key) {
                if (key === 'noti' && !r.noti.trim()) r.dispatch = '';
                if (r.dispatch !== '불가') r.reason = '';
                if (key === 'noti') table.rows(function (index, data) { return data === r; }).invalidate().draw(false);
            }
        });
        // 입력하는 동안 바로 Dispatch 를 쓸 수 있게 한다 (change 는 칸을 벗어나야 일어난다)
        table.on('input', '.dispatch-noti', function (event) {
            event.target.closest('tr').querySelector('.dispatch-result').disabled = !event.target.value.trim();
        });

        function setRows(rows) {
            table.clear().rows.add(rows).draw();
        }

        // ----- 배정 가능한 CSE: TS → PM, 같은 조에서는 Overtime 적은 순 → Working Hours 적은 순 → Office Hours 많은 순 -----
        function findAvailable(equip) {
            const area = AREAS.find(function (a) { return a.areas.includes(equip.area); });
            if (!area) return [];
            return cseList.filter(function (c) {
                return c.region === area.region && c.subRegion === area.subRegion && c.materialNoList.includes(equip.materialNo) &&
                    c.dispatchYn === 'Yes' && ['TS', 'PM'].includes(c.pmts);
            }).sort(function (a, b) {
                if (a.pmts !== b.pmts) return a.pmts === 'TS' ? -1 : 1;
                return a.overtime - b.overtime || a.workHours - b.workHours || b.officeHours - a.officeHours;
            }).map(function (c, index) {
                return Object.assign({}, c, { no: index + 1, noti: '', dispatch: '', reason: '' });
            });
        }

        // 고른 장비로 나머지 칸을 채우고 목록을 보여 준다
        function selectEquip(equip) {
            fields.fl.value = equip.fl;
            fields.sn.value = equip.sn;
            hospitalText.textContent = equip.hospital;
            equipText.textContent = equip.equip;
            const rows = findAvailable(equip);
            setRows(rows);
            if (!rows.length) siemens.alert('배정 가능한 CSE가 없습니다.');
        }

        form.addEventListener('submit', function (event) {
            event.preventDefault();
            const fl = fields.fl.value.trim();
            const sn = fields.sn.value.trim();
            if (!fields.visitDate.value) return siemens.alert('Visit Date를 선택하세요.');
            if (!fl && !sn) return siemens.alert('Functional Location 또는 Serial No를 입력하세요.');

            equipFound = EQUIPS.filter(function (e) { return (!fl || e.fl === fl) && (!sn || e.sn === sn); });
            if (!equipFound.length) {
                clearEquip();
                return siemens.alert('찾을 수 없는 번호입니다. 다시 확인해 주세요.');
            }
            if (equipFound.length === 1) return selectEquip(equipFound[0]);

            equipList.innerHTML = equipFound.map(function (e, index) {
                return `
                    <tr>
                        <td>\${esc(e.hospital)}</td>
                        <td>\${esc(e.equip)}</td>
                        <td>\${esc(e.sn)}</td>
                        <td><button type="button" class="btn btn-sm btn-success" data-index="\${index}">선택</button></td>
                    </tr>`;
            }).join('');
            siemens.modal.show('#equip-modal');
        });
        equipList.addEventListener('click', function (event) {
            const button = event.target.closest('button');
            if (!button) return;
            siemens.modal.close('#equip-modal');
            selectEquip(equipFound[button.dataset.index]);
        });

        // 번호를 고치면 앞에서 찾은 장비와 목록을 비운다. 한쪽을 입력하면 다른 쪽은 자동으로 채워지므로 함께 비운다
        function clearEquip() {
            hospitalText.textContent = '';
            equipText.textContent = '';
            setRows([]);
        }
        fields.fl.addEventListener('input', function () { fields.sn.value = ''; clearEquip(); });
        fields.sn.addEventListener('input', function () { fields.fl.value = ''; clearEquip(); });

        // 저장한 뒤 화면을 처음 상태로
        function reset() {
            form.reset();
            fields.visitDate.value = siemens.util.today('yyyy-MM-dd');
            clearEquip();
        }
        fields.visitDate.value = siemens.util.today('yyyy-MM-dd');

        // ----- Real-time Monitor: Visit Date 에 목록의 CSE 만 본다 (팝업창) -----
        document.getElementById('btn-real-time').addEventListener('click', function () {
            const rows = table.rows().data().toArray();
            if (!rows.length) return siemens.alert('장비를 먼저 검색하세요.');
            if (!fields.visitDate.value) return siemens.alert('Visit Date를 선택하세요.');
            siemens.realtime.open(fields.visitDate.value.replace(/-/g, ''), rows.map(function (r) { return r.pernr; }));
        });

        // ----- 저장: Service (Noti) 를 입력한 줄만 Dispatch History 로 넘어간다 -----
        document.getElementById('btn-save').addEventListener('click', async function () {
            const rows = table.rows().data().toArray().filter(function (r) { return r.noti.trim(); });
            if (!fields.visitDate.value) return siemens.alert('Visit Date를 선택하세요.');
            if (!rows.length) return siemens.alert('Service (Noti)를 입력하세요.');

            const noDispatch = rows.find(function (r) { return !r.dispatch; });
            if (noDispatch) return siemens.alert(noDispatch.korName + ' : Dispatch를 선택하세요.');
            const noReason = rows.find(function (r) { return r.dispatch === '불가' && !r.reason.trim(); });
            if (noReason) return siemens.alert(noReason.korName + ' : 불가사유를 입력하세요.');

            if (!await siemens.confirm('저장하시겠습니까?')) return;
            // 실제 화면은 여기서 서버에 저장한다
            await siemens.alert('저장했습니다.');
            reset();
        });
    })();
</script>
</body>
</html>
