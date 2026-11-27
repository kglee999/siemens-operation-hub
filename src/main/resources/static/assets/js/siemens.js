/**
 * Operation Hub 공통 함수: window.siemens  (jQuery 없음, Bootstrap 5 bundle 필요)
 * gb-siemens 의 siemens.js(siemens.ajax / excel / util / valid, modal_show, handleError)를 fetch 기반으로 옮긴 것.
 *
 *   siemens.fetch   서버 호출 (로딩바, CSRF, 타임아웃, 공통 에러 처리, 폼 검증 오류 표시)
 *   siemens.modal   서버 렌더링 모달 조각 열기 (gb-siemens modal_show)
 *   siemens.alert / confirm / toast / loading
 *   siemens.form    폼 직렬화, 필드 오류 표시, 필수값 검사, 항목 켜고 끄기, 목록 필터 비교
 *   siemens.dateNav 날짜 / 월 이동 (◀ 2026년 4월 17일 ▶)
 *   siemens.excel   엑셀 헤더/본문 파라미터 구성, 파일 다운로드
 *   siemens.util    빈 값/날짜/시간/숫자 포맷, option 만들기, 셀 병합 등
 *   siemens.valid   검색어/시간 입력 검사
 *
 * 응답 규칙
 *   - HTTP 2xx: 응답 본문을 그대로 resolve 한다. 업무 성공/실패(result: 'Y'/'N')는 화면에서 판단.
 *   - HTTP 4xx/5xx, 네트워크 오류, 타임아웃: 공통 메시지를 띄우고 siemens.FetchError 로 reject 한다.
 *     400 응답이 { message, errors: [{ field, message }] } 이고 form 옵션을 주면 해당 필드를 빨갛게 표시한다.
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

    /** 객체의 값을 target(URLSearchParams | FormData)에 넣음. 배열은 같은 이름으로 반복(Spring List 바인딩), null/undefined 는 제외 */
    function appendAll(target, data) {
        Object.entries(data || {}).forEach(([key, value]) => {
            if (isNil(value)) return;
            [].concat(value).forEach(item => target.append(key, item));
        });
        return target;
    }

    /** 객체 | FormData | 폼 → URLSearchParams (파일은 제외) */
    function toParams(data) {
        if (data instanceof URLSearchParams) return data;
        if (data instanceof HTMLFormElement) data = new FormData(data);
        if (data instanceof FormData) {
            const params = new URLSearchParams();
            data.forEach((v, k) => { if (typeof v === 'string') params.append(k, v); });
            return params;
        }
        return appendAll(new URLSearchParams(), data);
    }

    /** 객체 | FormData | 폼 → FormData */
    function toFormData(data) {
        if (data instanceof FormData) return data;
        if (data instanceof HTMLFormElement) return new FormData(data);
        return appendAll(new FormData(), data);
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
    siemens.FetchError = FetchError;

    let sessionAlerted = false;

    /** 공통 에러 처리 (gb-siemens handleError). 화면에서 직접 호출해도 된다. */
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
        if (dataType === 'blob') return res.blob();
        const text = await res.text();
        if (dataType === 'html' || dataType === 'text') return text;
        if (!text) return null;
        try { return JSON.parse(text); } catch (e) { return text; }
    }

    /** 응답 객체까지 돌려주는 내부 호출 { response, data }. request / excel.download 가 함께 쓴다. */
    async function send(options) {
        const o = Object.assign({
            method: 'GET',
            dataType: 'json',       // json | html | text | blob
            json: false,            // true: data 를 JSON 본문으로 전송 (@RequestBody)
            multipart: false,       // true: multipart/form-data (파일 업로드)
            loading: true,          // 로딩바 표시
            timeout: siemens.config.timeout,
            handleError: true,      // false: 공통 에러 메시지를 띄우지 않음 (화면에서 .catch 로 직접 처리)
            form: null,             // 400 검증 오류를 표시할 폼
            button: null            // 요청 중 비활성화할 버튼 (중복 클릭 방지)
        }, options);

        const method = o.method.toUpperCase();
        const headers = Object.assign({ 'X-Requested-With': 'XMLHttpRequest', 'x-ajax-call': 'true' }, csrfHeader(), o.headers);
        let url = siemens.url(o.url);
        let body;

        if (method === 'GET' || method === 'HEAD') {
            const qs = toParams(o.data).toString();
            if (qs) url += (url.includes('?') ? '&' : '?') + qs;
        } else if (o.json) {
            headers['Content-Type'] = 'application/json;charset=UTF-8';
            body = JSON.stringify(o.data === undefined ? {} : o.data);
        } else if (o.multipart) {
            body = toFormData(o.data);            // Content-Type(boundary)은 브라우저가 붙인다
        } else {
            headers['Content-Type'] = 'application/x-www-form-urlencoded;charset=UTF-8';
            body = toParams(o.data);
        }

        const form = $el(o.form);
        const button = $el(o.button);
        if (form) siemens.form.clearErrors(form);
        if (button) button.disabled = true;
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
            return { response: res, data };
        } catch (e) {
            const err = e instanceof FetchError ? e : new FetchError('http', 0, { message: e.message });
            if (form && err.data && Array.isArray(err.data.errors)) siemens.form.showErrors(form, err.data.errors);
            if (o.handleError) { err.handled = true; handleError(err); }
            throw err;
        } finally {
            clearTimeout(timer);
            if (o.loading) siemens.loading.hide();
            if (button) button.disabled = false;
        }
    }

    /**
     * 기본 호출. Promise<응답 본문>.
     * 예) siemens.fetch.request({ url: '/adm/user/save', method: 'POST', data: form, form: form })
     */
    const request = options => send(options).then(r => r.data);

    /** (url, data, 옵션) 형태의 단축 함수를 만든다. fixed: 그 함수의 고정 옵션 */
    const shortcut = fixed => (url, data, options) => request(Object.assign({ url, data }, fixed, options));

    siemens.fetch = {
        request,

        /** GET. 예) siemens.fetch.get('/adm/user/list', { page: 1 }).then(res => ...) */
        get: shortcut({ method: 'GET' }),

        /** POST (x-www-form-urlencoded). data: 객체 | FormData | 폼 요소. (gb-siemens siemens.ajax.post) */
        post: shortcut({ method: 'POST' }),

        /** JSON 본문 POST (서버는 @RequestBody). 예) siemens.fetch.postJson('/x/saveAll', rows) */
        postJson: shortcut({ method: 'POST', json: true }),

        /** 파일 업로드 (multipart/form-data). (gb-siemens siemens.ajax.multipart) */
        upload: shortcut({ method: 'POST', multipart: true }),

        /** HTML 조각 받기 */
        getHtml: shortcut({ method: 'GET', dataType: 'html', loading: false }),

        /** 폼 POST. 400 검증 오류는 해당 폼 필드에 표시한다. 예) siemens.fetch.postForm('/x/save', '#saveForm') */
        postForm: (url, form, options) => request(Object.assign({ url, data: $el(form), method: 'POST', form }, options)),

        handleError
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
    const ERROR_ATTR = 'data-siemens-error';

    /** 입력 요소의 오류 문구 요소 (input-group 안이면 그룹 바로 뒤). 없으면 null */
    function errorBox(input) {
        const next = (input.closest('.input-group') || input).nextElementSibling;
        return next && next.hasAttribute(ERROR_ATTR) ? next : null;
    }

    function clearError(input) {
        input.classList.remove('is-invalid');
        const box = errorBox(input);
        if (box) box.remove();
    }

    siemens.form = {
        /** 폼 → 객체. 같은 이름이 여러 개면 배열. 예) siemens.form.toObject('#searchForm') */
        toObject(form) {
            const obj = {};
            new FormData($el(form)).forEach((v, k) => { obj[k] = k in obj ? [].concat(obj[k], v) : v; });
            return obj;
        },

        /** 필드 오류 표시. errors: [{ field, message }] (Spring BindingResult 의 FieldError 형태). 첫 오류 필드에 포커스 */
        showErrors(form, errors) {
            const f = $el(form);
            let first = null;
            (errors || []).forEach(e => {
                const input = f.querySelector('[name="' + CSS.escape(e.field) + '"]');
                if (!input) return;
                input.classList.add('is-invalid');
                let box = errorBox(input);
                if (!box) {
                    box = document.createElement('div');
                    box.className = 'invalid-feedback d-block';
                    box.setAttribute(ERROR_ATTR, '');
                    (input.closest('.input-group') || input).after(box);
                }
                box.textContent = e.message || '';
                first = first || input;
            });
            if (first) first.focus();
        },

        /** 필드 오류 표시 제거 */
        clearErrors(form) {
            const f = $el(form);
            if (!f) return;
            f.querySelectorAll('.is-invalid').forEach(el => el.classList.remove('is-invalid'));
            f.querySelectorAll('[' + ERROR_ATTR + ']').forEach(el => el.remove());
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

    // 오류 표시된 필드를 고치면 표시를 지움
    ['input', 'change'].forEach(type => document.addEventListener(type, e => {
        if (e.target.classList && e.target.classList.contains('is-invalid')) clearError(e.target);
    }));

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
    // siemens.excel
    // ===========================================================================
    const EXCEL_DEFAULTS = { table: '#tableList', form: '#searchForm' };
    const EXCEL_TIMEOUT = 300000;   // 엑셀 생성은 오래 걸릴 수 있어 5분

    function setHidden(form, name, value) {
        let input = form.querySelector('input[name="' + name + '"]');
        if (!input) {
            input = document.createElement('input');
            input.type = 'hidden';
            input.name = name;
            form.appendChild(input);
        }
        input.value = value;
    }

    /** Content-Disposition 에서 파일명 읽기 (filename*=UTF-8''... 우선) */
    function fileName(res, fallback) {
        const cd = res.headers.get('Content-Disposition') || '';
        const star = /filename\*\s*=\s*(?:UTF-8'[^']*')?([^;]+)/i.exec(cd);
        const plain = /filename\s*=\s*"?([^";]+)"?/i.exec(cd);
        const raw = star ? star[1].trim().replace(/^"|"$/g, '') : plain ? plain[1] : null;
        if (!raw) return fallback || 'download';
        try { return decodeURIComponent(raw.replace(/\+/g, ' ')); } catch (e) { return raw; }
    }

    function saveBlob(blob, name) {
        const a = document.createElement('a');
        a.href = URL.createObjectURL(blob);
        a.download = name;
        document.body.appendChild(a);
        a.click();
        a.remove();
        setTimeout(() => URL.revokeObjectURL(a.href), 1000);
    }

    siemens.excel = {
        /**
         * 엑셀 헤더 파라미터: table 의 th[data-id] → form 의 hidden headerList(JSON {id: 제목}).
         * options: { table: '#tableList', form: '#searchForm' }
         */
        header(options) {
            const o = Object.assign({}, EXCEL_DEFAULTS, options);
            const header = {};
            $el(o.table).querySelectorAll('thead th[data-id]').forEach(th => { header[th.dataset.id] = th.textContent.trim(); });
            setHidden($el(o.form), 'headerList', JSON.stringify(header));
        },

        /** 헤더 + 화면에 보이는 본문(td[data-id], rowspan 은 펼쳐서)을 hidden bodyList(JSON 배열)로 넣음 */
        headerAll(options) {
            const o = Object.assign({}, EXCEL_DEFAULTS, options);
            siemens.excel.header(o);

            const carry = {};   // rowspan 으로 아래 행에 이어지는 값 { id: { left, text } }
            const rows = Array.from($el(o.table).querySelectorAll('tbody tr'), tr => {
                const row = {};
                Object.keys(carry).forEach(id => {
                    if (carry[id].left > 0) { row[id] = carry[id].text; carry[id].left--; }
                });
                tr.querySelectorAll('td[data-id]').forEach(td => {
                    const id = td.dataset.id;
                    row[id] = td.textContent.trim();
                    if (td.rowSpan > 1) carry[id] = { left: td.rowSpan - 1, text: row[id] };
                });
                return row;
            });
            setHidden($el(o.form), 'bodyList', JSON.stringify(rows));
        },

        /**
         * 파일 다운로드 (POST). 파일명은 Content-Disposition 에서 읽음.
         * 예) siemens.excel.header(); siemens.excel.download({ url: '/adm/user/excel', data: '#searchForm' })
         * options: { url, data(객체|FormData|폼|선택자), method: 'POST', fileName(기본 파일명), timeout }
         */
        async download({ url, data, method = 'POST', fileName: fallback, timeout = EXCEL_TIMEOUT }) {
            const { response, data: blob } = await send({ url, data: $el(data), method, dataType: 'blob', timeout });

            // 서버가 200 으로 JSON 오류를 돌려준 경우
            if (/json/i.test(response.headers.get('Content-Type') || '')) {
                let message = siemens.config.messages.error;
                try { message = JSON.parse(await blob.text()).message || message; } catch (e) { /* 기본 메시지 사용 */ }
                siemens.alert(message);
                const err = new FetchError('http', response.status, { message });
                err.handled = true;
                throw err;
            }
            saveBlob(blob, fileName(response, fallback));
        }
    };

    // ===========================================================================
    // siemens.util
    // ===========================================================================
    const pad2 = n => String(n).padStart(2, '0');

    const util = siemens.util = {
        /** null, undefined, '', 빈 배열이면 true */
        isNull: value => isNil(value) || value === '' || (Array.isArray(value) && value.length === 0),

        /** 빈 값이면 기본값 */
        nvl: (value, defaultValue) => (util.isNull(value) ? defaultValue : value),

        /** 'yyyyMMdd' → 'yyyy.MM.dd.' (ch 로 구분자 변경, 8자리가 아니면 그대로) */
        day(value, ch = '.') {
            if (util.isNull(value)) return value;
            const v = String(value).trim();
            return v.length === 8 ? v.substring(0, 4) + ch + v.substring(4, 6) + ch + v.substring(6, 8) + '.' : v;
        },

        /** 'HHmm' → 'HH:mm'  (예: '930' → '09:30') */
        time(value, ch = ':') {
            if (util.isNull(value)) return '';
            const v = String(value).trim().padStart(4, '0');
            return v.substring(0, 2) + ch + v.substring(2, 4);
        },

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
            if (util.isNull(value)) return '';
            const parts = util.uncomma(value).split('.');
            parts[0] = parts[0].replace(/\B(?=(\d{3})+(?!\d))/g, ',');
            return parts.join('.');
        },

        /** 콤마 제거 */
        uncomma: value => str(value).replace(/,/g, ''),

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
        },

        /**
         * 같은 값이 연속된 셀을 rowspan 으로 병합. 데이터는 기준 열로 정렬되어 있어야 한다.
         * className 열이 기준이고, num 이 2 이상이면 className2 ~ className{num} 열도 같은 범위로 병합한다.
         * 빈 값은 병합하지 않는다(mergeEmpty: true 면 병합).  예) <td class="mg">, <td class="mg2"> → siemens.util.mergeRow('mg', 2)
         */
        mergeRow(className, num = 1, mergeEmpty = false) {
            if (util.isNull(className)) return;
            const names = [className];
            for (let n = 2; n <= num; n++) names.push(className + n);
            const columns = names.map(name => Array.from(document.querySelectorAll('.' + CSS.escape(name))));
            const main = columns[0];
            const text = i => main[i].textContent.trim();

            let start = 0;
            for (let i = 1; i <= main.length; i++) {
                if (i < main.length && text(i) === text(start) && (mergeEmpty || text(start) !== '')) continue;
                const span = i - start;
                if (span > 1) {
                    columns.forEach(cells => {
                        if (!cells[start]) return;
                        cells[start].rowSpan = span;
                        cells.slice(start + 1, i).forEach(cell => cell.remove());
                    });
                }
                start = i;
            }
        },

        /** 한 열만 병합 (빈 값도 병합). gb-siemens mergeRowSingle */
        mergeRowSingle: className => util.mergeRow(className, 1, true)
    };

    // ===========================================================================
    // siemens.valid
    // ===========================================================================
    const SEARCH_EXP = /^[ㄱ-ㅎㅏ-ㅣ가-힣a-zA-Z0-9.,/\-_'+\s]+$/;
    const SEARCH_MAX = 200;

    /** 입력 요소의 이름: label[for] → 바로 앞 label → title → name */
    function labelOf(input) {
        const byFor = input.id && document.querySelector('label[for="' + CSS.escape(input.id) + '"]');
        const prev = input.previousElementSibling;
        const label = byFor || (prev && prev.tagName === 'LABEL' ? prev : null);
        return label ? label.textContent.trim() : (input.title || input.name || '');
    }

    siemens.valid = {
        /**
         * 검색 폼의 텍스트 입력 검사 (허용 문자, 200자). 통과하면 true.
         * 예) if (!siemens.valid.search('#searchForm')) return;
         */
        search(form) {
            const inputs = $el(form).querySelectorAll('input[type=text], input[type=search], input:not([type])');
            for (const input of inputs) {
                const v = input.value;
                if (util.isNull(v)) continue;
                const message =
                    !SEARCH_EXP.test(v) ? '는 검색 시 한글/영문/숫자/특수문자 . , / - _ \' + 만 입력 가능합니다.'
                    : v.length > SEARCH_MAX ? '은(는) ' + SEARCH_MAX + '자 이상 입력하실 수 없습니다.'
                    : null;
                if (message) {
                    siemens.alert(labelOf(input) + message).then(() => input.focus());
                    return false;
                }
            }
            return true;
        },

        /** 4자리 숫자 시간(HHmm, 2400 이하)인지 */
        time: value => /^\d{4}$/.test(str(value)) && Number(value) <= 2400,

        /** 입력값을 maxlength 에서 자름 (type=number 는 maxlength 가 동작하지 않으므로) */
        maxlength(input) {
            const max = Number(input.getAttribute('maxlength'));
            if (max > 0 && input.value.length > max) input.value = input.value.slice(0, max);
        }
    };

    // <input type="number" maxlength="4"> 는 자동으로 자름 (gb-siemens oninput="maxlength(this)" 대체)
    document.addEventListener('input', e => {
        const t = e.target;
        if (t.tagName === 'INPUT' && t.type === 'number' && t.hasAttribute('maxlength')) siemens.valid.maxlength(t);
    });
})();
