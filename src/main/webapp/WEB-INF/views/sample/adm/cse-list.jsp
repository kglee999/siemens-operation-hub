<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- CS Webtool operation/cseList/list.jsp 퍼블. 저장/날짜 조회/자동 설정은 동작하지 않는 정적 화면.
     그리드는 Handsontable 6.2.2(siemens.grid)로 샘플 데이터만 표시한다. --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <%@ include file="/WEB-INF/views/include/grid-head.jsp" %>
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
            <button class="btn btn-success" type="button">저장하기</button>
        </div>

        <%-- 검색 조건: 배정 날짜 --%>
        <form id="searchForm" method="get" action="<c:url value='/sample/adm/cse-list'/>">
            <div class="x_panel">
                <div class="x_content">
                    <div class="siemens-row">
                        <div class="siemens-col"><div class="siemens-fg siemens-fg-date"><div class="siemens-fg-label"><label for="searchDate">배정 날짜</label></div><div class="siemens-fg-field"><div class="input-group siemens-date-input">
                            <span class="input-group-text"><i class="bi bi-calendar3"></i></span>
                            <input type="date" id="searchDate" name="date" class="form-control text-center" value="2026-11-19">
                        </div></div></div></div>
                    </div>
                </div>
            </div>
        </form>

        <div class="x_panel">
            <div class="x_content">
                <div class="table-responsive">
                    <div id="grid_1"></div>
                </div>
            </div>
        </div>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
<%@ include file="/WEB-INF/views/include/grid-scripts.jsp" %>
<script>
    (function () {
        'use strict';

        // 샘플 데이터. DISPATCH 별 입력 가능한 칸 수: Rotation 8, Responsible CSE 1, 그 외 0 (나머지 칸은 노란 배경)
        const ROTATION = 'Rotation', RESPONSIBLE = 'Responsible CSE';
        const limit = function (dispatch) { return dispatch === ROTATION ? 8 : (dispatch === RESPONSIBLE ? 1 : 0); };
        const SUB = { RE: ['부산', '대구', '부산/대구'], RW: ['광주', '대전'], SG: [] };

        const data = [
            { region: 'SG', sub_region: '', modality: 'CT', dispatch_type: RESPONSIBLE, engineers1: '홍길동' },
            { region: 'SG', sub_region: '', modality: 'CT', dispatch_type: ROTATION,
                engineers1: '김철수', engineers2: '이영희', engineers3: '박민수', engineers4: '최지원',
                engineers5: '정하늘', engineers6: '강서준', engineers7: '윤지우', engineers8: '임도윤' },
            { region: 'SG', sub_region: '', modality: 'MR', dispatch_type: '1st CSE' },
            { region: 'RE', sub_region: '부산', modality: 'ATAX', dispatch_type: ROTATION,
                engineers1: '한예린', engineers2: '오세훈', engineers3: '서지우' },
            { region: 'RE', sub_region: '부산/대구', modality: 'MI', dispatch_type: RESPONSIBLE, engineers1: '배도현' },
            { region: 'RW', sub_region: '광주', modality: 'CT', dispatch_type: '1st CSE' }
        ];

        const columns = [
            { data: 'region', width: 90, type: 'dropdown', source: ['RE', 'RW', 'SG'], strict: true, allowInvalid: false },
            { data: 'sub_region', width: 110, type: 'dropdown', source: [], strict: true, allowInvalid: false },
            { data: 'modality', width: 110, type: 'dropdown', source: ['ATAX', 'CT', 'MI', 'MR'], strict: true, allowInvalid: false },
            { data: 'dispatch_type', width: 150, type: 'dropdown', source: [ROTATION, RESPONSIBLE, '1st CSE'], strict: true, allowInvalid: false }
        ];
        for (let n = 1; n <= 8; n++) columns.push({ data: 'engineers' + n, width: 90 });

        siemens.grid('#grid_1', {
            data: data,
            columns: columns,
            colHeaders: ['Region', 'Sub-Region', 'Main Modality', 'Dispatch', '1', '2', '3', '4', '5', '6', '7', '8'],
            minRows: 5,
            height: 650,
            cells: function (row, col) {
                const cp = {};
                const hot = this.instance;
                if (!hot) return cp;
                const prop = hot.colToProp(col);
                const rowData = hot.getSourceDataAtRow(row) || {};
                if (prop === 'sub_region') {
                    const subs = SUB[rowData.region] || [];
                    cp.source = subs;
                    cp.readOnly = subs.length === 0;
                    return cp;
                }
                const m = /^engineers(\d)$/.exec(prop || '');
                if (m) {
                    const disabled = Number(m[1]) > limit(rowData.dispatch_type) || rowData.dispatch_type === RESPONSIBLE;
                    cp.className = disabled ? 'htCenter htMiddle hot-empty-row' : 'htCenter htMiddle';
                    cp.readOnly = disabled;
                }
                return cp;
            }
        });
    })();
</script>
</body>
</html>
