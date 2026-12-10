// FullCalendar 7 공통 기본값 (jQuery 없음). include/head.jsp 가 FullCalendar 와 이 파일을 모든 화면에 불러온다.
// 모양은 style.css 의 #CALENDAR 영역 (.siemens-calendar) 에서 CS Webtool(FullCalendar 3) 에 맞춤.
//
// 사용: const calendar = siemens.calendar('#calendar', { events: [...] });   // 화면별 옵션만 넘기면 됨
// 일정별 색: v7 에서는 color / contrastColor 를 쓴다 (v3 의 backgroundColor / textColor 는 무시됨).
(function () {
    'use strict';

    const siemens = window.siemens = window.siemens || {};

    // v7 의 ko 로케일(locales/ko.global.js)에 없는 문구. 없으면 영어('Close', 'Prev year', 'Timed')가 나오고
    // 버튼 툴팁(hint)은 비어 있으므로 여기서 한글로 채운다. $0 은 FullCalendar 가 단위('월', '주', '일')로 바꾼다
    const KO_TEXTS = {
        prevYearText: '이전 연도',
        nextYearText: '다음 연도',
        weekTextShort: '주',
        timedText: '시간',
        closeHint: '닫기',
        eventsHint: '일정',
        prevHint: '이전 $0',
        nextHint: '다음 $0',
        todayHint: function (unitText, unit) {
            return unit === 'day' ? '오늘' : '이번 ' + unitText;
        },
        viewHint: '$0 보기',
        viewChangeHint: '보기 변경',
        navLinkHint: '$0(으)로 이동',
        moreLinkHint: function (eventCnt) {
            return '일정 ' + eventCnt + '개 더보기';
        }
    };

    const DEFAULTS = Object.assign({}, KO_TEXTS, {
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
    });

    // 캘린더를 만들고 바로 그림. target 은 요소 또는 선택자. Calendar 객체 반환
    siemens.calendar = function (target, options) {
        const calendarElement = siemens.converter.toElement(target);
        calendarElement.classList.add('siemens-calendar');

        const calendar = new FullCalendar.Calendar(calendarElement, Object.assign({}, DEFAULTS, options));
        calendar.render();
        return calendar;
    };
})();
