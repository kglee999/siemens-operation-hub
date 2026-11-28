<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Real-time 모니터링 비교 2: vis-timeline 8.5.4 (Apache-2.0 또는 MIT, 무료). Ctrl+휠 확대, 끌어서 이동 지원.
     모양은 CS Webtool egn_real.jsp (FullCalendar 리소스 타임라인) 에 맞춤. --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/vendor/vis-timeline-8.5.4/vis-timeline-graph2d.min.css'/>">
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/egn-real.css'/>">
    <title>Real-time 모니터링 (vis-timeline) | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <%-- 제목, 검색, 범례. 범례가 든 패널(x_panel > x_content)이 열린 채로 끝나므로 타임라인 뒤에서 닫는다 --%>
    <jsp:include page="/WEB-INF/views/sample/egn/_real-head.jsp">
        <jsp:param name="mode" value="vis"/>
        <jsp:param name="desc" value="vis-timeline (Apache-2.0 / MIT) · Ctrl+휠 확대, 끌어서 이동"/>
    </jsp:include>
            <div class="rt-vis" id="timeline"></div>
        </div>
    </div>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
<script src="<c:url value='/assets/vendor/vis-timeline-8.5.4/vis-timeline-graph2d.min.js'/>"></script>
<script>
    (function () {
        'use strict';

        const esc = siemens.util.escapeHtml;
        const HOUR = 60 * 60 * 1000;
        const groups = new vis.DataSet();
        const items = new vis.DataSet();
        let timeline = null;

        // 보이는 구간: 현재시각 2시간 전부터 10시간 (다른 날짜면 07시부터)
        function moveWindow(data) {
            const day = new Date(data.date + 'T00:00:00').getTime();
            let from = data.now.substring(0, 10) === data.date ? Math.max(day, new Date(data.now).getTime() - 2 * HOUR) : day + 7 * HOUR;
            from = Math.min(from, day + 14 * HOUR);
            timeline.setOptions({ min: day, max: day + 24 * HOUR });
            timeline.setWindow(from, from + 10 * HOUR, { animation: false });
        }

        function render(data, first) {
            groups.clear();
            groups.add(data.resources.map(function (r, i) {
                return { id: r.id, order: i, content: esc(r.name), className: r.pmts === 'TS' ? 'rt-ts' : '' };
            }));
            items.clear();
            items.add(data.events.map(function (e, i) {
                return { id: i, group: e.resourceId, start: e.start, end: e.end, content: e.html, title: e.html, style: 'background-color:' + e.color };
            }));

            // 타임라인은 처음 한 번만 만들고, 그 뒤에는 데이터만 바꾼다 (확대·이동 상태 유지)
            if (!timeline) {
                timeline = new vis.Timeline(document.getElementById('timeline'), items, groups, {
                    height: '600px',
                    zoomMin: 2 * HOUR,
                    zoomKey: 'ctrlKey',                // Ctrl + 휠로 확대 (그냥 휠은 세로 스크롤)
                    verticalScroll: true,
                    stack: false,
                    orientation: 'top',
                    selectable: false,
                    showCurrentTime: true,
                    showMajorLabels: false,
                    groupOrder: 'order',
                    margin: { item: { horizontal: 0, vertical: 5 }, axis: 5 },
                    timeAxis: { scale: 'hour', step: 1 },
                    format: { minorLabels: function (date) { return realMonitor.hourLabel(new Date(date.valueOf()).getHours()); } }
                });
            }
            if (first) moveWindow(data);
        }

        realMonitor.start(render);
    })();
</script>
</body>
</html>
