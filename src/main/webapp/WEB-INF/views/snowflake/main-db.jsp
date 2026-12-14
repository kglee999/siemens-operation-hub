<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Main DB: Snowflake 에서 받아 배치가 반영한 장비 정보(siemens_main_db_cfrm) 조회 (MainDbController, 주소 /snowflake/mainDb).
     조회만 한다 (값은 Snowflake 수신 배치만 바꾼다). Equipment No 를 누르면 모든 컬럼을 보여 주는 상세 팝업(main-db-form.jsp) --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <title>Main DB | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <div class="page-title">
        <h3>Main DB</h3>
    </div>

    <form id="search-form" method="get" action="<c:url value='/snowflake/mainDb'/>">
        <div class="x_panel">
            <div class="x_content">
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-equipment-no">Equipment No</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-equipment-no" name="equipmentNo" placeholder="Equipment No 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-serial-no">Serial No</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-serial-no" name="serialNo" placeholder="Serial No 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-func-loc">Functional Location</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-func-loc" name="funcLoc" placeholder="Functional Location 입력"></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-equipment-name">Equipment Name</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-equipment-name" name="equipmentName" placeholder="장비명 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-end-user">End User</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-end-user" name="endUser" placeholder="End User FLOC (영문 / 한글) 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-cse">CSE</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-cse" name="cse" placeholder="1st / 2nd CSE 입력"></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-bl">BL</label></div><div class="siemens-fg-field">
                        <select class="form-select" id="search-bl" name="bl">
                            <option value="">전체</option>
                            <c:forEach var="bl" items="${blList}"><option value="<c:out value='${bl}'/>"><c:out value="${bl}"/></option></c:forEach>
                        </select>
                    </div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-cs-region">CS Region</label></div><div class="siemens-fg-field">
                        <select class="form-select" id="search-cs-region" name="csRegion">
                            <option value="">전체</option>
                            <c:forEach var="region" items="${csRegionList}"><option value="<c:out value='${region}'/>"><c:out value="${region}"/></option></c:forEach>
                        </select>
                    </div></div></div>
                </div>
            </div>
            <div class="x_content">
                <div class="btn-row center">
                    <button class="btn btn-success" type="submit">검색하기</button>
                    <button class="btn btn-success" type="button" id="btn-main-db-excel">엑셀받기</button>
                    <button class="btn btn-dark" type="reset">초기화</button>
                </div>
            </div>
        </div>
    </form>

    <div class="x_panel">
        <div class="x_content">
            <div class="table-responsive">
                <table class="table table-striped jambo_table text-nowrap" id="main-db-list"></table>
            </div>
        </div>
    </div>

    </main>
</div>
<script>
    (function () {
        'use strict';

        // 목록은 주요 컬럼만, 모든 컬럼은 상세 팝업과 엑셀에서 본다
        siemens.dataTable('#main-db-list', {
            // siemens_main_db_cfrm 조회 (MainDbController → EquipmentMapper.xml). 검색 폼의 name 은 EquipmentCondition 의 필드 이름과 같다
            url: '/snowflake/mainDb/list',
            serverPaging: true,     // 한 페이지(100건)씩 서버에서 조회
            form: '#search-form',
            columns: [
                // Equipment No 를 누르면 상세 팝업 (아래의 main-db-detail 클릭 처리)
                ['equipmentNo', 'Equipment No', {
                    render: function (v) {
                        const value = siemens.util.escapeHtml(v);
                        return '<a href="#" class="main-db-detail" data-equipment-no="' + value + '">' + value + '</a>';
                    }
                }],
                ['equipmentName', 'Equipment Name', { className: 'a-left' }],
                ['serialNo', 'Serial No'],
                ['materialNo', 'Material No'],
                ['funcLoc', 'Functional Location'],
                ['bl', 'BL'],
                ['blSub', 'BL sub'],
                ['csRegion', 'CS Region'],
                ['area', 'Area'],
                ['endUserFlocKr', 'End User FLOC KR', { className: 'a-left' }],
                ['cse1', '1st CSE'],
                ['cse2', '2nd CSE'],
                ['active', 'Active'],
                ['contractStatus', 'Contract Status'],
                // maint_* 컬럼에 Snowflake 의 "Warr Start / End Date" 가 들어 있다 (Equipment 참고)
                ['maintStartDate', 'Warr Start Date'],
                ['maintEndDate', 'Warr End Date'],
                ['eosDate', 'Eos Date'],
                ['vip', 'VIP'],
                ['updatedAt', '수정일']
            ]
        });

        // 엑셀받기: 지금의 검색 조건에 맞는 전체 목록, 모든 컬럼
        document.getElementById('btn-main-db-excel').addEventListener('click', async function () {
            await siemens.excel.download('/snowflake/mainDb/excel', '#search-form');
        });

        // 상세 팝업: 목록은 조회할 때마다 다시 그려지므로 표에 한 번만 걸어 두고, 눌린 것이 Equipment No 링크인지 확인한다
        document.getElementById('main-db-list').addEventListener('click', async function (e) {
            const link = e.target.closest('.main-db-detail');
            if (!link) return;
            e.preventDefault();
            await siemens.modal.open('/snowflake/mainDb/form', { equipmentNo: link.dataset.equipmentNo });
        });
    })();
</script>
</body>
</html>
