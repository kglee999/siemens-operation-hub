<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- PM/TS 그룹 관리 (CS Webtool adm/adm_pmts.jsp). 대상 CSE 의 월별 PM / TS 그룹을 그리드(siemens.grid)에서 고쳐 저장한다.
     목록은 PmtsController 의 /admin/pmts/list 에서 받고, 엑셀 업로드 팝업은 pmts-excel-upload-form.jsp 다. --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <title>PM/TS 그룹 관리 | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
        <div class="page-title">
            <h3>PM/TS 그룹 관리(DI)</h3>
        </div>

        <form id="search-form" method="get" action="<c:url value='/admin/pmts'/>">
            <div class="x_panel">
                <div class="x_content">
                    <div class="siemens-row">
                        <div class="siemens-col siemens-col-4"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-year">연도</label></div><div class="siemens-fg-field">
                            <select id="search-year" name="year" class="form-select">
                                <c:forEach var="y" items="${years}">
                                    <option value="${y}" <c:if test="${y eq thisYear}">selected</c:if>>${y}</option>
                                </c:forEach>
                            </select>
                        </div></div></div>
                        <div class="siemens-col siemens-col-4"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-main-modality">Modality</label></div><div class="siemens-fg-field">
                            <select id="search-main-modality" name="mainModality" class="form-select">
                                <option value="">전체</option>
                                <c:forEach var="m" items="${modalityList}">
                                    <option value="<c:out value='${m.code}'/>"><c:out value="${m.code}"/></option>
                                </c:forEach>
                            </select>
                        </div></div></div>
                        <div class="siemens-col siemens-col-4"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-region">지역</label></div><div class="siemens-fg-field">
                            <select id="search-region" name="region" class="form-select">
                                <option value="">전체</option>
                                <c:forEach var="r" items="${regionList}">
                                    <option value="<c:out value='${r.code}'/>"><c:out value="${r.code}"/></option>
                                </c:forEach>
                            </select>
                        </div></div></div>
                        <div class="siemens-col siemens-col-4"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-pmts">그룹</label></div><div class="siemens-fg-field">
                            <%-- 이번 달 그룹이 이 값인 사람 --%>
                            <select id="search-pmts" name="pmts" class="form-select">
                                <option value="">전체</option>
                                <c:forEach var="p" items="${pmtsList}">
                                    <option value="<c:out value='${p.code}'/>"><c:out value="${p.code}"/></option>
                                </c:forEach>
                            </select>
                        </div></div></div>
                    </div>
                </div>
                <div class="x_content">
                    <div class="btn-row center">
                        <button class="btn btn-success" type="submit">검색하기</button>
                    </div>
                </div>
            </div>
        </form>

        <div class="btn-row end mb-1">
            <button class="btn btn-success" type="button" id="btn-pmts-save">저장하기</button>
            <button class="btn btn-success" type="button" id="btn-pmts-excel-upload">엑셀업로드</button>
        </div>

        <div class="x_panel">
            <div class="x_content">
                <div class="table-responsive">
                    <div id="pmts-grid"></div>
                </div>
            </div>
        </div>
    </main>
</div>
<script>
    (function () {
        'use strict';

        const form = document.getElementById('search-form');
        // 빈 값을 골라 그 달을 비울 수 있도록 '' 를 넣는다 (CS Webtool 과 같다)
        const source = ['', 'PM', 'TS'];
        const columns = [
            { data: 'pernr', width: 110, readOnly: true },
            { data: 'cse', width: 260, readOnly: true }
        ];
        const headers = ['사번', 'CSE'];
        for (let m = 1; m <= 12; m++) {
            columns.push({ data: 'month' + m, width: 98, type: 'dropdown', source: source });
            headers.push(m + '월');
        }

        // 우클릭 메뉴(위 / 아래에 행 추가)는 CS Webtool 과 같이 siemens.grid 기본값을 쓴다. 추가한 빈 행은 대상자가 없어 저장하지 않는다
        const grid = siemens.grid('#pmts-grid', {
            // 읽기 전용 열(사번, CSE): 글자색은 월 열과 같게, 옅은 회색 배경으로 수정할 수 없음을 표시 (기본 회색 글자 htDimmed 대신)
            readOnlyCellClassName: 'siemens-readonly',
            data: [],
            columns: columns,
            colHeaders: headers,
            height: 650
        });

        // 지금 그리드에 보이는 목록의 연도. 저장은 이 연도로 한다 (검색하지 않고 연도만 바꾼 경우에도 보이는 값이 저장되도록)
        let loadedYear = null;

        // 목록 조회 (PmtsController.list).
        // 서버 오류는 siemens.fetch 가 공통 알림을 띄우고 reject 하므로 try / catch 없이 await 한다 (그 뒤의 줄은 실행되지 않는다)
        async function load() {
            const params = siemens.form.toObject(form);
            const res = await siemens.fetch.get('/admin/pmts/list', params);
            loadedYear = params.year;
            // 목록이 없으면 CS Webtool 과 같이 빈 행 하나를 보여 준다
            grid.loadData(res.data.length ? res.data : [{}]);
        }

        form.addEventListener('submit', async function (e) {
            e.preventDefault();
            await load();
        });

        // 저장: 보이는 행마다 그 연도의 값을 다시 저장한다
        document.getElementById('btn-pmts-save').addEventListener('click', async function () {
            // CS Webtool 과 같이 먼저 묻고 보낸다
            if (!await siemens.confirm('저장하시겠습니까?')) return;

            const list = grid.getSourceData().filter(row => row.hrIdx).map(function (row) {
                const item = { hrIdx: row.hrIdx };
                for (let m = 1; m <= 12; m++) item['month' + m] = row['month' + m] || '';
                return item;
            });
            if (!list.length) {
                await siemens.alert('저장할 내용이 없습니다.');
                return;
            }

            await siemens.fetch.postJson('/admin/pmts/save', { year: loadedYear, list: list });
            await siemens.alert('저장 되었습니다.');
            await load();
        });

        // 엑셀 업로드 팝업. 팝업이 닫히면 onClose 콜백으로 목록을 다시 조회한다 (CS Webtool 은 닫기에서 화면을 새로 고친다)
        document.getElementById('btn-pmts-excel-upload').addEventListener('click', async function () {
            await siemens.modal.open('/admin/pmts/excel-upload-form', null, { onClose: load });
        });

        load();
    })();
</script>
</body>
</html>
