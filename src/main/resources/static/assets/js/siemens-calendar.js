// FullCalendar 7 공통 기본값 (jQuery 없음). include/head.jsp 가 FullCalendar 와 이 파일을 모든 화면에 불러온다.
// 모양은 style.css 의 #CALENDAR 영역 (.siemens-calendar) 에서 CS Webtool(FullCalendar 3) 에 맞춤.
//
// 사용: const calendar = siemens.calendar('#calendar', { events: [...] });   // 화면별 옵션만 넘기면 됨
// 일정별 색: v7 에서는 color / contrastColor 를 쓴다 (v3 의 backgroundColor / textColor 는 무시됨).
(function () {
    'use strict';

    const siemens = window.siemens = window.siemens || {};

    const DEFAULTS = {
        locale: 'ko',
        initialView: 'dayGridMonth',
        // CS Webtool: 왼쪽 이전/다음/오늘, 가운데 제목, 오른쪽 월/주/일
        headerToolbar: {
            left: 'prev,next today',
            center: 'title',
            right: 'dayGridMonth,timeGridWeek,timeGridDay'
        },
        height: 'auto',
        dayMaxEvents: true,
        fixedWeekCount: false,
        eventDisplay: 'block'
    };

    // 캘린더를 만들고 바로 그림. target 은 요소 또는 선택자. Calendar 객체 반환
    siemens.calendar = function (target, options) {
        const calendarElement = siemens.converter.toElement(target);
        calendarElement.classList.add('siemens-calendar');

        const calendar = new FullCalendar.Calendar(calendarElement, Object.assign({}, DEFAULTS, options));
        calendar.render();
        return calendar;
    };
})();
