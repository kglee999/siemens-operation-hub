<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 724 CSE List (CS Webtool operation/cseList/list.jsp). 배정 날짜를 바꾸면 그 날짜의 배정표를 다시 조회한다.
     운영일(08시 ~ 익일 08시) 당일만 저장할 수 있고, 그 밖의 날짜는 조회만 한다 (CseListController.list 의 editable).
     그리드에서 고르는 값(Region, Sub Region, Modality, Dispatch)은 컨트롤러가 data-options 에 JSON 으로 넣는다. --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <title>724 CSE List | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
        <div class="page-title">
            <h3>724 CSE List</h3>
        </div>

        <%-- 날짜별 수정 가능 여부 안내 --%>
        <div class="dispatch-guide">
            <div><strong>과거 날짜</strong>: 조회만 가능 (수정 불가)</div>
            <div><strong>현재 날짜</strong>: 수정 가능</div>
            <div><strong>이후 날짜</strong>: 조회만 가능 (현재 날짜의 최신 CSE List로 자동 적용)</div>
            <div>※ 현재 날짜의 설정값 및 순번 변경 시, 변경 내용은 이후 날짜에도 동일하게 적용됩니다.</div>
        </div>

        <div class="btn-row end mb-1">
            <button class="btn btn-success" type="button" id="btn-cse-list-save" disabled>저장하기</button>
        </div>

        <%-- 검색 조건: 배정 날짜를 바꾸면 바로 그 날짜로 다시 조회한다 --%>
        <form id="search-form" onsubmit="return false;">
            <div class="x_panel">
                <div class="x_content">
                    <div class="siemens-row">
                        <div class="siemens-col"><div class="siemens-fg siemens-fg-date"><div class="siemens-fg-label"><label for="search-date">배정 날짜</label></div><div class="siemens-fg-field"><div class="input-group siemens-date-input">
                            <span class="input-group-text"><i class="bi bi-calendar3"></i></span>
                            <input type="date" id="search-date" class="form-control text-center" value="<c:out value='${today}'/>" required>
                        </div></div></div></div>
                    </div>
                </div>
            </div>
        </form>

        <div class="x_panel">
            <div class="x_content">
                <div class="table-responsive">
                    <div id="cse-list-grid" data-options="<c:out value='${optionsJson}'/>"></div>
                </div>
            </div>
        </div>
    </main>
</div>
<script>
    (function () {
        'use strict';

        const ROTATION = 'Rotation';
        const RESPONSIBLE = 'Responsible CSE';
        const MAX_ENGINEER = 8;

        const gridElement = document.getElementById('cse-list-grid');
        const options = JSON.parse(gridElement.dataset.options);
        const dateInput = document.getElementById('search-date');
        const saveButton = document.getElementById('btn-cse-list-save');

        // 조회한 날짜 (yyyyMMdd) 와 저장 가능 여부 (서버가 정한다)
        let searchDate = '';
        let editable = false;

        // Dispatch 마다 입력할 수 있는 칸 수: Rotation 8, Responsible CSE 1, 그 외(1st CSE) 0
        function engineerLimit(dispatchType) {
            if (dispatchType === ROTATION) return MAX_ENGINEER;
            if (dispatchType === RESPONSIBLE) return 1;
            return 0;
        }

        // Region 의 Sub Region 기본값: 첫 번째, 없으면 빈 값
        function defaultSubRegion(region) {
            const subs = options.subRegionMap[region] || [];
            return subs.length ? subs[0] : '';
        }

        const columns = [
            { data: 'region', width: 90, type: 'dropdown', source: options.regionList, strict: true, allowInvalid: false },
            { data: 'subRegion', width: 110, type: 'dropdown', source: [], strict: true, allowInvalid: false },
            { data: 'modality', width: 110, type: 'dropdown', source: options.modalityList, strict: true, allowInvalid: false },
            { data: 'dispatchType', width: 150, type: 'dropdown', source: options.dispatchTypeList, strict: true, allowInvalid: false }
        ];
        for (let n = 1; n <= MAX_ENGINEER; n++) columns.push({ data: 'engineer' + n, width: 90 });

        const grid = siemens.grid(gridElement, {
            data: [],
            columns: columns,
            colHeaders: ['Region', 'Sub-Region', 'Main Modality', 'Dispatch', '1', '2', '3', '4', '5', '6', '7', '8'],
            height: 650,
            contextMenu: false,
            cells: function (row, col) {
                const cp = {};
                const hot = this.instance;
                if (!hot) return cp;
                const prop = hot.colToProp(col);
                const rowData = hot.getSourceDataAtRow(row) || {};

                // Sub Region: 고른 Region 의 값만. 없으면 입력 불가
                if (prop === 'subRegion') {
                    const subs = options.subRegionMap[rowData.region] || [];
                    cp.source = subs;
                    cp.readOnly = !editable || subs.length === 0;
                    return cp;
                }

                // 1 ~ 8: Dispatch 에 따라 칸 수 제한. Responsible CSE 는 724 당직 관리에서 채우므로 수정 불가 (노란 배경)
                const m = /^engineer(\d)$/.exec(prop || '');
                if (m) {
                    const disabled = Number(m[1]) > engineerLimit(rowData.dispatchType) || rowData.dispatchType === RESPONSIBLE;
                    // 칸 속성은 캐시되므로 입력 가능일 때도 className / readOnly 를 다시 정한다
                    cp.className = disabled ? 'htCenter htMiddle hot-empty-row' : 'htCenter htMiddle';
                    cp.readOnly = !editable || disabled;
                    return cp;
                }

                // 조회만 하는 날짜는 Region / Modality / Dispatch 도 수정 불가
                cp.readOnly = !editable;
                return cp;
            },
            afterChange: function (changes, source) {
                if (!changes || source === 'loadData' || source === 'auto') return;

                changes.forEach(function (change) {
                    const row = change[0], prop = change[1], before = change[2], after = change[3];
                    if (before === after) return;

                    // Region 이 바뀌면 Sub Region 을 그 Region 의 기본값으로
                    if (prop === 'region') grid.setDataAtRowProp(row, 'subRegion', defaultSubRegion(after), 'auto');

                    if (prop === 'dispatchType') {
                        // 입력할 수 없게 된 칸은 비운다
                        for (let n = engineerLimit(after) + 1; n <= MAX_ENGINEER; n++) grid.setDataAtRowProp(row, 'engineer' + n, '', 'auto');

                        if (after === ROTATION) fillRotation(row);
                        if (after === RESPONSIBLE) fillResponsible(row);
                    }
                });
                grid.render();
            }
        });

        // Rotation: 724 Standby + 같은 Region / Sub Region / Modality 의 CSE 를 1 ~ 8 칸에 채운다
        async function fillRotation(row) {
            const rowData = grid.getSourceDataAtRow(row) || {};
            if (!rowData.region || !rowData.modality) {
                await siemens.alert('Region 과 Main Modality 를 선택하면 Rotation 엔지니어가 자동 설정됩니다.');
                return;
            }

            const res = await siemens.fetch.postJson('/dispatch724/cse-list/rotation-cse',
                { region: rowData.region, subRegion: rowData.subRegion || '', modality: rowData.modality });

            // 기다리는 사이 Dispatch 가 바뀌었으면 넣지 않는다
            const current = grid.getSourceDataAtRow(row);
            if (!current || current.dispatchType !== ROTATION) return;

            const names = res.data || [];
            for (let n = 1; n <= MAX_ENGINEER; n++) grid.setDataAtRowProp(row, 'engineer' + n, names[n - 1] || '', 'auto');
        }

        // Responsible CSE: 조회 날짜의 724 당직 관리 순번 1 을 1 칸에 채운다
        async function fillResponsible(row) {
            const rowData = grid.getSourceDataAtRow(row) || {};
            if (!rowData.region || !rowData.modality) {
                await siemens.alert('Region 과 Main Modality 를 선택하면 724 당직 관리에 등록된 멤버가 표시됩니다.');
                return;
            }

            const res = await siemens.fetch.postJson('/dispatch724/cse-list/responsible-cse',
                { date: searchDate, region: rowData.region, modality: rowData.modality });

            const current = grid.getSourceDataAtRow(row);
            if (!current || current.dispatchType !== RESPONSIBLE) return;

            const names = res.data || [];
            grid.setDataAtRowProp(row, 'engineer1', names[0] || '', 'auto');

            if (names.length === 0) {
                await siemens.alert('해당 날짜(' + searchDate + ')의 724 당직 관리에 등록된 당직 엔지니어가 없습니다.\n'
                    + '724 당직 관리에서 먼저 등록해주세요. (' + rowData.modality + '-' + rowData.region + ')');
            }
        }

        // 배정표 조회 (CseListController.list). 날짜는 yyyyMMdd 로 보낸다
        async function load() {
            if (!dateInput.value) return;

            const res = await siemens.fetch.get('/dispatch724/cse-list/list', { date: dateInput.value.replaceAll('-', '') });
            searchDate = res.data.date;
            editable = res.data.editable;

            saveButton.disabled = !editable;
            // 당일만 행 추가 메뉴를 쓴다. 행이 5개보다 적으면 빈 행을 붙여 5행은 항상 보이게 한다
            grid.updateSettings({ contextMenu: editable ? ['row_above', 'row_below'] : false, minRows: 16 });
            grid.loadData(res.data.list);
        }

        dateInput.addEventListener('change', load);

        // 저장: Region / Modality 가 모두 빈 행은 빼고 보낸다 (이름은 서버가 사번으로 바꾼다)
        saveButton.addEventListener('click', async function () {
            if (!editable) return;

            const list = grid.getSourceData()
                .filter(function (row) { return (row.region || '').trim() || (row.modality || '').trim(); })
                .map(function (row) {
                    const item = { region: row.region, subRegion: row.subRegion || '', modality: row.modality, dispatchType: row.dispatchType };
                    for (let n = 1; n <= MAX_ENGINEER; n++) item['engineer' + n] = (row['engineer' + n] || '').trim();
                    return item;
                });

            if (!list.length) {
                await siemens.alert('저장할 데이터가 없습니다.');
                return;
            }
            if (!await siemens.confirm('현재 설정된 내용을 저장하시겠습니까?')) return;

            await siemens.fetch.postJson('/dispatch724/cse-list/save', { date: searchDate, list: list });
            await siemens.alert('저장이 완료되었습니다.');
            await load();
        });

        load();
    })();
</script>
</body>
</html>
