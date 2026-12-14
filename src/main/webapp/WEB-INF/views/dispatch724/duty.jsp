<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <title>724 당직 관리 | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
        <div class="page-title">
            <h3>724 당직 관리 (<c:out value="${modality}"/>-<c:out value="${region}"/>)</h3>
        </div>

        <div class="btn-row end mb-1">
            <button class="btn btn-success" type="button" id="btn-duty-save">저장하기</button>
            <button class="btn btn-success" type="button" id="btn-duty-excel-upload">엑셀업로드</button>
        </div>

        <%-- 검색 조건: 당직 날짜를 바꾸면 바로 그 날짜로 다시 조회한다 --%>
        <form id="search-form" onsubmit="return false;">
            <input type="hidden" name="region" value="<c:out value='${region}'/>">
            <input type="hidden" name="modality" value="<c:out value='${modality}'/>">
            <div class="x_panel">
                <div class="x_content">
                    <div class="siemens-row">
                        <div class="siemens-col"><div class="siemens-fg siemens-fg-date"><div class="siemens-fg-label"><label for="search-duty-date">당직 날짜</label></div><div class="siemens-fg-field"><div class="input-group siemens-date-input">
                            <span class="input-group-text"><i class="bi bi-calendar3"></i></span>
                            <input type="date" id="search-duty-date" class="form-control text-center" value="<c:out value='${today}'/>" required>
                        </div></div></div></div>
                    </div>
                </div>
            </div>
        </form>

        <div class="font-guide-red">
            평일 당직은 금일 18:00 부터 익일 08:00 까지 순번에 따라 배정<br>
            주말 및 공휴일 당직은 금일 08:00 부터 익일 08:00 까지 순번에 따라 배정<br>
            예시1) 목요일 당직은 (목)18:00 ~ (금)08:00<br>
            예시2) 금요일 당직은 (금)18:00 ~ (토)08:00<br>
            예시3) 토요일 당직은 (토)08:00 ~ (일)08:00<br>
            예시4) 일요일 당직은 (일)08:00 ~ (월)08:00
        </div>

        <div class="x_panel">
            <div class="x_content">
                <div class="table-responsive">
                    <div id="duty-grid"></div>
                </div>
            </div>
        </div>
    </main>
</div>
<script>
    (function () {
        'use strict';

        const form = document.getElementById('search-form');
        const dateInput = document.getElementById('search-duty-date');

        const grid = siemens.grid('#duty-grid', {
            // CS Webtool 당직 화면과 같이 읽기 전용 칸은 빨간 글자
            readOnlyCellClassName: 'not-editable-cell',
            data: [],
            columns: [
                { data: 'dutyDate', width: 100, readOnly: true },
                { data: 'region', width: 80, readOnly: true },
                { data: 'modality', width: 80, readOnly: true },
                { data: 'engineer1', width: 100 }
            ],
            colHeaders: ['날짜', 'Region', 'Modality', '이름(한글)'],
            // 한 날짜의 순번표 한 행만 다루므로 행 추가 / 삭제 메뉴는 쓰지 않는다 (CS Webtool 과 같다)
            contextMenu: false,
            height: 160
        });

        // 순번표 조회 (DutyController.list). 날짜는 yyyyMMdd 로 보낸다
        async function load() {
            if (!dateInput.value) return;

            const params = Object.assign(siemens.form.toObject(form), { dutyDate: dateInput.value.replaceAll('-', '') });
            const res = await siemens.fetch.get('/dispatch724/duty/list', params);
            grid.loadData([res.data]);
        }

        dateInput.addEventListener('change', load);

        // 저장: 그리드의 행을 순번 1 ~ 10 과 함께 보낸다
        document.getElementById('btn-duty-save').addEventListener('click', async function () {
            if (!await siemens.confirm('저장하시겠습니까?')) return;

            const list = grid.getSourceData().map(function (row) {
                const item = { dutyDate: row.dutyDate, region: row.region, modality: row.modality };
                for (let n = 1; n <= 10; n++) item['engineer' + n] = (row['engineer' + n] || '').trim();
                return item;
            });

            await siemens.fetch.postJson('/dispatch724/duty/save', { list: list });
            await siemens.alert('저장 되었습니다.');
            await load();
        });

        // 엑셀 업로드 팝업. 팝업이 닫히면 목록을 다시 조회한다 (CS Webtool 은 닫기에서 화면을 새로 고친다)
        document.getElementById('btn-duty-excel-upload').addEventListener('click', async function () {
            await siemens.modal.open('/dispatch724/duty/excel-upload-form', null, { onClose: load });
        });

        load();
    })();
</script>
</body>
</html>
