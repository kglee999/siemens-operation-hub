<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 로그인 사용자 표시와 로그아웃. 로그인 사용자는 Spring Security 의 인증 정보(principal = LoginVO).
     근로시간 줄은 아직 고정 샘플 값이다. --%>
<c:set var="loginUser" value="${pageContext.request.userPrincipal.principal}"/>
<header class="top_nav">
    <div class="nav_menu">
        <button type="button" id="menu_toggle" aria-label="메뉴 열기/닫기"><span class="bars"></span></button>
        <h2 class="mobile-brand"><a href="<c:url value='/'/>">Operation Hub</a></h2>

        <div class="user-profile">
            <span class="part"><c:out value="${loginUser.team}"/></span>
            <div class="user_info">
                <span class="user_name"><a href="#"><c:out value="${not empty loginUser.korName ? loginUser.korName : loginUser.name}"/> 접속중</a></span>
                <span class="user_time">금주 근로 32.0 / 연장 2.0</span>
            </div>
            <form id="logout-form" method="post" action="<c:url value='/logout'/>" class="d-none">
                <c:if test="${not empty _csrf}">
                    <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                </c:if>
            </form>
            <a href="#" class="user_logout" title="로그아웃">LOGOUT</a>
        </div>
    </div>
</header>
