<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Real-time 모니터링 비교 3: EventCalendar 5.18.1 (vkurko/calendar, MIT, 무료). FullCalendar 와 비슷한 옵션의 리소스 타임라인 뷰.
     모양은 CS Webtool egn_real.jsp (FullCalendar 리소스 타임라인) 에 맞춤. --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/vendor/event-calendar-5.18.1/event-calendar.min.css'/>">
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/egn-real.css'/>">
    <title>Real-time 모니터링 (EventCalendar) | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <%-- 제목, 검색, 범례. 범례가 든 패널(x_panel > x_content)이 열린 채로 끝나므로 타임라인 뒤에서 닫는다 --%>
    <jsp:include page="/WEB-INF/views/sample/egn/_real-head.jsp">
        <jsp:param name="mode" value="ec"/>
        <jsp:param name="desc" value="EventCalendar (MIT) · FullCalendar 와 비슷한 옵션"/>
    </jsp:include>
            <div class="rt-ec" id="timeline"></div>
        </div>
    </div>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
<script src="<c:url value='/assets/vendor/event-calendar-5.18.1/event-calendar.min.js'/>"></script>
<script>
    (function () {
        'use strict';

        let calendar = null;

        function render(data, first) {
            const resources = data.resources.map(function (r) {
                return { id: r.id, title: r.name, extendedProps: { pmts: r.pmts } };
            });
            const events = data.events.map(function (e, i) {
                return { id: i, resourceId: e.resourceId, title: e.title, start: e.start, end: e.end, backgroundColor: e.color, textColor: '#fff', extendedProps: { html: e.html } };
            });

            // 달력은 처음 한 번만 만들고, 그 뒤에는 데이터만 바꾼다
            if (calendar) {
                if (first) calendar.setOption('date', data.date);
                calendar.setOption('resources', resources);
                calendar.setOption('events', events);
                return;
            }
            calendar = EventCalendar.create(document.getElementById('timeline'), {
                view: 'resourceTimelineDay',
                date: data.date,
                locale: 'ko',
                headerToolbar: { start: '', center: '', end: '' },
                height: '600px',
                slotDuration: '00:30',
                slotLabelInterval: '01:00',
                slotWidth: 30,
                slotLabelFormat: function (date) { return realMonitor.hourLabel(date.getHours()); },
                scrollTime: data.now.substring(11, 13) + ':00:00',   // 현재시각이 보이는 위치로
                nowIndicator: true,
                editable: false,
                resources: resources,
                events: events,
                // 일정 글자 3줄 (제목 / 시간 / 걸린 시간)
                eventContent: function (info) { return { html: info.event.extendedProps.html }; },
                eventDidMount: function (info) { realMonitor.popover(info.el, info.event.extendedProps.html); },
                // TS 엔지니어는 파란 글자
                resourceLabelContent: function (info) {
                    const esc = siemens.util.escapeHtml;
                    return { html: '<span' + (info.resource.extendedProps.pmts === 'TS' ? ' class="rt-ts"' : '') + '>' + esc(info.resource.title) + '</span>' };
                }
            });
        }

        realMonitor.start(render);
    })();
</script>
</body>
</html>
