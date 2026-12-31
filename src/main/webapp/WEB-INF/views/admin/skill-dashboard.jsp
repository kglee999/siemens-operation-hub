<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%-- Skill Dashboard (시안 기준): 필터 카드 8개(슬라이서) + Skill 목록. 목록은 임시 데이터이고 저장은 아직 구현하지 않았다.
     - 대상: HR Table 의 Team 이 CSE / APP / RSC 인 직원 × 대상 장비(Material No) 전체. 하루 1번 갱신.
     - Factory Trained: 교육 이수 여부 (Yes / No, 자동 계산).
     - RBD: Advanced / Admin 만 입력. Factory Trained 가 No 인 행만 입력 가능 (YYY ~ NNN 8가지). Yes 가 되면 값이 지워진다.
     - Dispatch: Advanced / Admin 만 입력 (Yes / No).
     - Approver: HR Table 의 Manager. --%>
<sec:authorize access="principal.isAdvanced()" var="editable"/>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/request.css'/>">
    <title>Skill Dashboard | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
        <div class="page-title">
            <h3>Skill Dashboard</h3>
        </div>

        <%-- 목록 선택 카드의 값은 아래 script 가 데이터에서 채운다 --%>
        <form id="searchForm" onsubmit="return false;">
            <div class="row g-3 mb-3">
                <div class="col-xl-3 col-md-6">
                    <div class="slicer">
                        <div class="slicer-title">Region</div>
                        <div class="slicer-body"><select class="form-select" name="region" aria-label="Region"><option value="">All</option></select></div>
                    </div>
                </div>
                <div class="col-xl-3 col-md-6">
                    <div class="slicer">
                        <div class="slicer-title">Modality</div>
                        <div class="slicer-body"><select class="form-select" name="modality" aria-label="Modality"><option value="">All</option></select></div>
                    </div>
                </div>
                <div class="col-xl-3 col-md-6">
                    <div class="slicer">
                        <div class="slicer-title">Name</div>
                        <div class="slicer-body"><select class="form-select" name="name" aria-label="Name"><option value="">All</option></select></div>
                    </div>
                </div>
                <div class="col-xl-3 col-md-6">
                    <div class="slicer">
                        <div class="slicer-title">Team</div>
                        <div class="slicer-body">
                            <div class="slicer-chips">
                                <input type="radio" class="btn-check" name="team" id="team0" value="" checked><label class="slicer-chip" for="team0">All</label>
                                <input type="radio" class="btn-check" name="team" id="team1" value="CSE"><label class="slicer-chip" for="team1">CSE</label>
                                <input type="radio" class="btn-check" name="team" id="team2" value="APP"><label class="slicer-chip" for="team2">APP</label>
                                <input type="radio" class="btn-check" name="team" id="team3" value="RSC"><label class="slicer-chip" for="team3">RSC</label>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-xl-3 col-md-6">
                    <div class="slicer">
                        <div class="slicer-title">Equipment</div>
                        <div class="slicer-body"><select class="form-select" name="equip" aria-label="Equipment"><option value="">All</option></select></div>
                    </div>
                </div>
                <div class="col-xl-3 col-md-6">
                    <div class="slicer">
                        <div class="slicer-title">Factory Trained</div>
                        <div class="slicer-body">
                            <div class="slicer-chips">
                                <input type="radio" class="btn-check" name="trained" id="ft0" value="" checked><label class="slicer-chip" for="ft0">All</label>
                                <input type="radio" class="btn-check" name="trained" id="ft1" value="Yes"><label class="slicer-chip" for="ft1">Yes</label>
                                <input type="radio" class="btn-check" name="trained" id="ft2" value="No"><label class="slicer-chip" for="ft2">No</label>
                            </div>
                        </div>
                    </div>
                </div>
                <%-- Functional Location / Serial No 는 그 장비의 Material No 로 거른다 --%>
                <div class="col-xl-3 col-md-6">
                    <div class="slicer">
                        <div class="slicer-title">Functional Location</div>
                        <div class="slicer-body"><select class="form-select" name="fl" aria-label="Functional Location"><option value="">All</option></select></div>
                    </div>
                </div>
                <div class="col-xl-3 col-md-6">
                    <div class="slicer">
                        <div class="slicer-title">Serial No</div>
                        <div class="slicer-body"><select class="form-select" name="sn" aria-label="Serial No"><option value="">All</option></select></div>
                    </div>
                </div>
            </div>
        </form>

        <div class="x_panel">
            <div class="x_content">
                <table class="table table-striped jambo_table text-nowrap" id="skillList" data-editable="${editable}"></table>
            </div>
        </div>
    </main>
</div>
<script>
    (function () {
        'use strict';

        const RBD = ['YYY', 'YYN', 'YNY', 'YNN', 'NYY', 'NYN', 'NNY', 'NNN'];

        const form = document.getElementById('searchForm');

        // RBD / Dispatch 는 Advanced 이상만 입력한다. Basic 은 값만 보인다
        const editable = document.getElementById('skillList').dataset.editable === 'true';
        const rbdSelect = siemens.dataTable.render.select(RBD, { label: 'RBD', field: 'rbd', blank: true });

        // 직원마다 대상 장비 전체가 한 줄씩 온다
        const table = siemens.dataTable('#skillList', {
            url: '/admin/skill-dashboard/list',
            columns: [
                ['name', 'Name(KR)'],
                ['pernr', 'Personnel No'],
                ['region', 'Region'],
                ['subRegion', 'Sub-Region'],
                ['modality', 'Modality'],
                ['equip', 'Equipment'],
                ['matNo', 'Material No'],
                ['trained', 'Factory Trained'],
                // RBD 는 Factory Trained 가 No 인 행만 입력
                ['rbd', 'RBD', { className: 'skill-edit', render: function (v, type, r) {
                    if (r.trained !== 'No') return '';
                    if (editable) return rbdSelect(v, type, r);
                    return type === 'display' ? siemens.util.escapeHtml(v) : v;
                } }],
                ['dispatch', 'Dispatch', editable ? { className: 'skill-edit', select: ['Yes', 'No'] } : { className: 'skill-edit' }],
                ['approver', 'Approver']
            ],
            // RBD / Dispatch 입력 (Advanced, Admin)
            onEdit: function () { siemens.alert('저장했습니다.'); },
            // 목록 선택 카드의 값은 조회한 데이터에서 채운다 (고른 값은 유지)
            onLoad: function (rows) {
                ['region', 'modality', 'name', 'equip', 'fl', 'sn'].forEach(function (key) {
                    const el = form.elements[key];
                    const values = Array.from(new Set(rows.map(function (r) { return r[key]; }))).sort();
                    el.innerHTML = `<option value="">All</option>\${siemens.util.options(values, el.value)}`;
                });
            }
        });

        // 필터 카드
        table.bindFilter(form, function (r) {
            return siemens.form.matches(form, r, ['region', 'modality', 'name', 'team', 'equip', 'trained', 'fl', 'sn']);
        });

    })();
</script>
</body>
</html>
