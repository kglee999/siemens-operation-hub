<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- CS Webtool user/login.jsp 와 같은 구성의 로그인 화면 (레이아웃 없음). SSO 이동/로그인 처리는 동작하지 않는 정적 화면.
     사번/비밀번호 입력은 원본과 같이 devMode 가 local 일 때만 보인다. --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <title>Login | Operation Hub</title>
</head>
<body class="login">
<div class="login_wrapper">
    <section class="login_content">
        <form method="post" name="loginForm" id="loginForm" action="<c:url value='/user/loginProcess'/>" onsubmit="return false;">
            <h1>Operation Hub</h1>
            <h2>지멘스 헬시니어스 내부 직원<br>전용 페이지입니다.</h2>

            <button type="button" class="btn btn-default btn-lg" id="btnSso">SSO LOGIN</button>
            <p class="login-notice">SHL Global Cyber Security로 SSO 방식으로만 로그인 가능합니다.</p>
            <hr class="button-line">
            <a href="#" class="login-account" data-modal-url="<c:url value='/sample/com/account-form?mode=request'/>">계정 등록이 필요하신가요?</a>

            <c:if test="${devMode eq 'local'}">
                <div class="login-local">
                    <input type="text" name="login_id" id="login_id" class="form-control" placeholder="사번 입력" required>
                    <input type="password" name="login_pwd" class="form-control" placeholder="비밀번호 입력" required>
                    <c:choose>
                        <c:when test="${error eq 'LOCK_USER'}">
                            <p class="login-message">비밀번호 입력 횟수를 초과하였습니다.<br>CCC로 비밀번호 초기화 문의 부탁드립니다.</p>
                        </c:when>
                        <c:when test="${error eq 'NOT_MATCH_PWD' || error eq 'NOT_MATCH_ID'}">
                            <p class="login-message">입력하신 사번 혹은 비밀번호를 다시 확인해주세요. 비밀번호 5회 이상 오류 시 로그인이 제한됩니다.</p>
                        </c:when>
                    </c:choose>
                    <button type="submit" class="btn btn-default btn-lg">LOGIN</button>
                    <hr class="button-line">
                </div>
            </c:if>

            <div class="login-links">
                <div><a href="#" class="btn-private" id="btnPrivacy">개인 정보 취급 방침</a></div>
                <div><a href="#" class="btn-private" id="btnTerms">Terms of Use</a></div>
            </div>
        </form>
        <div class="login_logo"><img src="<c:url value='/assets/image/logo_fff.png'/>" alt="Siemens Healthineers"></div>
    </section>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
<script>
    (function () {
        'use strict';

        // SSO 주소(azureUrl)는 서버에서 내려준다. 퍼블 단계에서는 안내만 표시
        document.getElementById('btnSso').addEventListener('click', function () {
            siemens.toast('SSO 로그인 화면으로 이동합니다.', 'info');
        });
        // 개인 정보 취급 방침 / Terms of Use 팝업은 아직 퍼블 전
        ['btnPrivacy', 'btnTerms'].forEach(function (id) {
            document.getElementById(id).addEventListener('click', function (e) {
                e.preventDefault();
                siemens.toast('준비 중인 화면입니다.', 'info');
            });
        });
    })();
</script>
</body>
</html>
