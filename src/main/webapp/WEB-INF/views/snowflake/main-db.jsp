<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Main DB: Snowflake 에서 받아 배치가 반영한 장비 정보(siemens_main_db_cfrm) 조회 (MainDbController, 주소 /snowflake/mainDb).
     조회만 한다 (값은 Snowflake 수신 배치만 바꾼다). Active 가 ACTV 이고 BL 이 US 가 아닌 장비만 보인다 (EquipmentMapper.xml).
     Equipment No 를 누르면 여는 상세 팝업(main-db-form.jsp)은 우선 꺼 두었다 --%>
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
                    <%-- BL 은 묶은 값 (MainDbType.MAIN_DB_BL: 값은 이름, 보이는 글자는 title. MI Cycl / MI PET 등은 MI, VAR CTH 는 CT 로 묶인다) --%>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-bl">BL</label></div><div class="siemens-fg-field">
                        <select class="form-select" id="search-bl" name="bl">
                            <option value="">전체</option>
                            <c:forEach var="bl" items="${blList}"><option value="<c:out value='${bl.name()}'/>"><c:out value="${bl.title}"/></option></c:forEach>
                        </select>
                    </div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-cs-region">CS Region</label></div><div class="siemens-fg-field">
                        <select class="form-select" id="search-cs-region" name="csRegion">
                            <option value="">전체</option>
                            <c:forEach var="region" items="${csRegionList}"><option value="<c:out value='${region}'/>"><c:out value="${region}"/></option></c:forEach>
                        </select>
                    </div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-contract-status">Contract Status</label></div><div class="siemens-fg-field">
                        <select class="form-select" id="search-contract-status" name="contractStatus">
                            <option value="">전체</option>
                            <c:forEach var="status" items="${contractStatusList}"><option value="<c:out value='${status}'/>"><c:out value="${status}"/></option></c:forEach>
                        </select>
                    </div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-end-user-floc-kr">End User FLOC KR</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-end-user-floc-kr" name="endUserFlocKr" placeholder="End User FLOC KR 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-equipment-name">Equipment Name</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-equipment-name" name="equipmentName" placeholder="Equipment Name 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-func-loc">Functional Location</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-func-loc" name="funcLoc" placeholder="Functional Location 입력"></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-serial-no">Serial No</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-serial-no" name="serialNo" placeholder="Serial No 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-equipment-no">Equipment No</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-equipment-no" name="equipmentNo" placeholder="Equipment No 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-service-by">Service by</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="search-service-by" name="serviceBy" placeholder="Service by 입력"></div></div></div>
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

        // 목록은 주요 컬럼만, 모든 컬럼은 엑셀에서 본다
        siemens.dataTable('#main-db-list', {
            // siemens_main_db_cfrm 조회 (MainDbController → EquipmentMapper.xml). 검색 폼의 name 은 EquipmentCondition 의 필드 이름과 같다
            url: '/snowflake/mainDb/list',
            serverPaging: true,     // 한 페이지(100건)씩 서버에서 조회
            form: '#search-form',
            columns: [
                ['bl', 'BL'],
                ['blSub', 'Sub BL'],
                ['csRegion', 'CS Region'],
                ['endUserFlocKr', 'End User FLOC KR', { className: 'a-left' }],
                ['equipmentName', 'Equipment Name', { className: 'a-left' }],
                ['funcLoc', 'Functional Location'],
                ['serialNo', 'Serial No'],
                // 상세 팝업(main-db-form.jsp)은 우선 꺼 두어 링크 없이 보여 준다
                ['equipmentNo', 'Equipment No'],
                ['contractStatus', 'Contract Status'],
                ['serviceBy', 'Service by'],
                ['cse1', '1st CSE'],
                ['cse2', '2nd CSE'],
                ['applicationBy', 'Application by'],
                ['applicationType', 'Application Type'],
                ['vip', 'VIP']
            ]
        });

        // 엑셀받기: 지금의 검색 조건에 맞는 전체 목록, 모든 컬럼
        document.getElementById('btn-main-db-excel').addEventListener('click', async function () {
            await siemens.excel.download('/snowflake/mainDb/excel', '#search-form');
        });
    })();
</script>
</body>
</html>
