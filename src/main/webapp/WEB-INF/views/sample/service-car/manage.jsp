<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- CS Webtool serviceCar/serviceCar_manage.jsp 퍼블. 조회/저장은 동작하지 않는 정적 화면. --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/service-car.css'/>">
    <title>차량관리 | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <div class="page-title">
        <h3>차량 관리</h3>
    </div>

    <form id="searchForm" method="get" action="<c:url value='/sample/service-car/manage'/>">
        <input type="hidden" name="pageNo" value="1">
        <div class="x_panel">
            <div class="x_content">
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label>차량구분</label></div><div class="siemens-fg-field"><div class="siemens-radio"><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="searchType" id="searchType10" value="" checked><label class="form-check-label" for="searchType10">전체</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="searchType" id="searchType11" value="C"><label class="form-check-label" for="searchType11">회사</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="searchType" id="searchType12" value="P"><label class="form-check-label" for="searchType12">개인</label></div></div></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="searchNum">차량번호</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="searchNum" name="searchNum" placeholder="차량번호 입력"></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="searchNum2">차량사용자</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="searchNum2" name="searchNum2" placeholder="이름 또는 사번 입력"></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label>입력제한(1개월)</label></div><div class="siemens-fg-field"><div class="siemens-radio"><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="searchType2" id="searchType20" value="" checked><label class="form-check-label" for="searchType20">전체</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="searchType2" id="searchType21" value="Y"><label class="form-check-label" for="searchType21">제한</label></div><div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="searchType2" id="searchType22" value="N"><label class="form-check-label" for="searchType22">미제한</label></div></div></div></div></div>
                </div>
            </div>
            <div class="x_content">
                <div class="btn-row center">
                    <button class="btn btn-success" type="submit">검색하기</button>
                    <button class="btn btn-success" type="button" id="btnExcel">다운로드</button>
                </div>
            </div>
        </div>
    </form>

    <div class="btn-row end mb-1">
        <button class="btn btn-success" type="button" id="btnCarAdd" data-bs-toggle="modal" data-bs-target="#svcManageAddModal">등록하기</button>
    </div>
    <div class="x_panel">
        <div class="x_content">
            <div class="table-responsive">
                <table class="table table-striped jambo_table" id="tableList">
                    <thead>
                    <tr>
                        <th>차량번호</th>
                        <th>차종</th>
                        <th>차량구분</th>
                        <th>계약시작일</th>
                        <th>계약종료일</th>
                        <th>입력제한<br>(1개월)</th>
                        <th>차량사용자</th>
                        <th>취득/개시일</th>
                        <th>처분/종료일</th>
                        <th>등록일</th>
                        <th>수정일</th>
                        <th></th>
                    </tr>
                    </thead>
                    <tbody>
                    <!-- data-*: 수정/처분 모달에 넘길 값 -->
                    <tr data-car="12가 3456|쏘나타|C|Y|2025-03-01|2028-02-29" data-user="홍길동|E10012|2026-07-01|">
                        <td rowspan="2"><a href="#" class="btn-car-modify" data-bs-toggle="modal" data-bs-target="#svcManageAddModal">12가 3456</a></td>
                        <td rowspan="2">쏘나타</td>
                        <td rowspan="2">회사</td>
                        <td rowspan="2">2025-03-01</td>
                        <td rowspan="2">2028-02-29</td>
                        <td rowspan="2">제한</td>
                        <td>홍길동(E10012)</td>
                        <td>2026-07-01</td>
                        <td></td>
                        <td>2026-06-28 14:20</td>
                        <td>2026-06-28 14:20</td>
                        <td><button type="button" class="btn btn-info btn-car-user" data-bs-toggle="modal" data-bs-target="#svcManageUserModal">처분/종료</button></td>
                    </tr>
                    <tr data-car="12가 3456|쏘나타|C|Y|2025-03-01|2028-02-29" data-user="김민준|E10231|2025-03-01|2026-06-30">
                        <td>김민준(E10231)</td>
                        <td>2025-03-01</td>
                        <td>2026-06-30</td>
                        <td>2025-02-27 10:15</td>
                        <td>2026-06-28 14:18</td>
                        <td><button type="button" class="btn btn-info btn-car-user" data-bs-toggle="modal" data-bs-target="#svcManageUserModal">처분/종료</button></td>
                    </tr>
                    <tr data-car="34나 7890|그랜저|C|Y|2024-09-01|2027-08-31" data-user="이서연|E10544|2024-09-01|">
                        <td><a href="#" class="btn-car-modify" data-bs-toggle="modal" data-bs-target="#svcManageAddModal">34나 7890</a></td>
                        <td>그랜저</td>
                        <td>회사</td>
                        <td>2024-09-01</td>
                        <td>2027-08-31</td>
                        <td>제한</td>
                        <td>이서연(E10544)</td>
                        <td>2024-09-01</td>
                        <td></td>
                        <td>2024-08-26 09:41</td>
                        <td>2025-11-03 16:02</td>
                        <td><button type="button" class="btn btn-info btn-car-user" data-bs-toggle="modal" data-bs-target="#svcManageUserModal">처분/종료</button></td>
                    </tr>
                    <tr data-car="56다 1122|K5|P|N||" data-user="박지훈|E10388|2025-01-15|">
                        <td><a href="#" class="btn-car-modify" data-bs-toggle="modal" data-bs-target="#svcManageAddModal">56다 1122</a></td>
                        <td>K5</td>
                        <td>개인</td>
                        <td></td>
                        <td></td>
                        <td>미제한</td>
                        <td>박지훈(E10388)</td>
                        <td>2025-01-15</td>
                        <td></td>
                        <td>2025-01-14 11:30</td>
                        <td>2025-01-14 11:30</td>
                        <td><button type="button" class="btn btn-info btn-car-user" data-bs-toggle="modal" data-bs-target="#svcManageUserModal">처분/종료</button></td>
                    </tr>
                    <tr data-car="78라 3344|투싼|C|Y|2026-01-01|2028-12-31" data-user="최유진|E10790|2026-01-02|">
                        <td><a href="#" class="btn-car-modify" data-bs-toggle="modal" data-bs-target="#svcManageAddModal">78라 3344</a></td>
                        <td>투싼</td>
                        <td>회사</td>
                        <td>2026-01-01</td>
                        <td>2028-12-31</td>
                        <td>제한</td>
                        <td>최유진(E10790)</td>
                        <td>2026-01-02</td>
                        <td></td>
                        <td>2025-12-22 15:07</td>
                        <td>2025-12-22 15:07</td>
                        <td><button type="button" class="btn btn-info btn-car-user" data-bs-toggle="modal" data-bs-target="#svcManageUserModal">처분/종료</button></td>
                    </tr>
                    <tr data-car="90마 5566|아반떼|C|Y|2023-05-01|2026-04-30" data-user="강도현|E10120|2023-05-01|2026-04-30">
                        <td><a href="#" class="btn-car-modify" data-bs-toggle="modal" data-bs-target="#svcManageAddModal">90마 5566</a></td>
                        <td>아반떼</td>
                        <td>회사</td>
                        <td>2023-05-01</td>
                        <td>2026-04-30</td>
                        <td>제한</td>
                        <td>강도현(E10120)</td>
                        <td>2023-05-01</td>
                        <td>2026-04-30</td>
                        <td>2023-04-24 13:52</td>
                        <td>2026-04-30 17:45</td>
                        <td><button type="button" class="btn btn-info btn-car-user" data-bs-toggle="modal" data-bs-target="#svcManageUserModal">처분/종료</button></td>
                    </tr>
                    <tr data-car="11바 7788|스포티지|P|N||" data-user="윤서준|E10655|2024-03-04|">
                        <td><a href="#" class="btn-car-modify" data-bs-toggle="modal" data-bs-target="#svcManageAddModal">11바 7788</a></td>
                        <td>스포티지</td>
                        <td>개인</td>
                        <td></td>
                        <td></td>
                        <td>미제한</td>
                        <td>윤서준(E10655)</td>
                        <td>2024-03-04</td>
                        <td></td>
                        <td>2024-02-29 10:03</td>
                        <td>2024-02-29 10:03</td>
                        <td><button type="button" class="btn btn-info btn-car-user" data-bs-toggle="modal" data-bs-target="#svcManageUserModal">처분/종료</button></td>
                    </tr>
                    <tr data-car="22사 9900|카니발|C|Y|2026-10-01|2029-09-30" data-user="||">
                        <td><a href="#" class="btn-car-modify" data-bs-toggle="modal" data-bs-target="#svcManageAddModal">22사 9900</a></td>
                        <td>카니발</td>
                        <td>회사</td>
                        <td>2026-10-01</td>
                        <td>2029-09-30</td>
                        <td>제한</td>
                        <td></td>
                        <td></td>
                        <td></td>
                        <td>2026-10-20 09:12</td>
                        <td>2026-10-20 09:12</td>
                        <td><button type="button" class="btn btn-info btn-car-user" data-bs-toggle="modal" data-bs-target="#svcManageUserModal">처분/종료</button></td>
                    </tr>
                    </tbody>
                </table>
            </div>

            <nav aria-label="페이지 이동">
                <ul class="pagination">
                    <li class="page-item"><a class="page-link" href="#" aria-label="처음">&laquo;</a></li>
                    <li class="page-item active" aria-current="page"><a class="page-link" href="#">1</a></li>
                    <li class="page-item"><a class="page-link" href="#">2</a></li>
                    <li class="page-item"><a class="page-link" href="#" aria-label="마지막">&raquo;</a></li>
                </ul>
            </nav>
        </div>
    </div>
    <jsp:include page="/WEB-INF/views/sample/service-car/_manage-add-modal.jsp"/>
    <jsp:include page="/WEB-INF/views/sample/service-car/_manage-user-modal.jsp"/>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
</body>
</html>
