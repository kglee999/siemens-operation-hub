<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- CS Webtool egn/egn_daily.jsp 퍼블. 조회/엑셀은 동작하지 않는 정적 화면(샘플 데이터는 아래 script 에서 그림). --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/egn-status.css'/>">
    <title>CSE/Apps 일별 현황 | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <div class="page-title"><h3>CSE/Apps 일별 현황</h3></div>

    <form id="searchForm" onsubmit="return false;">
        <div class="x_panel">
            <div class="x_content">
                <div class="siemens-row">
                    <div class="siemens-col siemens-col-2"><div class="siemens-fg"><div class="siemens-fg-label"><label>조직설정</label></div><div class="siemens-fg-field"><div class="siemens-selects"><select class="form-select" id="team" name="team" aria-label="Team"><option value="">Team</option><option>APP</option><option>CCC</option><option>CSE</option><option>Others</option></select><select class="form-select" id="region" name="region" aria-label="Region"><option value="">Region</option><option>RE</option><option>RW</option><option>SG</option></select><select class="form-select" id="modality" name="modality" aria-label="Main Modality"><option value="">Main Modality</option><option>ATAX</option><option>CT</option><option>MI</option><option>MR</option></select></div></div></div></div>
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="searchNum">엔지니어명</label></div><div class="siemens-fg-field"><input type="text" class="form-control" id="searchNum" name="searchNum" placeholder="엔지니어명 입력"></div></div></div>
                </div>
                <div class="siemens-row">
                    <div class="siemens-col siemens-col-2"><div class="siemens-fg"><div class="siemens-fg-label"><label for="firstDate">기간</label></div><div class="siemens-fg-field"><div class="input-group siemens-period">
                        <input type="date" class="form-control" id="firstDate" name="firstDate" required>
                        <span class="input-group-text">~</span>
                        <input type="date" class="form-control" id="lastDate" name="lastDate" aria-label="기간 종료" required>
                    </div></div></div></div>
                </div>
            </div>
            <div class="x_content">
                <div class="btn-row center">
                    <button class="btn btn-success" type="button" id="btnSearch">검색하기</button>
                    <button class="btn btn-success" type="button" id="btnExcel">엑셀받기</button>
                </div>
            </div>
        </div>
    </form>

    <div class="alert-line">RPA 문제가 발생하여 업무 시간이 제대로 업데이트되지 않을 수 있습니다.</div>
    <div class="x_panel">
        <div class="x_content">
            <%-- 기간에 따라 열이 바뀌므로 조회할 때마다 열 제목과 목록을 다시 만든다 (아래 script) --%>
            <div>
                <table class="table table-striped jambo_table" id="tableList"></table>
            </div>
        </div>
    </div>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
<script>
        (function () {
            'use strict';

            const $ = id => document.getElementById(id);
            const iso = d => siemens.util.formatDate(d, 'yyyy-MM-dd');
            const WEEK = ['일', '월', '화', '수', '목', '금', '토'];

            // 기본 기간: 이번 달 1일 ~ 말일 (원본 EgnDailyController)
            const today = new Date();
            $('firstDate').value = iso(new Date(today.getFullYear(), today.getMonth(), 1));
            $('lastDate').value = iso(new Date(today.getFullYear(), today.getMonth() + 1, 0));

            let table;

            // 기간에 따라 열이 바뀌므로 조회할 때마다 열 제목(두 줄)과 열을 다시 만든다. 근무시간은 서버에서 조회
            function render() {
                const from = siemens.util.parseDate($('firstDate').value), to = siemens.util.parseDate($('lastDate').value);
                const days = [];
                for (const d = new Date(from); d <= to; d.setDate(d.getDate() + 1)) days.push(new Date(d));

                const hour = (key, i) => ({ data: r => r.hours[key][i].toFixed(2) });
                table = siemens.dataTable('#tableList', {
                    url: '/sample/egn/daily/data',
                    params: siemens.form.toObject('#searchForm'),
                    scroll: 600,
                    empty: '목록이 없습니다.',
                    header: [
                        [{ title: '사번(이름)', rowspan: 2 }].concat(days.map(d => ({ title: iso(d) + '<br>(' + WEEK[d.getDay()] + ')', colspan: 2 }))),
                        days.flatMap(() => [{ title: '정상' }, { title: '연장' }])
                    ],
                    columns: [{ data: r => r.pernr + ' (' + r.name + ')' }].concat(days.flatMap(d => [hour(iso(d), 0), hour(iso(d), 1)]))
                });
            }

            // 기간 검사 (원본 daterangepicker dateLimit: 2개월)
            function valid() {
                const f = $('firstDate').value, l = $('lastDate').value;
                if (!f || !l) { siemens.toast('기간을 입력하세요.', 'warning'); return false; }
                if (f > l) { siemens.toast('시작일이 종료일보다 늦습니다.', 'warning'); return false; }
                const limit = siemens.util.parseDate(f);
                limit.setMonth(limit.getMonth() + 2);
                if (siemens.util.parseDate(l) > limit) { siemens.toast('기간은 최대 2개월까지 조회할 수 있습니다.', 'warning'); return false; }
                return true;
            }

            $('btnSearch').addEventListener('click', () => { if (valid()) render(); });
            siemens.form.onEnter($('searchNum'), () => $('btnSearch').click());
            $('btnExcel').addEventListener('click', () => siemens.toast('엑셀 파일을 다운로드합니다.', 'success'));

            render();
        })();
    </script>
</body>
</html>
