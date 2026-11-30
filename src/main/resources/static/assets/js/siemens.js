// Operation Hub 공통 함수: window.siemens  (jQuery 없음, Bootstrap 5 bundle 필요)
// gb-siemens 의 siemens.js(siemens.ajax, modal_show, handleError)를 fetch 기반으로 옮긴 것.
//
//   siemens.fetch   서버 호출 (로딩바, CSRF, 타임아웃, 공통 에러 처리)
//   siemens.modal   서버 렌더링 모달 조각 열기 (gb-siemens modal_show)
//   siemens.alert / confirm / loading
//   siemens.excel   엑셀 다운로드
//   siemens.form    폼 직렬화, 필수값 검사, 항목 켜고 끄기, 목록 필터 비교
//   siemens.dateNav 날짜 / 월 이동 (◀ 2026년 4월 17일 ▶)
//   siemens.util    날짜/숫자 포맷, HTML 이스케이프, option 만들기 등
//
// 응답 규칙
//   - HTTP 2xx: 응답 본문을 그대로 resolve 한다. 서버의 공통 응답(JsonResponse)이면 { result: true, message: 'SUCCESS', data } 이다.
//   - HTTP 4xx/5xx, 네트워크 오류, 타임아웃: 공통 메시지를 띄우고 FetchError(type, status, data)로 reject 한다.
//     업무 오류(HTTP 400, JsonResponse 의 result: false)는 응답의 data 에 든 안내 문구를 띄운다. 화면은 성공한 경우만 처리하면 된다.
//     세션 만료(401): '세션이 만료되었습니다' 알림 뒤 로그인 화면(siemens.config.loginUrl)으로 이동. 로그인 화면으로 넘겨진(redirect) 응답도 401 로 본다.
//     권한 없음(403): 서버가 준 안내 문구(없으면 '권한이 없습니다') 알림. 화면은 그대로 둔다.
//     siemens.fetch 를 거치는 모든 호출(siemens.dataTable 조회, siemens.modal.open 팝업 포함)에 똑같이 적용된다.
//   - 공통 처리를 이미 했으므로 화면에서 .catch 를 붙이지 않아도 콘솔에 Uncaught 오류가 남지 않는다.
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
        downloadTimeout: 600000,    // 파일 다운로드(siemens.excel.download) 타임아웃(ms). 큰 엑셀은 만드는 데 오래 걸린다
        messages: {
            error: '오류가 발생했습니다.',          // 아래 세 문구(error / session / forbidden)는 CS Webtool 의 handleError 와 같다
            network: '서버에 연결할 수 없습니다. 네트워크 상태를 확인해 주세요.',
            timeout: '요청 시간이 초과되었습니다. 잠시 후 다시 시도해 주세요.',
            session: '세션이 만료되어 재로그인 부탁드립니다.',
            forbidden: '권한이 없습니다.',
            notFound: '요청한 주소를 찾을 수 없습니다.',
            invalid: '입력값을 확인해 주세요.'
        }
    }, siemens.config);

    // contextPath 를 붙인 주소. 예) siemens.url('/adm/user/list')
    siemens.url = function (path) {
        if (!path || /^([a-z]+:)?\/\//i.test(path)) return path;
        const ctx = siemens.config.contextPath;
        return ctx && path.startsWith('/') && !path.startsWith(ctx + '/') ? ctx + path : path;
    };

    // ===========================================================================
    // 내부 도우미
    // ===========================================================================
    // 선택자 또는 요소 → 요소
    const $el = target => (typeof target === 'string' ? document.querySelector(target) : target);

    const isNil = v => v === null || v === undefined;
    const str = v => (isNil(v) ? '' : String(v));

    // 객체 | FormData | 폼 → URLSearchParams (파일은 제외). 배열은 같은 이름으로 반복(Spring List 바인딩), null/undefined 는 제외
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

    // 폼 | FormData → JSON 으로 보낼 객체 (@RequestBody 가 받는 모양). 파일은 제외.
    // 이름의 점과 대괄호를 구조로 풀고, 같은 이름이 여러 개면 배열로 만든다:
    //   user.name=kim                → { user: { name: 'kim' } }
    //   items[0].code=A, items[1]... → { items: [{ code: 'A' }, ...] }
    //   tags=a, tags=b  (또는 tags[]) → { tags: ['a', 'b'] }
    function toJson(data) {
        const fd = data instanceof FormData ? data : new FormData(data);
        const root = {};
        const own = (o, k) => Object.prototype.hasOwnProperty.call(o, k);

        fd.forEach((value, name) => {
            if (typeof value !== 'string') return;
            const keys = name.replace(/\]/g, '').split(/[.[]/);     // 'items[0].code' → ['items', '0', 'code']
            if (keys.some(k => k === '__proto__' || k === 'constructor' || k === 'prototype')) return;
            let cur = root;
            keys.forEach((key, i) => {
                if (i < keys.length - 1) {
                    if (!own(cur, key) || typeof cur[key] !== 'object') cur[key] = /^\d*$/.test(keys[i + 1]) ? [] : {};
                    cur = cur[key];
                } else if (key === '' && Array.isArray(cur)) {
                    cur.push(value);                                // tags[]
                } else if (own(cur, key)) {
                    cur[key] = [].concat(cur[key], value);          // 같은 이름 반복
                } else {
                    cur[key] = value;
                }
            });
        });
        return root;
    }

    function csrfHeader() {
        const token = document.querySelector('meta[name="_csrf"]');
        const header = document.querySelector('meta[name="_csrf_header"]');
        return token && header ? { [header.content]: token.content } : {};
    }

    // ===========================================================================
    // siemens.fetch
    // ===========================================================================

    // 서버 호출 실패 정보. type: http | network | timeout,  status: HTTP 상태(네트워크 오류는 0),  data: 응답 본문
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
    let forbiddenAlerted = false;

    // 오류 응답 본문에서 화면에 보여 줄 문구를 꺼낸다 (없으면 null).
    // 공통 응답(JsonResponse, result: false): data 가 안내 문구이거나 { 항목: 문구 } (검증 오류, 첫 문구를 쓴다). message 는 오류 코드라 보여 주지 않는다.
    // 그 밖의 응답: message
    function serverMessage(data) {
        if (!data || typeof data !== 'object') return null;
        if (data.result !== false) return data.message || null;
        if (typeof data.data === 'string') return data.data;
        if (data.data && typeof data.data === 'object') return Object.values(data.data)[0] || null;
        return null;
    }

    // 공통 에러 처리 (gb-siemens handleError). 알림을 닫은 뒤 resolve
    async function handleError(err) {
        const m = siemens.config.messages;
        const serverMsg = serverMessage(err.data);

        if (err.type === 'timeout') return siemens.alert(m.timeout);
        if (err.type === 'network') return siemens.alert(m.network);

        switch (err.status) {
            case 401:   // 세션 만료(로그인 안 됨): 알림 뒤 로그인 화면으로. 여러 요청이 동시에 실패해도 한 번만 알림
                if (sessionAlerted) return;
                sessionAlerted = true;
                await siemens.alert(m.session);
                location.href = siemens.url(siemens.config.loginUrl);
                return;
            case 403:   // 권한 없음: 서버가 준 안내 문구(없으면 기본 문구). 여러 요청이 함께 막혀도 알림은 하나만 띄운다
                if (sessionAlerted || forbiddenAlerted) return;
                forbiddenAlerted = true;
                await siemens.alert(serverMsg || m.forbidden);
                forbiddenAlerted = false;
                return;
            case 404: return siemens.alert(m.notFound);
            case 400: return siemens.alert(serverMsg || m.invalid);
            default: return siemens.alert(serverMsg || m.error);
        }
    }

    // 세션 만료로 로그인 페이지로 리다이렉트된 응답인지
    function isLoginRedirect(res) {
        if (!res.redirected) return false;
        const u = new URL(res.url);
        return /\/login(\b|$|\?)/.test(u.pathname + u.search);
    }

    // 응답의 Content-Disposition 에서 파일 이름 (filename*=UTF-8'' 를 먼저, 없으면 filename). 없으면 null
    function fileName(res) {
        const cd = res.headers.get('Content-Disposition') || '';
        const star = /filename\*=UTF-8''([^;]+)/i.exec(cd);
        const plain = /filename="?([^";]+)"?/i.exec(cd);
        const raw = star ? star[1] : plain ? plain[1] : null;
        if (!raw) return null;
        try { return decodeURIComponent(raw); } catch (e) { return raw; }
    }

    async function readBody(res, dataType) {
        const text = await res.text();
        if (dataType === 'html' || dataType === 'text') return text;
        if (!text) return null;
        try { return JSON.parse(text); } catch (e) { return text; }
    }

    // 서버 호출. Promise<응답 본문>. siemens.fetch.get 과 siemens.modal.open 이 함께 쓴다.
    // GET 은 data 를 쿼리스트링으로, 그 외는 x-www-form-urlencoded 본문으로 보낸다 (contentType: 'json' 이면 JSON 본문, 'multipart' 면 FormData).
    // 이 함수가 브라우저의 fetch 와 이름이 같아 가리므로, 이 파일 안에서 브라우저 fetch 는 window.fetch 로 부른다.
    async function fetch(options) {
        const o = Object.assign({
            method: 'GET',
            dataType: 'json',       // json | html | text | blob (파일: { blob, fileName } 으로 resolve)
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
        } else if (o.contentType === 'json') {
            headers['Content-Type'] = 'application/json;charset=UTF-8';
            body = JSON.stringify(isNil(o.data) ? {} : (o.data instanceof HTMLFormElement || o.data instanceof FormData ? toJson(o.data) : o.data));
        } else if (o.contentType === 'multipart') {
            // Content-Type(경계 값 포함)은 브라우저가 붙이도록 비워 둔다
            body = o.data instanceof FormData ? o.data : new FormData($el(o.data));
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
                res = await window.fetch(url, { method, headers, body, signal: ctrl.signal, cache: 'no-store', credentials: 'same-origin' });
            } catch (e) {
                throw new FetchError(e.name === 'AbortError' ? 'timeout' : 'network', 0, null);
            }
            if (isLoginRedirect(res)) throw new FetchError('http', 401, null);

            // 파일: 본문을 받는 동안 로딩바가 떠 있다. 오류 응답은 아래에서 JSON 으로 읽어 공통 처리한다
            if (res.ok && o.dataType === 'blob') return { blob: await res.blob(), fileName: fileName(res) };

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
        // GET. options: { loading, timeout, handleError, headers }
        // 예) const res = await siemens.fetch.get('/adm/user/list', { page: 1 });
        get: function (url, data, options) {
            return fetch(Object.assign({ url, data, method: 'GET' }, options));
        },

        // 본문을 application/json 으로 보낸다 (컨트롤러: @RequestBody). data: 객체 | 폼 | FormData.
        // 폼을 넘기면 siemens.form.toJson 규칙으로 바꿔 보낸다.
        // options: { method, loading, timeout, handleError, headers }. method 는 기본 'POST' 이고 'PUT' / 'PATCH' / 'DELETE' 로 바꿀 수 있다.
        // 예) const res = await siemens.fetch.postJson('/adm/user/save', form);
        //     siemens.fetch.postJson('/adm/user/3', form, { method: 'PUT' })
        //     siemens.fetch.postJson('/adm/user/3', null, { method: 'DELETE' })
        postJson: function (url, data, options) {
            return fetch(Object.assign({ url, data, method: 'POST', contentType: 'json' }, options));
        },

        // 파일을 함께 보낸다 (multipart/form-data, 컨트롤러: @RequestParam MultipartFile). data: 폼(선택자 / 요소) | FormData.
        // options: { loading, timeout, handleError, headers }
        // 예) const res = await siemens.fetch.multipart('/admin/pmts/excel-upload', '#pmts-excel-upload-form');
        multipart: function (url, data, options) {
            return fetch(Object.assign({ url, data, method: 'POST', contentType: 'multipart' }, options));
        },

        // handleError: false 로 부른 화면이 직접 다루지 않는 오류를 공통 처리(알림, 401 로그인 이동, 403)에 넘긴다.
        // message(err): 오류 응답에서 화면에 보여 줄 문구 (JsonResponse 의 data 문구 또는 항목 오류의 첫 문구, 없으면 null)
        // 예) try { await siemens.fetch.multipart(url, form, { handleError: false }); }
        //     catch (err) { if (err.status === 400) result.textContent = siemens.fetch.message(err); else siemens.fetch.handleError(err); }
        handleError: function (err) {
            if (!(err instanceof FetchError)) err = new FetchError('http', 0, { message: err && err.message });
            err.handled = true;
            return handleError(err);
        },

        message: function (err) {
            return err ? serverMessage(err.data) : null;
        }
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
        show: function () {
            loadingCount++;
            if (document.getElementById('siemens-loading')) return;
            const el = document.createElement('div');
            el.id = 'siemens-loading';
            el.className = 'siemens-loading';
            el.setAttribute('role', 'status');
            el.innerHTML = '<div class="spinner-border"><span class="visually-hidden">처리 중...</span></div>';
            document.body.appendChild(el);
        },

        // force: true 면 남은 요청 수와 상관없이 닫음
        hide: function (force) {
            loadingCount = force ? 0 : Math.max(0, loadingCount - 1);
            if (loadingCount > 0) return;
            const el = document.getElementById('siemens-loading');
            if (el) el.remove();
        }
    };

    // ===========================================================================
    // siemens.alert / confirm
    // ===========================================================================
    // 모달을 띄운다. 이미 떠 있는 모달이 있으면 그 위에 오도록 z-index 를 올린다 (모달 위의 모달).
    // Bootstrap 은 겹친 모달을 고려하지 않아 모달과 배경(backdrop)의 z-index 가 모두 같기 때문이다.
    function showModal(instance, box) {
        const depth = Array.from(document.querySelectorAll('.modal.show')).filter(m => m !== box).length;
        if (depth) box.style.zIndex = 1055 + depth * 20;
        instance.show();
        if (!depth) return;
        const backdrops = document.querySelectorAll('body > .modal-backdrop');
        if (backdrops.length) backdrops[backdrops.length - 1].style.zIndex = 1050 + depth * 20;
    }

    // 겹친 모달 중 하나가 닫히면 Bootstrap 이 body 의 스크롤 잠금을 풀어 버리므로, 남은 모달이 있으면 다시 잠근다
    document.addEventListener('hidden.bs.modal', () => {
        if (document.querySelector('.modal.show')) document.body.classList.add('modal-open');
    });

    // 알림 창. CS Webtool 과 같이 브라우저 기본 알림 창(window.alert)으로 띄운다.
    // 화면 코드는 창이 닫힌 뒤의 일을 await 뒤에 쓴다 (Promise<void>). 예) await siemens.alert('저장되었습니다.'); table.reload();
    siemens.alert = async function (message) {
        window.alert(message);
    };

    // 확인 창. 브라우저 기본 확인 창(window.confirm). Promise<boolean>. 예) if (!await siemens.confirm('삭제하시겠습니까?')) return;
    siemens.confirm = async function (message) {
        return window.confirm(message);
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

    // innerHTML 로 넣은 <script> 는 실행되지 않으므로 다시 만들어 실행 (jQuery .html() 과 같은 동작)
    function runScripts(root) {
        root.querySelectorAll('script').forEach(old => {
            const s = document.createElement('script');
            Array.from(old.attributes).forEach(a => s.setAttribute(a.name, a.value));
            s.textContent = old.textContent;
            old.replaceWith(s);
        });
    }

    // 모달과, 그 모달을 담고 있던 칸(.siemens-modal-holder)을 지운다
    // 요소에서 이벤트가 한 번 일어날 때 resolve 하는 Promise (이벤트를 await 할 수 있게 하는 곳은 여기 하나다)
    function waitEvent(el, name) {
        return new Promise(resolve => el.addEventListener(name, resolve, { once: true }));
    }

    // 모달마다 open 의 onClose 콜백과 close(target, result) 로 넘긴 결과
    const modalCallbacks = new WeakMap();
    const modalResults = new WeakMap();

    // 모달을 DOM 에서 지우고, open 에서 받은 onClose 콜백을 한 번 부른다 (close 로 넘긴 결과를 인자로)
    function removeModal(box) {
        const instance = bootstrap.Modal.getInstance(box);
        if (instance) instance.dispose();
        (box.closest('.siemens-modal-holder') || box).remove();

        const onClose = modalCallbacks.get(box);
        const result = modalResults.get(box);
        modalCallbacks.delete(box);
        modalResults.delete(box);
        if (onClose) onClose(result);
    }

    // #modal_area 에 떠 있는 모달 중 맨 위(마지막에 연 것)
    function topModal() {
        const list = document.querySelectorAll('#modal_area .modal');
        return list.length ? list[list.length - 1] : null;
    }

    siemens.modal = {
        // 서버에서 모달 HTML(.modal 요소)을 받아 #modal_area 에 넣고 띄운다. 닫히면 DOM 에서 제거.
        // Promise<모달 요소>.  options: {
        //   method:   'GET' | 'POST',
        //   multiple: false  이미 열린 모달을 닫고 연다 (기본)
        //             true   열린 모달을 그대로 두고 그 위에 겹쳐 연다 (모달 안에서 검색 팝업을 여는 경우 등)
        //   backdrop: 'static', keyboard: true,
        //   onClose:  function (result)  팝업이 닫혀 DOM 에서 지워진 뒤 한 번 불린다 (닫기 버튼, X, Esc, close / closeAll 모두).
        //             result 는 팝업 안에서 siemens.modal.close(box, result) 로 넘긴 값이고, 그냥 닫았으면 undefined
        // }
        // 예) const box = await siemens.modal.open('/adm/holiday/addForm', { seq: 3 }); box.querySelector('input').focus();
        //     siemens.modal.open('/com/hospital/search', null, { multiple: true })
        //     siemens.modal.open('/admin/hr-table/form', { idx: 3 }, { onClose: saved => { if (saved) table.reload(); } })
        // 겹쳐 열 때 주의: 같은 조각을 두 번 열면 id 가 겹친다. 조각 안의 스크립트는 id 대신 자기 모달 요소 안에서 찾는다.
        open: async function (url, params, { method = 'GET', multiple = false, backdrop = 'static', keyboard = true, onClose = null } = {}) {
            const html = await fetch({ url, data: params, method, dataType: 'html' });
            if (!multiple) await siemens.modal.closeAll();

            const holder = document.createElement('div');
            holder.className = 'siemens-modal-holder';
            holder.innerHTML = html;
            modalArea().appendChild(holder);
            runScripts(holder);

            const box = holder.querySelector('.modal');
            if (!box) {
                holder.remove();
                throw new Error('응답에 .modal 요소가 없습니다: ' + url);
            }
            if (typeof onClose === 'function') modalCallbacks.set(box, onClose);
            box.addEventListener('hidden.bs.modal', e => { if (e.target === box) removeModal(box); });
            showModal(bootstrap.Modal.getOrCreateInstance(box, { backdrop, keyboard }), box);
            return box;
        },

        // 맨 위의 모달 하나를 닫는다 (모달 안에서 저장 완료 후 호출). 특정 모달을 닫으려면 그 요소를 넘긴다.
        // result: open 의 onClose 콜백에 넘길 값 (예: 저장했으면 true). Promise<void>: 완전히 닫힌 뒤(onClose 가 불린 뒤) resolve
        // 예) await siemens.modal.close(box, true);
        close: async function (target, result) {
            const box = target ? $el(target) : topModal();
            if (!box) return;
            if (result !== undefined) modalResults.set(box, result);
            const instance = bootstrap.Modal.getInstance(box);
            if (!instance || !box.classList.contains('show')) {
                removeModal(box);
                return;
            }
            const hidden = waitEvent(box, 'hidden.bs.modal');
            // 뜨는 중(애니메이션)에는 Bootstrap 이 hide 를 무시한다. 그 경우에는 다 뜬 뒤에 다시 닫는다
            // (팝업을 열자마자 저장해서 바로 닫는 경우에 팝업이 남지 않도록)
            box.addEventListener('shown.bs.modal', () => instance.hide(), { once: true });
            instance.hide();
            await hidden;
        },

        // 겹쳐 열린 모달을 위에서부터 모두 닫는다. Promise<void>
        closeAll: async function () {
            while (topModal()) await siemens.modal.close();
        }
    };

    // ===========================================================================
    // siemens.excel  (gb-siemens siemens.excel.download)
    // ===========================================================================
    siemens.excel = {
        // 엑셀 다운로드. 서버가 만든 파일을 siemens.fetch 로 GET 해서 받고 브라우저 저장으로 넘긴다 (컨트롤러: excelHelper.export).
        // 파일이 다 내려올 때까지 로딩바가 뜨고, 서버 오류는 다른 호출과 같은 공통 알림으로 보여 준다. 성공 메시지는 없다.
        // data: 조회 조건. 객체 또는 검색 폼(선택자 / 요소). options: { loading, timeout (기본 siemens.config.downloadTimeout), handleError }
        // Promise<void>: 저장 창으로 넘긴 뒤 resolve. 예) await siemens.excel.download('/admin/hr-table/excel', '#search-form');
        download: async function (url, data, options) {
            const target = typeof data === 'string' ? document.querySelector(data) : data;
            const params = target instanceof HTMLFormElement ? siemens.form.toObject(target) : (target || {});
            const file = await fetch(Object.assign({ url, data: params, method: 'GET', dataType: 'blob', timeout: siemens.config.downloadTimeout }, options));

            const href = URL.createObjectURL(file.blob);
            const a = document.createElement('a');
            a.href = href;
            a.download = file.fileName || 'download.xlsx';
            document.body.appendChild(a);
            a.click();
            a.remove();
            // 클릭 직후 지우면 일부 브라우저에서 저장이 끊기므로 잠시 뒤에 해제한다
            setTimeout(() => URL.revokeObjectURL(href), 10000);
        }
    };

    // ===========================================================================
    // siemens.form
    // ===========================================================================
    siemens.form = {
        // 폼 → 객체. 같은 이름이 여러 개면 배열. 예) siemens.form.toObject('#searchForm')
        toObject: function (form) {
            const obj = {};
            new FormData($el(form)).forEach((v, k) => { obj[k] = k in obj ? [].concat(obj[k], v) : v; });
            return obj;
        },

        // 폼 → JSON 으로 보낼 객체 (application/json, @RequestBody). 이름의 점/대괄호를 구조로 푼다.
        // 예) siemens.form.toJson(form)  →  { user: { name: 'kim' }, items: [{ code: 'A' }], tags: ['a', 'b'] }
        //     siemens.fetch.postJson(url, form) 은 이 변환을 알아서 한다. 값을 고쳐서 보낼 때만 직접 부른다.
        toJson: function (target) {
            return toJson($el(target));
        },

        // 브라우저 기본 검사(required, pattern 등). 틀린 항목을 빨갛게 표시하고 통과 여부를 돌려준다.
        // 예) if (!siemens.form.validate(form)) return;
        validate: function (form) {
            const f = $el(form);
            f.classList.add('was-validated');
            return f.checkValidity();
        },

        // 입력 항목을 켜고 끈다. 끄는 항목은 값도 비운다(체크박스/라디오는 선택 해제).
        // fields: 요소 하나 또는 목록(NodeList, form.elements.이름).
        // 예) siemens.form.enable(form.elements.region, team === 'CSE')
        enable: function (fields, on) {
            const list = fields instanceof Element ? [fields] : Array.from(fields || []);
            list.forEach(f => {
                f.disabled = !on;
                if (on) return;
                if (f.type === 'checkbox' || f.type === 'radio') f.checked = false;
                else f.value = '';
            });
        },

        // 목록 필터 비교: names 의 입력값이 모두 "비어 있거나 row 의 같은 이름 값과 같으면" true.
        // 예) table.bindFilter(form, r => siemens.form.matches(form, r, ['team', 'region']))
        matches: function (form, row, names) {
            const els = $el(form).elements;
            return names.every(name => !els[name].value || str(row[name]) === els[name].value);
        },

        // 입력란에서 Enter 를 누르면 fn 실행 (폼 전송은 막음). 예) siemens.form.onEnter('#searchNum', search)
        onEnter: function (input, fn) {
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
    // 날짜 / 월 이동. 글자를 누르면 달력이 열리고, 양쪽 버튼으로 하루(또는 한 달)씩 옮긴다.
    // input 이 type="date" 면 하루, type="month" 면 한 달 단위. 마크업:
    //   div.ts-date-nav#dateNav
    //     button.ts-date-btn[data-nav=prev]
    //     label.ts-date > span(표시 글자) + input[type=date | month]
    //     button.ts-date-btn[data-nav=next]
    // options: { format(date, value) → 표시 글자 (기본 'yyyy년 M월 d일' / 'yyyy년 M월'),  onChange(value, date) }
    // 반환: { input, value(), set(값 | Date), move(n) }.  처음 표시 글자는 서버가 그린 그대로 둔다.
    // 예) const nav = siemens.dateNav('#dateNav', { onChange: () => table.draw() });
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
                try {
                    input.showPicker();
                } catch (err) {
                    // 달력을 열 수 없는 환경은 무시
                }
            }
        });
        input.addEventListener('change', () => { if (input.value) set(input.value); });

        return { input, value: () => input.value, set, move };
    };

    // ===========================================================================
    // siemens.storage  (브라우저 저장소. 값은 JSON 으로 저장하므로 객체/배열/숫자를 그대로 넣고 꺼낸다)
    //   기본은 localStorage (브라우저를 닫아도 유지). { session: true } 면 sessionStorage (탭을 닫으면 삭제).
    //   저장소를 쓸 수 없는 환경(사생활 보호 모드, 용량 초과 등)에서도 오류를 내지 않는다.
    //   비밀번호, 토큰, 개인정보는 넣지 않는다.
    // ===========================================================================
    // 저장소 객체. 접근 자체가 막힌 환경이면 null
    function storageOf(options) {
        try {
            return options && options.session ? window.sessionStorage : window.localStorage;
        } catch (e) {
            return null;
        }
    }

    siemens.storage = {
        // 저장. 성공 여부(true/false) 반환. value 가 undefined 면 삭제한다.
        // 예) siemens.storage.set('schedule.view', { type: 'week' })
        //     siemens.storage.set('search.keyword', 'abc', { session: true })
        set: function (key, value, options) {
            if (value === undefined) return siemens.storage.remove(key, options);
            try {
                storageOf(options).setItem(key, JSON.stringify(value));
                return true;
            } catch (e) {
                return false;
            }
        },

        // 조회. 값이 없거나 읽을 수 없으면 defaultValue (생략 시 null)
        // 예) const view = siemens.storage.get('schedule.view', { type: 'month' })
        get: function (key, defaultValue = null, options) {
            try {
                const raw = storageOf(options).getItem(key);
                return raw === null ? defaultValue : JSON.parse(raw);
            } catch (e) {
                return defaultValue;
            }
        },

        // 삭제. 성공 여부 반환
        remove: function (key, options) {
            try {
                storageOf(options).removeItem(key);
                return true;
            } catch (e) {
                return false;
            }
        },

        // 값이 있는지 여부
        has: function (key, options) {
            try {
                return storageOf(options).getItem(key) !== null;
            } catch (e) {
                return false;
            }
        }
    };

    // ===========================================================================
    // siemens.util
    // ===========================================================================
    const pad2 = n => String(n).padStart(2, '0');

    const util = siemens.util = {
        // Date → 문자열. pattern: yyyy MM dd HH mm ss.  예) siemens.util.formatDate(new Date(), 'yyyy-MM-dd')
        formatDate: function (date, pattern = 'yyyyMMdd') {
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

        // 오늘 날짜 문자열. 기본 'yyyyMMdd'
        today: function (pattern) {
            return util.formatDate(new Date(), pattern);
        },

        // 'yyyy-MM-dd' | 'yyyyMMdd' | 'yyyy-MM' → Date (그 날 0시, 월만 주면 1일). 형식이 다르면 null
        parseDate: function (value) {
            const m = /^(\d{4})-?(\d{2})(?:-?(\d{2}))?$/.exec(str(value).trim());
            if (!m) return null;
            const d = new Date(Number(m[1]), Number(m[2]) - 1, Number(m[3] || 1));
            return isNaN(d) ? null : d;
        },

        // 숫자 3자리 콤마. 예) 1234567.8 → '1,234,567.8'
        comma: function (value) {
            const parts = str(value).replace(/,/g, '').split('.');
            parts[0] = parts[0].replace(/\B(?=(\d{3})+(?!\d))/g, ',');
            return parts.join('.');
        },

        // HTML 이스케이프. innerHTML 로 서버 데이터를 넣을 때 사용
        escapeHtml: function (value) {
            return str(value)
                .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
                .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
        },

        // option 태그 HTML. 값은 이스케이프한다. selected 와 같은 값이 선택되고, blank: true 면 맨 앞에 빈 항목.
        // 예) select.innerHTML = siemens.util.options(['PM', 'TS'], row.type, { blank: true })
        options: function (list, selected, { blank = false } = {}) {
            return (blank ? '<option value="">' + (blank === true ? '' : util.escapeHtml(blank)) + '</option>' : '') + (list || []).map(v =>
                '<option' + (str(v) === str(selected) ? ' selected' : '') + '>' + util.escapeHtml(v) + '</option>').join('');
        },

        // 연속 호출을 wait(ms) 뒤 한 번만 실행 (검색어 입력, resize 등)
        debounce: function (fn, wait = 200) {
            let timer;
            return function (...args) {
                clearTimeout(timer);
                timer = setTimeout(() => fn.apply(this, args), wait);
            };
        }
    };
})();
