/**
 * Operation Hub 공통 함수: window.siemens  (jQuery 없음, Bootstrap 5 bundle 필요)
 * gb-siemens 의 siemens.js(siemens.ajax, modal_show, handleError)를 fetch 기반으로 옮긴 것.
 *
 *   siemens.fetch   서버 호출 (로딩바, CSRF, 타임아웃, 공통 에러 처리)
 *   siemens.modal   서버 렌더링 모달 조각 열기 (gb-siemens modal_show)
 *   siemens.alert / confirm / toast / loading
 *   siemens.form    폼 직렬화, 필수값 검사, 항목 켜고 끄기, 목록 필터 비교
 *   siemens.dateNav 날짜 / 월 이동 (◀ 2026년 4월 17일 ▶)
 *   siemens.util    날짜/숫자 포맷, HTML 이스케이프, option 만들기 등
 *
 * 응답 규칙
 *   - HTTP 2xx: 응답 본문을 그대로 resolve 한다. 업무 성공/실패(result: 'Y'/'N')는 화면에서 판단.
 *   - HTTP 4xx/5xx, 네트워크 오류, 타임아웃: 공통 메시지를 띄우고 FetchError(type, status, data)로 reject 한다.
 *   - 공통 처리를 이미 했으므로 화면에서 .catch 를 붙이지 않아도 콘솔에 Uncaught 오류가 남지 않는다.
 */
(function () {
    'use strict';

    const siemens = window.siemens = window.siemens || {};

    // ===========================================================================
    // 설정
    // ===========================================================================
    const ctxMeta = document.querySelector('meta[name="context-path"]');

    siemens.config = Object.assign({
        contextPath: ctxMeta ? ctxMeta.content.replace(/\/+$/, '') : '',
        loginUrl: '/login',         // 세션 만료(401) 시 이동할 주소 (contextPath 제외)
        timeout: 30000,             // 서버 호출 기본 타임아웃(ms)
        messages: {
            error: '오류가 발생했습니다.',
            network: '서버에 연결할 수 없습니다. 네트워크 상태를 확인해 주세요.',
            timeout: '요청 시간이 초과되었습니다. 잠시 후 다시 시도해 주세요.',
            session: '세션이 만료되었습니다. 다시 로그인해 주세요.',
            forbidden: '권한이 없습니다.',
            notFound: '요청한 주소를 찾을 수 없습니다.',
            invalid: '입력값을 확인해 주세요.'
        }
    }, siemens.config);

    /** contextPath 를 붙인 주소. 예) siemens.url('/adm/user/list') */
    siemens.url = function (path) {
        if (!path || /^([a-z]+:)?\/\//i.test(path)) return path;
        const ctx = siemens.config.contextPath;
        return ctx && path.startsWith('/') && !path.startsWith(ctx + '/') ? ctx + path : path;
    };

    // ===========================================================================
    // 내부 도우미
    // ===========================================================================
    /** 선택자 또는 요소 → 요소 */
    const $el = target => (typeof target === 'string' ? document.querySelector(target) : target);

    const isNil = v => v === null || v === undefined;
    const str = v => (isNil(v) ? '' : String(v));

    /** 객체 | FormData | 폼 → URLSearchParams (파일은 제외). 배열은 같은 이름으로 반복(Spring List 바인딩), null/undefined 는 제외 */
    function toParams(data) {
        if (data instanceof URLSearchParams) return data;
        if (data instanceof HTMLFormElement) data = new FormData(data);
        const params = new URLSearchParams();
        if (data instanceof FormData) {
            data.forEach((v, k) => { if (typeof v === 'string') params.append(k, v); });
            return params;
        }
        Object.entries(data || {}).forEach(([key, value]) => {
            if (isNil(value)) return;
            [].concat(value).forEach(item => params.append(key, item));
        });
        return params;
    }

    function csrfHeader() {
        const token = document.querySelector('meta[name="_csrf"]');
        const header = document.querySelector('meta[name="_csrf_header"]');
        return token && header ? { [header.content]: token.content } : {};
    }

    // ===========================================================================
    // siemens.fetch
    // ===========================================================================

    /** 서버 호출 실패 정보. type: http | network | timeout,  status: HTTP 상태(네트워크 오류는 0),  data: 응답 본문 */
    class FetchError extends Error {
        constructor(type, status, data) {
            super((data && data.message) || type + (status ? ' ' + status : ''));
            this.name = 'SiemensFetchError';
            this.type = type;
            this.status = status;
            this.data = data;
        }
    }

    let sessionAlerted = false;

    /** 공통 에러 처리 (gb-siemens handleError) */
    function handleError(err) {
        const m = siemens.config.messages;
        const serverMsg = err.data && typeof err.data === 'object' && err.data.message;

        if (err.type === 'timeout') return siemens.alert(m.timeout);
        if (err.type === 'network') return siemens.alert(m.network);

        switch (err.status) {
            case 401:   // 세션 만료: 여러 요청이 동시에 실패해도 한 번만 알림
                if (sessionAlerted) return;
                sessionAlerted = true;
                return siemens.alert(m.session).then(() => { location.href = siemens.url(siemens.config.loginUrl); });
            case 403: return siemens.alert(serverMsg || m.forbidden);
            case 404: return siemens.alert(m.notFound);
            case 400: return siemens.alert(serverMsg || m.invalid);
            default: return siemens.alert(serverMsg || m.error);
        }
    }

    /** 세션 만료로 로그인 페이지로 리다이렉트된 응답인지 */
    function isLoginRedirect(res) {
        if (!res.redirected) return false;
        const u = new URL(res.url);
        return /\/login(\b|$|\?)/.test(u.pathname + u.search);
    }

    async function readBody(res, dataType) {
        const text = await res.text();
        if (dataType === 'html' || dataType === 'text') return text;
        if (!text) return null;
        try { return JSON.parse(text); } catch (e) { return text; }
    }

    /**
     * 서버 호출. Promise<응답 본문>. siemens.fetch.get 과 siemens.modal.open 이 함께 쓴다.
     * GET 은 data 를 쿼리스트링으로, 그 외는 x-www-form-urlencoded 본문으로 보낸다.
     */
    async function request(options) {
        const o = Object.assign({
            method: 'GET',
            dataType: 'json',       // json | html | text
            loading: true,          // 로딩바 표시
            timeout: siemens.config.timeout,
            handleError: true       // false: 공통 에러 메시지를 띄우지 않음 (화면에서 .catch 로 직접 처리)
        }, options);

        const method = o.method.toUpperCase();
        const headers = Object.assign({ 'X-Requested-With': 'XMLHttpRequest', 'x-ajax-call': 'true' }, csrfHeader(), o.headers);
        let url = siemens.url(o.url);
        let body;

        if (method === 'GET' || method === 'HEAD') {
            const qs = toParams(o.data).toString();
            if (qs) url += (url.includes('?') ? '&' : '?') + qs;
        } else {
            headers['Content-Type'] = 'application/x-www-form-urlencoded;charset=UTF-8';
            body = toParams(o.data);
        }

        if (o.loading) siemens.loading.show();

        const ctrl = new AbortController();
        const timer = setTimeout(() => ctrl.abort(), o.timeout);

        try {
            let res;
            try {
                res = await fetch(url, { method, headers, body, signal: ctrl.signal, cache: 'no-store', credentials: 'same-origin' });
            } catch (e) {
                throw new FetchError(e.name === 'AbortError' ? 'timeout' : 'network', 0, null);
            }
            if (isLoginRedirect(res)) throw new FetchError('http', 401, null);

            const data = await readBody(res, res.ok ? o.dataType : 'json');
            if (!res.ok) throw new FetchError('http', res.status, data);
            return data;
        } catch (e) {
            const err = e instanceof FetchError ? e : new FetchError('http', 0, { message: e.message });
            if (o.handleError) { err.handled = true; handleError(err); }
            throw err;
        } finally {
            clearTimeout(timer);
            if (o.loading) siemens.loading.hide();
        }
    }

    siemens.fetch = {
        /**
         * GET. options: { loading, timeout, handleError, headers }
         * 예) siemens.fetch.get('/adm/user/list', { page: 1 }).then(res => ...)
         */
        get: (url, data, options) => request(Object.assign({ url, data, method: 'GET' }, options))
    };

    // 공통 처리가 끝난 서버 호출 오류는 "Uncaught (in promise)" 로 남기지 않음
    window.addEventListener('unhandledrejection', e => {
        if (e.reason instanceof FetchError && e.reason.handled) e.preventDefault();
    });

    // ===========================================================================
    // siemens.loading  (요청이 겹쳐도 마지막 요청이 끝날 때 닫힘)
    // ===========================================================================
    let loadingCount = 0;

    siemens.loading = {
        show() {
            loadingCount++;
            if (document.getElementById('siemens-loading')) return;
            const el = document.createElement('div');
            el.id = 'siemens-loading';
            el.className = 'siemens-loading';
            el.setAttribute('role', 'status');
            el.innerHTML = '<div class="spinner-border"><span class="visually-hidden">처리 중...</span></div>';
            document.body.appendChild(el);
        },

        /** force: true 면 남은 요청 수와 상관없이 닫음 */
        hide(force) {
            loadingCount = force ? 0 : Math.max(0, loadingCount - 1);
            if (loadingCount > 0) return;
            const el = document.getElementById('siemens-loading');
            if (el) el.remove();
        }
    };

    // ===========================================================================
    // siemens.alert / confirm / toast
    // ===========================================================================
    /** buttons: [{ text, cls, value }]. 누른 버튼의 value 로 resolve (마지막 버튼에 포커스) */
    function dialog(message, buttons) {
        return new Promise(resolve => {
            const el = document.createElement('div');
            el.className = 'modal fade siemens-confirm';
            el.tabIndex = -1;
            el.innerHTML =
                '<div class="modal-dialog modal-dialog-centered modal-sm"><div class="modal-content">' +
                '<div class="modal-body" style="white-space:pre-line"></div>' +
                '<div class="modal-footer"></div></div></div>';
            el.querySelector('.modal-body').textContent = message;
            document.body.appendChild(el);

            const modal = bootstrap.Modal.getOrCreateInstance(el, { backdrop: 'static' });
            const footer = el.querySelector('.modal-footer');
            let result = false;
            buttons.forEach(b => {
                const btn = document.createElement('button');
                btn.type = 'button';
                btn.className = 'btn ' + b.cls;
                btn.textContent = b.text;
                btn.addEventListener('click', () => { result = b.value; modal.hide(); });
                footer.appendChild(btn);
            });

            el.addEventListener('shown.bs.modal', () => footer.lastChild.focus());
            el.addEventListener('hidden.bs.modal', () => { modal.dispose(); el.remove(); resolve(result); });
            modal.show();
        });
    }

    /** 알림 창 (window.alert 대체). Promise<void>. 예) siemens.alert('저장되었습니다.').then(() => location.reload()) */
    siemens.alert = function (message, { okText = '확인' } = {}) {
        return dialog(message, [{ text: okText, cls: 'btn-success', value: true }]).then(() => {});
    };

    /** 확인 창 (window.confirm 대체). Promise<boolean>. 예) siemens.confirm('삭제하시겠습니까?').then(ok => { if (ok) ... }) */
    siemens.confirm = function (message, { okText = '확인', cancelText = '취소' } = {}) {
        return dialog(message, [
            { text: cancelText, cls: 'btn-default', value: false },
            { text: okText, cls: 'btn-success', value: true }
        ]);
    };

    /** 화면 오른쪽 아래 토스트. type: success | danger | warning | info */
    siemens.toast = function (message, type = 'success') {
        let box = document.getElementById('siemens-toast-box');
        if (!box) {
            box = document.createElement('div');
            box.id = 'siemens-toast-box';
            box.className = 'toast-container position-fixed bottom-0 end-0 p-3';
            document.body.appendChild(box);
        }
        const el = document.createElement('div');
        el.className = 'toast align-items-center border-0 text-bg-' + type;
        el.setAttribute('role', 'status');
        el.setAttribute('aria-live', 'polite');
        el.innerHTML = '<div class="d-flex"><div class="toast-body"></div>' +
            '<button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="닫기"></button></div>';
        el.querySelector('.toast-body').textContent = message;
        box.appendChild(el);
        el.addEventListener('hidden.bs.toast', () => el.remove());
        bootstrap.Toast.getOrCreateInstance(el, { delay: 3000 }).show();
    };

    // ===========================================================================
    // siemens.modal  (gb-siemens modal_show)
    // ===========================================================================
    function modalArea() {
        let area = document.getElementById('modal_area');
        if (!area) {
            area = document.createElement('div');
            area.id = 'modal_area';
            document.body.appendChild(area);
        }
        return area;
    }

    /** innerHTML 로 넣은 <script> 는 실행되지 않으므로 다시 만들어 실행 (jQuery .html() 과 같은 동작) */
    function runScripts(root) {
        root.querySelectorAll('script').forEach(old => {
            const s = document.createElement('script');
            Array.from(old.attributes).forEach(a => s.setAttribute(a.name, a.value));
            s.textContent = old.textContent;
            old.replaceWith(s);
        });
    }

    function removeModal(el) {
        const inst = bootstrap.Modal.getInstance(el);
        if (inst) inst.dispose();
        el.remove();
    }

    siemens.modal = {
        /**
         * 서버에서 모달 HTML(.modal 요소)을 받아 #modal_area 에 넣고 띄움. 닫히면 DOM 에서 제거.
         * Promise<모달 요소>.  options: { method: 'GET'|'POST', backdrop: 'static', keyboard: true }
         * 예) siemens.modal.open('/adm/holiday/addForm', { seq: 3 }).then(el => el.querySelector('input').focus())
         */
        async open(url, params, { method = 'GET', backdrop = 'static', keyboard = true } = {}) {
            const html = await request({ url, data: params, method, dataType: 'html' });
            await siemens.modal.close();

            const area = modalArea();
            area.innerHTML = html;
            runScripts(area);

            const el = area.querySelector('.modal');
            if (!el) throw new Error('응답에 .modal 요소가 없습니다: ' + url);
            el.addEventListener('hidden.bs.modal', () => removeModal(el));
            bootstrap.Modal.getOrCreateInstance(el, { backdrop, keyboard }).show();
            return el;
        },

        /** #modal_area 의 열린 모달을 닫음 (모달 안에서 저장 완료 후 호출). Promise<void>: 완전히 닫힌 뒤 resolve */
        close() {
            const el = document.querySelector('#modal_area .modal');
            if (!el) return Promise.resolve();
            const inst = bootstrap.Modal.getInstance(el);
            if (!inst || !el.classList.contains('show')) {
                removeModal(el);
                return Promise.resolve();
            }
            return new Promise(resolve => {
                el.addEventListener('hidden.bs.modal', () => resolve(), { once: true });
                inst.hide();
            });
        }
    };

    // <a href="#" data-modal-url="/x/form"> : 누르면 그 주소의 모달 조각을 연다
    document.addEventListener('click', e => {
        const trigger = e.target.closest('[data-modal-url]');
        if (!trigger) return;
        e.preventDefault();
        siemens.modal.open(trigger.dataset.modalUrl);
    });

    // ===========================================================================
    // siemens.form
    // ===========================================================================
    siemens.form = {
        /** 폼 → 객체. 같은 이름이 여러 개면 배열. 예) siemens.form.toObject('#searchForm') */
        toObject(form) {
            const obj = {};
            new FormData($el(form)).forEach((v, k) => { obj[k] = k in obj ? [].concat(obj[k], v) : v; });
            return obj;
        },

        /**
         * 브라우저 기본 검사(required, pattern 등). 틀린 항목을 빨갛게 표시하고 통과 여부를 돌려준다.
         * 예) if (!siemens.form.validate(form)) return;
         */
        validate(form) {
            const f = $el(form);
            f.classList.add('was-validated');
            return f.checkValidity();
        },

        /**
         * 입력 항목을 켜고 끈다. 끄는 항목은 값도 비운다(체크박스/라디오는 선택 해제).
         * fields: 요소 하나 또는 목록(NodeList, form.elements.이름).
         * 예) siemens.form.enable(form.elements.region, team === 'CSE')
         */
        enable(fields, on) {
            const list = fields instanceof Element ? [fields] : Array.from(fields || []);
            list.forEach(f => {
                f.disabled = !on;
                if (on) return;
                if (f.type === 'checkbox' || f.type === 'radio') f.checked = false;
                else f.value = '';
            });
        },

        /**
         * 목록 필터 비교: names 의 입력값이 모두 "비어 있거나 row 의 같은 이름 값과 같으면" true.
         * 예) table.bindFilter(form, r => siemens.form.matches(form, r, ['team', 'region']))
         */
        matches(form, row, names) {
            const els = $el(form).elements;
            return names.every(name => !els[name].value || str(row[name]) === els[name].value);
        },

        /** 입력란에서 Enter 를 누르면 fn 실행 (폼 전송은 막음). 예) siemens.form.onEnter('#searchNum', search) */
        onEnter(input, fn) {
            $el(input).addEventListener('keydown', e => {
                if (e.key !== 'Enter') return;
                e.preventDefault();
                fn(e);
            });
        }
    };

    // ===========================================================================
    // siemens.dateNav  (◀ 2026년 4월 17일 ▶)
    // ===========================================================================
    /**
     * 날짜 / 월 이동. 글자를 누르면 달력이 열리고, 양쪽 버튼으로 하루(또는 한 달)씩 옮긴다.
     * input 이 type="date" 면 하루, type="month" 면 한 달 단위. 마크업:
     *   div.ts-date-nav#dateNav
     *     button.ts-date-btn[data-nav=prev]
     *     label.ts-date > span(표시 글자) + input[type=date | month]
     *     button.ts-date-btn[data-nav=next]
     * options: { format(date, value) → 표시 글자 (기본 'yyyy년 M월 d일' / 'yyyy년 M월'),  onChange(value, date) }
     * 반환: { input, value(), set(값 | Date), move(n) }.  처음 표시 글자는 서버가 그린 그대로 둔다.
     * 예) const nav = siemens.dateNav('#dateNav', { onChange: () => table.draw() });
     */
    siemens.dateNav = function (root, { format, onChange } = {}) {
        const box = $el(root);
        const input = box.querySelector('input');
        const text = box.querySelector('label span');
        // type="month" 를 지원하지 않는 브라우저는 input.type 이 text 이므로 속성으로 판단
        const month = input.getAttribute('type') === 'month';
        const pattern = month ? 'yyyy-MM' : 'yyyy-MM-dd';
        const label = format ||
            (d => d.getFullYear() + '년 ' + (d.getMonth() + 1) + '월' + (month ? '' : ' ' + d.getDate() + '일'));

        function set(value) {
            const d = value instanceof Date ? value : util.parseDate(value);
            if (!d) return;
            input.value = util.formatDate(d, pattern);
            if (text) text.textContent = label(d, input.value);
            if (onChange) onChange(input.value, d);
        }

        function move(n) {
            const d = util.parseDate(input.value) || new Date();
            if (month) d.setMonth(d.getMonth() + n, 1);
            else d.setDate(d.getDate() + n);
            set(d);
        }

        box.addEventListener('click', e => {
            const btn = e.target.closest('[data-nav]');
            if (btn) {
                move(btn.dataset.nav === 'prev' ? -1 : 1);
            } else if (e.target.closest('label') && input.showPicker) {
                e.preventDefault();
                try { input.showPicker(); } catch (err) { /* 달력을 열 수 없는 환경은 무시 */ }
            }
        });
        input.addEventListener('change', () => { if (input.value) set(input.value); });

        return { input, value: () => input.value, set, move };
    };

    // ===========================================================================
    // siemens.util
    // ===========================================================================
    const pad2 = n => String(n).padStart(2, '0');

    const util = siemens.util = {
        /** Date → 문자열. pattern: yyyy MM dd HH mm ss.  예) siemens.util.formatDate(new Date(), 'yyyy-MM-dd') */
        formatDate(date, pattern = 'yyyyMMdd') {
            const d = date instanceof Date ? date : new Date(date);
            if (isNaN(d)) return '';
            return pattern
                .replace('yyyy', d.getFullYear())
                .replace('MM', pad2(d.getMonth() + 1))
                .replace('dd', pad2(d.getDate()))
                .replace('HH', pad2(d.getHours()))
                .replace('mm', pad2(d.getMinutes()))
                .replace('ss', pad2(d.getSeconds()));
        },

        /** 오늘 날짜 문자열. 기본 'yyyyMMdd' */
        today: pattern => util.formatDate(new Date(), pattern),

        /** 'yyyy-MM-dd' | 'yyyyMMdd' | 'yyyy-MM' → Date (그 날 0시, 월만 주면 1일). 형식이 다르면 null */
        parseDate(value) {
            const m = /^(\d{4})-?(\d{2})(?:-?(\d{2}))?$/.exec(str(value).trim());
            if (!m) return null;
            const d = new Date(Number(m[1]), Number(m[2]) - 1, Number(m[3] || 1));
            return isNaN(d) ? null : d;
        },

        /** 숫자 3자리 콤마. 예) 1234567.8 → '1,234,567.8' */
        comma(value) {
            const parts = str(value).replace(/,/g, '').split('.');
            parts[0] = parts[0].replace(/\B(?=(\d{3})+(?!\d))/g, ',');
            return parts.join('.');
        },

        /** HTML 이스케이프. innerHTML 로 서버 데이터를 넣을 때 사용 */
        escapeHtml: value => str(value)
            .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;').replace(/'/g, '&#39;'),

        /**
         * option 태그 HTML. 값은 이스케이프한다. selected 와 같은 값이 선택되고, blank: true 면 맨 앞에 빈 항목.
         * 예) select.innerHTML = siemens.util.options(['PM', 'TS'], row.type, { blank: true })
         */
        options(list, selected, { blank = false } = {}) {
            return (blank ? '<option value="">' + (blank === true ? '' : util.escapeHtml(blank)) + '</option>' : '') + (list || []).map(v =>
                '<option' + (str(v) === str(selected) ? ' selected' : '') + '>' + util.escapeHtml(v) + '</option>').join('');
        },

        /** 연속 호출을 wait(ms) 뒤 한 번만 실행 (검색어 입력, resize 등) */
        debounce(fn, wait = 200) {
            let timer;
            return function (...args) {
                clearTimeout(timer);
                timer = setTimeout(() => fn.apply(this, args), wait);
            };
        }
    };
})();
