<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Real-time 모니터링 비교 1: 라이브러리 없이 HTML/CSS 로 그린 타임라인 (라이선스 없음).
     모양은 CS Webtool egn_real.jsp (FullCalendar 리소스 타임라인) 에 맞춤: 이름 열 180px, 30분 칸, 높이 600px. --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/egn-real.css'/>">
    <title>Real-time 모니터링 (직접 구현) | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <%-- 제목, 검색, 범례. 범례가 든 패널(x_panel > x_content)이 열린 채로 끝나므로 타임라인 뒤에서 닫는다 --%>
    <jsp:include page="/WEB-INF/views/sample/egn/_real-head.jsp">
        <jsp:param name="mode" value="plain"/>
        <jsp:param name="desc" value="라이브러리 없음"/>
    </jsp:include>
            <div class="rt-plain" id="timeline"></div>
        </div>
    </div>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
<script>
    (function () {
        'use strict';

        const esc = siemens.util.escapeHtml;
        const SLOT = 30;          // 30분 한 칸의 너비(px). egn-real.css 의 --rt-slot 과 같은 값
        const NAME = 180;         // 이름 열 너비(px)
        const box = document.getElementById('timeline');

        // 시각 → 트랙 안의 위치(px)
        function x(iso) { return realMonitor.minutes(iso) / 30 * SLOT; }

        function render(data, first) {
            const scroll = [box.scrollLeft, box.scrollTop];

            let hours = '';
            for (let h = 0; h < 24; h++) hours += '<div class="rt-hour">' + realMonitor.hourLabel(h) + '</div>';

            const rows = data.resources.map(function (r) {
                const bars = data.events.filter(function (e) { return e.resourceId === r.id; }).map(function (e) {
                    return '<div class="rt-event" style="left:' + x(e.start) + 'px;width:' + (x(e.end) - x(e.start)) + 'px;background-color:' + e.color + '" data-html="' + esc(e.html) + '">' + e.html + '</div>';
                }).join('');
                return '<div class="rt-row"><div class="rt-name' + (r.pmts === 'TS' ? ' rt-ts' : '') + '">' + esc(r.name) + '</div><div class="rt-track">' + bars + '</div></div>';
            }).join('');

            // 현재시각 선은 오늘을 볼 때만
            const now = data.now.substring(0, 10) === data.date ? '<div class="rt-now" style="left:' + (NAME + x(data.now)) + 'px"></div>' : '';

            box.innerHTML = '<div class="rt-inner">' +
                '<div class="rt-row rt-head"><div class="rt-name">모니터링</div><div class="rt-track rt-hours">' + hours + '</div></div>' +
                rows + now + '</div>';
            box.querySelectorAll('.rt-event').forEach(function (el) { realMonitor.popover(el, el.dataset.html); });

            // 처음에는 현재시각이 보이는 위치로, 주기 갱신 때는 보던 위치 그대로
            if (first) box.scrollLeft = Math.max(0, x(data.now) - 200);
            else { box.scrollLeft = scroll[0]; box.scrollTop = scroll[1]; }
        }

        realMonitor.start(render);
    })();
</script>
</body>
</html>
