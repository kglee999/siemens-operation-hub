<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 로그인 화면 (CS Webtool user/login.jsp, 레이아웃 없음). 사번 / 비밀번호 폼을 POST /user/loginProcess 로 보내고 Spring Security 가 확인한다 (폼 로그인).
     실패하면 ?error=LOGIN_NOT_MATCH 로 돌아오고, LoginController 가 넣은 ErrorCode 문구(errorMessage)를 보여 준다.
     사번 / 비밀번호 입력은 CS Webtool 과 같이 local 에서만 보인다 (local 테스트 전용: 모든 사용자가 설정의 테스트 비밀번호로 들어온다). --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <title>Login | Operation Hub</title>
</head>
<body class="login">
<div class="login_wrapper">
    <section class="login_content">
        <form method="post" id="login-form" action="<c:url value='/user/loginProcess'/>">
            <c:if test="${not empty _csrf}">
                <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
            </c:if>
            <h1>Operation Hub</h1>
            <h2>지멘스 헬시니어스 내부 직원<br>전용 페이지입니다.</h2>

            <button type="button" class="btn btn-default btn-lg" id="login-btn-sso">SSO LOGIN</button>
            <p class="login-notice">SHL Global Cyber Security로 SSO 방식으로만 로그인 가능합니다.</p>
            <hr class="button-line">
            <a href="#" class="login-account" id="login-btn-account">계정 등록이 필요하신가요?</a>

            <c:if test="${devMode eq 'local' || devMode eq 'dev'}">
                <div class="login-local">
                    <input type="text" name="login_id" id="login-id" class="form-control" placeholder="사번 입력" autocomplete="username" required autofocus>
                    <input type="password" name="login_pwd" id="login-pwd" class="form-control" placeholder="비밀번호 입력" autocomplete="current-password" required>
                    <c:if test="${not empty errorMessage}">
                        <p class="login-message"><c:out value="${errorMessage}"/></p>
                    </c:if>
                    <button type="submit" class="btn btn-default btn-lg">LOGIN</button>
                    <hr class="button-line">
                </div>
            </c:if>

            <div class="login-links">
                <div><a href="https://www.siemens-healthineers.com/kr/siemens-website-privacy-policy/customer-visits" class="btn-private" target="_blank" rel="noopener">개인 정보 취급 방침</a></div>
                <div><a href="https://www.siemens-healthineers.com/kr/terms-of-use" class="btn-private" target="_blank" rel="noopener">Terms of Use</a></div>
            </div>
        </form>
        <div class="login_logo"><img src="<c:url value='/assets/image/logo_fff.png'/>" alt="Siemens Healthineers"></div>
    </section>
</div>
<script>
    (function () {
        'use strict';

        // SSO(Entra ID) 로그인은 아직 연결 전이다 (CS Webtool 의 /callback/sso/user 는 옮기지 않았다)
        document.getElementById('login-btn-sso').addEventListener('click', function () {

            siemens.alert('SSO 로그인은 아직 연결되지 않았습니다.');
        });

        // 계정 등록 요청 팝업
        document.getElementById('login-btn-account').addEventListener('click', function (e) {

            e.preventDefault();
            siemens.modal.open('/sample/com/account-form', { mode: 'request' });
        });
    })();
</script>
</body>
</html>
