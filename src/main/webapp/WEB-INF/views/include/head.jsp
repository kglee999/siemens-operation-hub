<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 공통 <head> 내용: 메타, 공통 CSS, 공통 스크립트 전부. 각 페이지의 <head> 안에서 <%@ include file="/WEB-INF/views/include/head.jsp" %> 로 포함한다.
     화면별 CSS 는 이 include 뒤에 <link> 로 추가하면 style.css 뒤에 적용된다. --%>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<meta name="context-path" content="<c:out value='${pageContext.request.contextPath}'/>">
<%-- CSRF 토큰 (Spring Security). siemens.fetch 가 읽어서 요청 헤더로 보낸다 --%>
<c:if test="${not empty _csrf}">
<meta name="_csrf" content="<c:out value='${_csrf.token}'/>">
<meta name="_csrf_header" content="<c:out value='${_csrf.headerName}'/>">
</c:if>
<link rel="stylesheet" href="<c:url value='/assets/vendor/bootstrap-5.3.8/css/bootstrap.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/vendor/bootstrap-icons-1.13.2/bootstrap-icons.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/vendor/datatables-3.1.4/css/dataTables.bootstrap5.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/vendor/datatables-columncontrol-2.1.3/css/columnControl.bootstrap5.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/css/style.css'/>">
<%-- 그리드(Handsontable), 달력(FullCalendar) CSS --%>
<link rel="stylesheet" href="<c:url value='/assets/vendor/handsontable-6.2.2/handsontable.full.min.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/vendor/fullcalendar-7.1.3/skeleton.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/vendor/fullcalendar-7.1.3/themes/classic/theme.css'/>">
<link rel="stylesheet" href="<c:url value='/assets/vendor/fullcalendar-7.1.3/themes/classic/palette.css'/>">

<%-- 공통 스크립트. 화면의 <script> 가 바로 쓸 수 있도록 defer/async 없이 순서대로 읽는다 --%>
<script src="<c:url value='/assets/vendor/bootstrap-5.3.8/js/bootstrap.bundle.min.js'/>"></script>
<script src="<c:url value='/assets/js/common.js'/>"></script>
<script src="<c:url value='/assets/js/siemens.js'/>"></script>
<%-- 목록 테이블(DataTables): siemens.dataTable --%>
<script src="<c:url value='/assets/vendor/datatables-3.1.4/js/dataTables.min.js'/>"></script>
<script src="<c:url value='/assets/vendor/datatables-3.1.4/js/dataTables.bootstrap5.min.js'/>"></script>
<script src="<c:url value='/assets/vendor/datatables-columncontrol-2.1.3/js/dataTables.columnControl.min.js'/>"></script>
<script src="<c:url value='/assets/vendor/datatables-columncontrol-2.1.3/js/columnControl.bootstrap5.min.js'/>"></script>
<script src="<c:url value='/assets/js/siemens-datatables.js'/>"></script>
<%-- 그리드(Handsontable): siemens.grid --%>
<script src="<c:url value='/assets/vendor/handsontable-6.2.2/handsontable.full.min.js'/>"></script>
<script src="<c:url value='/assets/vendor/handsontable-6.2.2/languages/ko-KR.min.js'/>"></script>
<script src="<c:url value='/assets/js/siemens-handsontable.js'/>"></script>
<%-- 달력(FullCalendar): siemens.calendar --%>
<script src="<c:url value='/assets/vendor/fullcalendar-7.1.3/fullcalendar.global.js'/>"></script>
<script src="<c:url value='/assets/vendor/fullcalendar-7.1.3/themes/classic/classic.global.js'/>"></script>
<script src="<c:url value='/assets/vendor/fullcalendar-7.1.3/locales/ko.global.js'/>"></script>
<script src="<c:url value='/assets/js/siemens-calendar.js'/>"></script>
<%-- 장비 검색(Functional Location / Serial No): siemens.equipment --%>
<script src="<c:url value='/assets/js/siemens-equipment.js'/>"></script>
<%-- 장비의 기존 노티 목록: siemens.notification --%>
<script src="<c:url value='/assets/js/siemens-notification.js'/>"></script>
<%-- siemens.alert / confirm 메시지 모달 틀 (<template>) --%>
<%@ include file="/WEB-INF/views/include/message-modal.jsp" %>
