/* Operation Hub 공통 레이아웃 스크립트 (jQuery 없음, Bootstrap 5 bundle 필요). 공통 함수(window.siemens)는 siemens.js */
(function () {
    'use strict';

    const MOBILE_MAX = 991.98;
    const STORAGE_KEY = 'siemens.sidebar';

    function isMobile() {
        return window.matchMedia('(max-width: ' + MOBILE_MAX + 'px)').matches;
    }

    function readPref() {
        try { return localStorage.getItem(STORAGE_KEY); } catch (e) { return null; }
    }

    function writePref(value) {
        try { localStorage.setItem(STORAGE_KEY, value); } catch (e) { /* 저장 불가 시 무시 */ }
    }

    // 사이드바 펼침/접힘: 데스크톱은 nav-md <-> nav-sm, 모바일은 오버레이 열기/닫기
    function initSidebarToggle() {
        const body = document.body;
        if (!body.classList.contains('nav-md') && !body.classList.contains('nav-sm')) return;

        if (readPref() === 'sm') {
            body.classList.replace('nav-md', 'nav-sm');
        }

        const toggle = document.getElementById('menu_toggle');
        if (toggle) {
            toggle.addEventListener('click', function () {
                if (isMobile()) {
                    body.classList.toggle('sidebar-open');
                    return;
                }
                const collapsed = body.classList.contains('nav-md');
                body.classList.toggle('nav-md', !collapsed);
                body.classList.toggle('nav-sm', collapsed);
                writePref(collapsed ? 'sm' : 'md');
            });
        }

        const backdrop = document.querySelector('.sidebar-backdrop');
        if (backdrop) {
            backdrop.addEventListener('click', function () {
                body.classList.remove('sidebar-open');
            });
        }
    }

    // 현재 URL과 같은 메뉴를 활성화하고 상위 메뉴를 펼침
    function markCurrentMenu() {
        const path = window.location.pathname.replace(/\/+$/, '') || '/';
        const links = document.querySelectorAll('#sidebar-menu a[href]');

        links.forEach(function (link) {
            const href = link.getAttribute('href').replace(/\/+$/, '') || '/';
            if (href !== path) return;

            const childItem = link.closest('.child_menu > li');
            if (childItem) childItem.classList.add('current-page');

            const topItem = link.closest('.side-menu > li');
            if (!topItem) return;
            topItem.classList.add('active');

            const sub = topItem.querySelector('.collapse');
            const trigger = topItem.querySelector('[data-bs-toggle="collapse"]');
            if (sub) sub.classList.add('show');
            if (trigger) trigger.setAttribute('aria-expanded', 'true');
        });
    }

    // 툴팁 자동 초기화
    function initTooltips() {
        if (!window.bootstrap) return;
        document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(function (el) {
            bootstrap.Tooltip.getOrCreateInstance(el);
        });
    }

    // .table-freeze: 헤더가 2줄일 때 둘째 줄의 고정 위치(top)를 첫 줄 높이에 맞춤
    function initFreezeTables() {
        document.querySelectorAll('.table-freeze').forEach(function (box) {
            const first = box.querySelector('thead tr');
            if (!first) return;
            const update = function () { box.style.setProperty('--siemens-freeze-head1', first.getBoundingClientRect().height + 'px'); };
            update();
            if (window.ResizeObserver) new ResizeObserver(update).observe(first);
        });
    }

    // 설명 레이어 (.layer-wrap > .layer-detail-btn + .layer-detail): 버튼을 누르면 열고, 바깥을 누르면 닫음
    document.addEventListener('click', function (e) {
        const btn = e.target.closest('.layer-detail-btn');
        document.querySelectorAll('.layer-wrap.open').forEach(function (w) {
            if (!btn || w !== btn.closest('.layer-wrap')) w.classList.remove('open');
        });
        if (btn) {
            e.preventDefault();
            btn.closest('.layer-wrap').classList.toggle('open');
        }
    });

    document.addEventListener('DOMContentLoaded', function () {
        initSidebarToggle();
        markCurrentMenu();
        initTooltips();
        initFreezeTables();
    });

})();
