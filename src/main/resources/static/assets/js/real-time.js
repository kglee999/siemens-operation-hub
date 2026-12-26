// Real-time 모니터링 타임라인 공통 함수 (jQuery, 라이브러리 없음). CS Webtool egn_real.jsp 의 FullCalendar 리소스 타임라인을 HTML/CSS 로 그린다.
// 모양은 assets/css/cswt/real-time.css. 이 타임라인을 쓰는 화면만 real-time.css 와 이 파일을 불러온다 (include/head.jsp 다음에). 팝업을 여는 화면(724 CSE Dispatch)은 이 파일만.
//
// 사용: const timeline = siemens.realtime.timeline('#real-time-list', { url: '/schedule/real-time/list', form: '#search-form' });
//       timeline.load();   // 검색하기 (현재시각 위치로 스크롤). 30초마다 하는 갱신은 알아서 한다
//
// 화면(JSP)에 있어야 하는 것 (schedule/real-time.jsp 참고):
//   .real-time 상자 안의 .real-time-rows (사람 줄이 들어갈 곳), .real-time-now (현재시각 선), .real-time-empty (빈 목록 문구)
//   <template id="real-time-row-template">: .real-time-row > .real-time-name + .real-time-track
//   <template id="real-time-event-template">: .real-time-event
// 응답: data: { now, date, resources: [{ idx, title, pmts }], events: [{ resourceId, eventType, title, start, end, updatedAt }] }
(function () {
    'use strict';

    const siemens = window.siemens = window.siemens || {};

    const INTERVAL = 30000;   // 갱신 주기(ms)
    const SLOT = 30;          // 30분 한 칸의 너비(px). real-time.css 의 --real-time-slot 과 같은 값
    const NAME = 180;         // 이름 열 너비(px). real-time.css 의 --real-time-name 과 같은 값

    // 일정 종류별 색 (CS Webtool egn_real.jsp 와 같은 값)
    const COLORS = {
        WORKING: '#0067bd', OSR: '#0067bd', TRAV_TO: '#f6b266', OFFICE_STANDBY: '#5ba044', OFFICE_NOT_STANDBY: '#2f4f4f', COMPEN: '#61cef7', LEAVE: '#acacac'
    };

    // HH:mm → 분
    function minutes(time) { return Number(time.substring(0, 2)) * 60 + Number(time.substring(3, 5)); }

    // 시각(HH:mm) → 트랙 안의 위치(px)
    function x(time) { return minutes(time) / 30 * SLOT; }

    // 템플릿(id)의 요소를 복사한다
    function clone(id) { return document.getElementById(id).content.firstElementChild.cloneNode(true); }

    // 일정 글자: 제목 / 시작 - 종료 / 걸린 시간 / (Admin 에게만) 최종 수정 시각. CS Webtool 과 같은 줄 구성 (줄은 \n 으로 나눈다)
    function eventText(e) {
        const diff = minutes(e.end) - minutes(e.start);
        const h = Math.floor(diff / 60), m = diff % 60;
        const lines = [e.title, e.start + ' - ' + e.end, h === 0 ? m + '분' : m === 0 ? h + '시간' : h + '시간 ' + m + '분'];

        if (e.updatedAt) lines.push(e.updatedAt);
        return lines.join('\n');
    }

    // 일정 막대: 템플릿을 복사해 글자, 위치, 색을 넣는다. lane: 위에서 몇 번째 줄인지, laneHeight: 한 줄의 높이(px)
    function eventBar(e, lane, laneHeight) {
        const bar = clone('real-time-event-template');

        bar.textContent = eventText(e);
        bar.style.left = x(e.start) + 'px';
        bar.style.width = (x(e.end) - x(e.start)) + 'px';
        bar.style.top = (2 + lane * laneHeight) + 'px';
        bar.style.height = (laneHeight - 1) + 'px';
        bar.style.backgroundColor = COLORS[e.eventType] || '#3788d8';
        return bar;
    }

    // 한 사람의 줄: 템플릿을 복사해 이름과 그 사람의 일정 막대를 넣는다. events: 그 사람의 일정만
    function resourceRow(r, events, laneHeight) {
        const row = clone('real-time-row-template');
        const name = row.querySelector('.real-time-name');
        const track = row.querySelector('.real-time-track');
        // 시간이 겹치는 일정은 아래 줄로 내려 쌓는다 (FullCalendar 와 같다). lanes[i]: i 번째 줄의 마지막 일정이 끝나는 분
        const lanes = [];

        name.textContent = r.title;
        name.title = r.title;
        name.classList.toggle('real-time-ts', r.pmts === 'TS');

        events.sort(function (a, b) {
            return minutes(a.start) - minutes(b.start) || minutes(b.end) - minutes(a.end);

        }).forEach(function (e) {
            let lane = lanes.findIndex(function (end) { return end <= minutes(e.start); });

            if (lane < 0) lane = lanes.length;
            lanes[lane] = minutes(e.end);
            track.appendChild(eventBar(e, lane, laneHeight));
        });
        track.style.height = (Math.max(1, lanes.length) * laneHeight + 3) + 'px';
        return row;
    }

    // 타임라인을 그린다. box: .real-time 상자, data: 응답의 data
    // first: 처음 그리거나 검색하기를 눌렀을 때 true (현재시각 위치로 스크롤한다). false 면 보던 위치 그대로
    function render(box, data, first) {
        const rowsBox = box.querySelector('.real-time-rows');
        const nowLine = box.querySelector('.real-time-now');
        const scroll = [box.scrollLeft, box.scrollTop];
        const now = data.now.substring(11);

        // 일정 한 줄의 높이(px): 글자 3줄 (Admin 은 최종 수정 시각까지 4줄, 한 줄 15px) + 여백
        const laneHeight = (data.events.some(function (e) { return e.updatedAt; }) ? 4 : 3) * 15 + 5;

        // 일정을 사람별로 한 번만 나눈다 (사람마다 전체 일정을 다시 훑지 않도록)
        const eventMap = new Map();
        data.events.forEach(function (e) {
            if (!eventMap.has(e.resourceId)) eventMap.set(e.resourceId, []);
            eventMap.get(e.resourceId).push(e);
        });

        // 앞에 그린 막대의 팝오버를 없앤 뒤 바꾼다 (떠 있던 팝오버도 함께 닫힌다. 그대로 두면 갱신할 때마다 쌓인다)
        rowsBox.querySelectorAll('.real-time-event').forEach(function (el) { bootstrap.Popover.getInstance(el)?.dispose(); });
        rowsBox.replaceChildren(...data.resources.map(function (r) { return resourceRow(r, eventMap.get(r.idx) || [], laneHeight); }));
        box.querySelector('.real-time-empty').hidden = data.resources.length > 0;

        // 현재시각 선은 오늘을 볼 때만
        nowLine.hidden = data.now.substring(0, 10) !== data.date;
        nowLine.style.left = (NAME + x(now)) + 'px';

        // 마우스를 올리면 일정 내용을 보여 준다 (CS Webtool 의 popover). 글자는 텍스트로 넣고 줄바꿈은 CSS (pre-line) 가 한다
        rowsBox.querySelectorAll('.real-time-event').forEach(function (el) {
            new bootstrap.Popover(el, { content: el.textContent, trigger: 'hover', placement: 'top', container: 'body', customClass: 'real-time-popover' });
        });

        box.scrollLeft = first ? Math.max(0, x(now) - 200) : scroll[0];
        box.scrollTop = first ? 0 : scroll[1];
    }

    siemens.realtime = {
        // 타임라인을 만든다: 바로 한 번 조회해 그리고, 그 뒤로 30초마다 다시 조회한다.
        // target: .real-time 상자 (선택자 / 요소). options: { url: 조회 주소, form: 조회 조건 폼 (선택자 / 요소) }
        // 반환: { load(): 다시 조회 (검색하기. 현재시각 위치로 스크롤) }
        timeline: function (target, options) {
            const box = siemens.converter.toElement(target);
            const form = siemens.converter.toElement(options.form);

            // 조회에 차례로 붙이는 번호와, 화면에 그린 조회의 번호. 이미 그린 것보다 먼저 보낸 조회의 응답이 늦게 오면 버린다
            // (날짜를 바꾼 뒤에 앞 날짜의 주기 갱신 응답이 도착해 화면을 되돌리는 경우).
            // 나중에 보낸 조회가 있다는 것만으로 버리지는 않는다: 검색 직후에 주기 갱신이 겹쳐도 검색 결과는 그린다
            let requestCount = 0;
            let renderedRequest = 0;

            // 조회는 검색과 주기 갱신을 구분하지 않는다: 둘 다 로딩 표시를 하고 오류는 공통 처리(알림)에 맡긴다.
            // first: 처음이거나 검색하기 (true: 현재시각 위치로 스크롤), 주기 갱신 (false: 보던 위치 그대로)
            async function load(first) {
                const request = ++requestCount;
                const response = await siemens.fetch.get(options.url, siemens.form.toObject(form));

                if (request < renderedRequest) return;
                renderedRequest = request;
                render(box, response.data, first);
            }

            setInterval(function () { load(false); }, INTERVAL);
            load(true);

            return {
                load: function () { return load(true); }
            };
        },

        // 준 사람들의 그 날 일정만 보는 팝업창을 연다 (메뉴 / 검색 조건 없음). date: yyyyMMdd, pernrList: 사번 목록 (이 순서대로 보인다)
        // 예) siemens.realtime.open('20261226', ['20250001', '20250002']);
        open: function (date, pernrList) {
            const params = siemens.converter.toParams({ date: date, pernrList: [...new Set(pernrList)].join(',') });
            window.open(siemens.url('/schedule/real-time/popup') + '?' + params, 'realTimeMonitor', 'width=1400,height=700,scrollbars=yes,resizable=yes');
        }
    };
})();
