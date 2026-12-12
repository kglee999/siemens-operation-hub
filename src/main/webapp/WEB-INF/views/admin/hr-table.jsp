<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <title>HR Table | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <div class="page-title">
        <h3>HR Table</h3>
    </div>

    <form id="search-form" method="get" action="<c:url value='/admin/hr-table'/>">
        <input type="hidden" name="pageNo" value="1">
        <div class="x_panel">
            <div class="x_content">
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-pernr">사번</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-pernr" name="pernr" placeholder="사번 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-gid">GID</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-gid" name="gid" placeholder="GID 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-kor-name">이름</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-kor-name" name="korName" placeholder="한글 이름 입력"></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-team">Team</label></div><div class="siemens-fg-field"><select class="form-select" id="search-team" name="team"><option value="">전체</option><option>APP</option><option>CCC</option><option>CSE</option><option>Others</option></select></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-region">Region</label></div><div class="siemens-fg-field"><select class="form-select" id="search-region" name="region"><option value="">전체</option><option>RE</option><option>RW</option><option>SG</option></select></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-main-modality">Main Modality</label></div><div class="siemens-fg-field"><select class="form-select" id="search-main-modality" name="mainModality"><option value="">전체</option><option>ATAX</option><option>CT</option><option>MI</option><option>MR</option></select></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-mobile">Mobile</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-mobile" name="mobile" placeholder="연락처 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-email">Email</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-email" name="email" placeholder="이메일 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-manager-nm">Manager</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-manager-nm" name="managerNm" placeholder="매니저 이름 입력"></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label>Company</label></div><div class="siemens-fg-field"><div class="siemens-radio"><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="company" id="search-company-0" value="" checked><label class="form-check-label" for="search-company-0">All</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="company" id="search-company-1" value="S"><label class="form-check-label" for="search-company-1">Siemens</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="company" id="search-company-2" value="P"><label class="form-check-label" for="search-company-2">Partner</label></div></div></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label>Role</label></div><div class="siemens-fg-field"><div class="siemens-radio"><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="role" id="search-role-0" value="" checked><label class="form-check-label" for="search-role-0">All</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="role" id="search-role-1" value="S"><label class="form-check-label" for="search-role-1">Staff</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="role" id="search-role-2" value="M"><label class="form-check-label" for="search-role-2">Manager</label></div></div></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label>Access Level</label></div><div class="siemens-fg-field"><div class="siemens-radio"><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="accessLevel" id="search-access-level-0" value="" checked><label class="form-check-label" for="search-access-level-0">All</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="accessLevel" id="search-access-level-1" value="BAS"><label class="form-check-label" for="search-access-level-1">Basic</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="accessLevel" id="search-access-level-2" value="ADV"><label class="form-check-label" for="search-access-level-2">Advanced</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="accessLevel" id="search-access-level-3" value="ADM"><label class="form-check-label" for="search-access-level-3">Admin</label></div></div></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label>Standby</label></div><div class="siemens-fg-field"><div class="siemens-radio"><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="standbyYn" id="search-standby-yn-0" value="" checked><label class="form-check-label" for="search-standby-yn-0">All</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="standbyYn" id="search-standby-yn-1" value="1"><label class="form-check-label" for="search-standby-yn-1">ON</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="standbyYn" id="search-standby-yn-2" value="0"><label class="form-check-label" for="search-standby-yn-2">OFF</label></div></div></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label>Status</label></div><div class="siemens-fg-field"><div class="siemens-radio"><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="status" id="search-status-0" value="" checked><label class="form-check-label" for="search-status-0">All</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="status" id="search-status-1" value="1"><label class="form-check-label" for="search-status-1">On</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="status" id="search-status-2" value="0"><label class="form-check-label" for="search-status-2">Hold</label></div></div></div></div></div>
                </div>
            </div>
            <div class="x_content">
                <div class="btn-row center">
                    <button class="btn btn-success" type="submit">검색하기</button>
                    <button class="btn btn-success" type="button" id="btn-hr-excel">엑셀받기</button>
                    <button class="btn btn-dark" type="reset">초기화</button>
                </div>
            </div>
        </div>
    </form>

    <%-- 추가는 Admin 만 (Advanced 는 조회만) --%>
    <sec:authorize access="principal.isAdmin()">
    <div class="btn-row end mb-1">
        <button class="btn btn-success" type="button" id="btn-hr-add">추가하기</button>
    </div>
    </sec:authorize>
    <div class="x_panel">
        <div class="x_content">
            <div class="table-responsive">
                <table class="table table-striped jambo_table text-nowrap" id="hr-table-list"></table>
            </div>
        </div>
    </div>

    </main>
</div>
<script>
    (function () {
        'use strict';

        // 팝업(hr-table-form.jsp)이 저장 / 삭제한 뒤 닫히면 onClose 콜백(reloadIfSaved)으로 목록을 다시 조회한다
        const table = siemens.dataTable('#hr-table-list', {
            // siemens_hr_data 조회 (HrTableController → HrTableMapper.xml). 검색 폼의 name 은 HrTableCondition 의 필드 이름과 같다
            url: '/admin/hr-table/list',
            serverPaging: true,     // 한 페이지(100건)씩 서버에서 조회
            form: '#search-form',
            columns: [
                // 사번을 누르면 수정 팝업 (아래의 hr-modify 클릭 처리)
                ['pernr', '사번', {
                    render: function (v, type, row) {
                        return '<a href="#" class="hr-modify" data-idx="' + row.idx + '">' + siemens.util.escapeHtml(v) + '</a>';
                    }
                }],
                ['gid', 'GID'],
                ['name', '이름(영문)'],
                ['korName', '이름(한글)'],
                ['companyNm', 'Company'],
                ['team', 'Team'],
                ['region', 'Region'],
                ['subRegion', 'Sub Region'],
                ['mainModality', 'Main Modality'],
                ['subModality', 'Sub Modality'],
                ['roleNm', 'Role'],
                ['mobile', 'Mobile'],
                ['email', 'Email', { className: 'a-left' }],
                ['managerNm', 'Manager'],
                ['accessLevelNm', 'Access Level'],
                ['standbyYn', 'Standby', {
                    render: function (v) { return v === 1 ? 'ON' : 'OFF'; }
                }],
                // Standby Off 기간 (yyyyMMdd~yyyyMMdd)
                ['standbyOffStartDt', 'Standby Off', {
                    render: function (v, type, row) {
                        return v ? siemens.util.escapeHtml(v + '~' + (row.standbyOffEndDt || '')) : '';
                    }
                }],
                ['status', 'Status', { render: function (v) { return v === 1 ? 'On' : 'Hold'; } }]
            ]
        });

        // 추가 / 수정 팝업의 onClose 콜백: 팝업이 저장 / 삭제하고 siemens.modal.close(팝업, true) 로 닫혔을 때만 목록을 다시 조회한다
        function reloadIfSaved(saved) {
            if (saved) table.reload();
        }

        // 엑셀받기: 지금의 검색 조건에 맞는 전체 목록을 내려받는다 (받는 동안 로딩바, 안내 메시지 없음)
        document.getElementById('btn-hr-excel').addEventListener('click', async function () {
            await siemens.excel.download('/admin/hr-table/excel', '#search-form');
        });

        // 추가 팝업
        const btnAdd = document.getElementById('btn-hr-add');
        if (btnAdd) {
            btnAdd.addEventListener('click', async function () {
                await siemens.modal.open('/admin/hr-table/form', null, { onClose: reloadIfSaved });
            });
        }

        // 수정 팝업: 목록은 조회할 때마다 다시 그려지므로 표에 한 번만 걸어 두고, 눌린 것이 사번 링크인지 확인한다
        document.getElementById('hr-table-list').addEventListener('click', async function (e) {
            const link = e.target.closest('.hr-modify');
            if (!link) return;
            e.preventDefault();
            await siemens.modal.open('/admin/hr-table/form', { idx: link.dataset.idx }, { onClose: reloadIfSaved });
        });
    })();
</script>
</body>
</html>
