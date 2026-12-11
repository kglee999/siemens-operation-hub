<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 공통 오류 화면. 화면(JSP) 요청에서 오류가 나면 Spring Boot 의 BasicErrorController 가 뷰 이름 error 로 이 화면을 연다 (Whitelabel Error Page 대신).
     status 는 Boot 가 넣는 HTTP 상태 코드. ajax 요청의 오류는 GlobalExceptionHandler / SessionExpiredHandler 의 JSON 이라 이 화면을 쓰지 않는다. --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <title>오류 | Operation Hub</title>
</head>
<body class="login">
<div class="login_wrapper">
    <section class="login_content">
        <h1><c:out value="${status}"/></h1>
        <h2>
            <c:choose>
                <c:when test="${status eq 404}">요청하신 페이지를 찾을 수 없습니다.</c:when>
                <c:when test="${status eq 403}">이 페이지에 접근할 권한이 없습니다.</c:when>
                <c:when test="${status eq 400}">잘못된 요청입니다.</c:when>
                <c:when test="${status eq 405}">허용되지 않는 요청 방식입니다.</c:when>
                <c:otherwise>처리 중 오류가 발생했습니다.<br>잠시 후 다시 시도해 주세요.</c:otherwise>
            </c:choose>
        </h2>
        <hr class="button-line">
        <a href="<c:url value='/'/>" class="btn btn-default btn-lg">홈으로</a>
    </section>
</div>
</body>
</html>
