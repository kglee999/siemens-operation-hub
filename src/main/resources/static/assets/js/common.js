// Operation Hub 공통 레이아웃 스크립트 (jQuery 없음, Bootstrap 5 bundle 필요). 공통 함수(window.siemens)는 siemens.js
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
        try {
            // 로컬 스토리지에 데이터 저장
            localStorage.setItem(STORAGE_KEY, value);
        } catch (e) {
            // 저장 불가 시 무시
        }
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

    // .table-freeze: 헤더가 2줄일 때 둘째 줄의 고정 위치(top)를 첫 줄 높이에 맞춤
    function initFreezeTables() {
        document.querySelectorAll('.table-freeze').forEach(function (box) {
            const first = box.querySelector('thead tr');
            if (!first) return;
            const update = function () { box.style.setProperty('--siemens-freeze-head1', first.getBoundingClientRect().height + 'px'); };
            update();
            new ResizeObserver(update).observe(first);
        });
    }

    // 사이드 메뉴의 My Account: 계정 정보 팝업을 연다
    function initMyAccount() {
        const link = document.getElementById('btn-my-account');
        if (!link) return;
        link.addEventListener('click', function (e) {
            e.preventDefault();
            window.siemens.modal.open('/sample/com/account-form');
        });
    }

    // 상단 LOGOUT: 숨은 로그아웃 폼(POST /logout, CSRF 토큰 포함)을 보낸다 (CS Webtool 의 logoutForm 과 같다)
    function initLogout() {
        const link = document.querySelector('.user_logout');
        const form = document.getElementById('logout-form');
        if (!link || !form) return;
        link.addEventListener('click', function (e) {
            e.preventDefault();
            form.submit();
        });
    }

    // 공통 스크립트 로드
    document.addEventListener('DOMContentLoaded', function () {
        initSidebarToggle();
        markCurrentMenu();
        initFreezeTables();
        initMyAccount();
        initLogout();
    });

})();
