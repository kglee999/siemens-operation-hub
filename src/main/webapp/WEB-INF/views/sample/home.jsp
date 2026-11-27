<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 퍼블 완료 페이지 목록. 새 화면을 퍼블하면 resources/sample/data/home.json 에 한 줄 추가한다. --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <title>HOME | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col operation-page" role="main">
        <div class="page-title">
            <h3>퍼블 페이지 목록</h3>
        </div>

        <div class="x_panel">
            <div class="x_content">
                <div class="table-responsive">
                    <table class="table table-striped jambo_table" id="menuList"></table>
                </div>
            </div>
        </div>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
<script>
    (function () {
        'use strict';

        var esc = siemens.util.escapeHtml;

        siemens.dataTable('#menuList', {
            url: '/sample/data/home',
            columns: [
                ['menu', '메뉴'],
                ['name', '화면', { render: function (v, type, r) { return '<a href="' + esc(siemens.url(r.url)) + '">' + esc(v) + '</a>'; } }],
                ['url', 'URL']
            ]
        });
    })();
</script>
</body>
</html>
