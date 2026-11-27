<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 공통 <head> 내용. 각 페이지의 <head> 안에서 <%@ include file="/WEB-INF/views/include/head.jsp" %> 로 포함한다.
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
<link rel="stylesheet" href="<c:url value='/assets/css/style.css'/>">
