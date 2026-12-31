// Operation Hub 공통 함수: window.siemens  (jQuery 없음, Bootstrap 5 bundle 필요)
// gb-siemens 의 siemens.js(siemens.ajax, modal_show, handleError)를 fetch 기반으로 옮긴 것.
//
//   siemens.fetch   서버 호출 (로딩바, CSRF, 타임아웃, 공통 에러 처리)
//   siemens.modal   서버 렌더링 모달 조각 열기 (gb-siemens modal_show)
//   siemens.alert / confirm  메시지 모달 (브라우저 alert / confirm 대신),  siemens.loading
//   siemens.excel   엑셀 다운로드
//   siemens.converter  서버로 보낼 값 바꾸기 (쿼리스트링, JSON 본문)
//   siemens.form    폼 → 객체, 필수값 검사, 항목 켜고 끄기, 목록 필터 비교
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
    const contextPathMeta = document.querySelector('meta[name="context-path"]');

    siemens.config = {
        contextPath: contextPathMeta ? contextPathMeta.content.replace(/\/+$/, '') : '',
        loginUrl: '/user/login',    // 세션 만료(401) 시 이동할 주소 (contextPath 제외)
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
    };

    // contextPath 를 붙인 주소. 예) siemens.url('/adm/user/list')
    siemens.url = function (path) {
        if (!path || /^([a-z]+:)?\/\//i.test(path)) return path;
        const contextPath = siemens.config.contextPath;
        return contextPath && path.startsWith('/') && !path.startsWith(contextPath + '/') ? contextPath + path : path;
    };

    // ===========================================================================
    // siemens.converter  (값의 모양 바꾸기: 선택자 → 요소, 서버로 보낼 쿼리스트링 / JSON 본문)
    // ===========================================================================
    siemens.converter = {
        // 선택자 또는 요소 → 요소. 공통 함수가 '#id' 와 요소를 모두 받을 수 있게 쓴다. 예) siemens.converter.toElement('#search-form')
        toElement: function (target) {
            return typeof target === 'string' ? document.querySelector(target) : target;
        },

        // 객체 → URLSearchParams (GET 쿼리스트링). 배열은 같은 이름으로 반복(Spring List 바인딩), null/undefined 는 제외
        // 예) siemens.converter.toParams({ team: 'CSE', idx: [1, 2] }).toString()  →  'team=CSE&idx=1&idx=2'
        toParams: function (data) {
            const params = new URLSearchParams();
            Object.entries(data || {}).forEach(([key, value]) => {
                if (siemens.util.isEmpty(value)) return;
                [].concat(value).forEach(item => params.append(key, item));
            });
            return params;
        },

        // 폼(선택자 / 요소) → JSON 으로 보낼 객체 (siemens.fetch.postJson → @RequestBody 가 받는 모양). 파일은 제외.
        // 이름의 점과 대괄호를 구조로 풀고, 같은 이름이 여러 개면 배열로 만든다:
        //   user.name=kim                → { user: { name: 'kim' } }
        //   items[0].code=A, items[1]... → { items: [{ code: 'A' }, ...] }
        //   tags=a, tags=b  (또는 tags[]) → { tags: ['a', 'b'] }
        // 예) await siemens.fetch.postJson(url, siemens.converter.toJson(form));
        toJson: function (target) {
            const formData = new FormData(siemens.converter.toElement(target));
            const root = {};
            const hasOwn = (object, key) => Object.prototype.hasOwnProperty.call(object, key);

            formData.forEach((value, name) => {
                if (typeof value !== 'string') return;

                const keys = name.replace(/\]/g, '').split(/[.[]/);     // 'items[0].code' → ['items', '0', 'code']
                if (keys.some(key => key === '__proto__' || key === 'constructor' || key === 'prototype')) return;
                let current = root;

                keys.forEach((key, i) => {
                    if (i < keys.length - 1) {
                        if (!hasOwn(current, key) || typeof current[key] !== 'object') current[key] = /^\d*$/.test(keys[i + 1]) ? [] : {};
                        current = current[key];
                    } else if (key === '' && Array.isArray(current)) {
                        current.push(value);                                // tags[]
                    } else if (hasOwn(current, key)) {
                        current[key] = [].concat(current[key], value);      // 같은 이름 반복
                    } else {
                        current[key] = value;
                    }
                });
            });
            return root;
        }
    };

    function csrfHeader() {
        const token = document.querySelector('meta[name="_csrf"]');
        const header = document.querySelector('meta[name="_csrf_header"]');
        return token && header ? { [header.content]: token.content } : {};
    }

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
        if (Array.isArray(data.data)) return data.data.join('\n') || null;
        if (data.data && typeof data.data === 'object') return Object.values(data.data)[0] || null;
        return null;
    }

    // 공통 에러 처리 (gb-siemens handleError). 알림을 닫은 뒤 resolve
    async function handleError(error) {
        const messages = siemens.config.messages;
        const message = serverMessage(error.data);

        if (error.type === 'timeout') return siemens.alert(messages.timeout);
        if (error.type === 'network') return siemens.alert(messages.network);

        switch (error.status) {
            // 세션 만료(로그인 안 됨): 알림 뒤 로그인 화면으로. 여러 요청이 동시에 실패해도 한 번만 알림
            case 401:
                if (sessionAlerted) return;
                sessionAlerted = true;
                await siemens.alert(messages.session);
                location.href = siemens.url(siemens.config.loginUrl);
                return;

            // 권한 없음: 서버가 준 안내 문구(없으면 기본 문구). 여러 요청이 함께 막혀도 알림은 하나만 띄운다
            case 403:
                if (sessionAlerted || forbiddenAlerted) return;
                forbiddenAlerted = true;
                await siemens.alert(message || messages.forbidden);

                // 브라우저 알림 창이 떠 있는 동안 함께 실패한 요청들은 창이 닫힌 직후에 처리된다.
                // 바로 풀면 그 요청들이 알림을 또 띄우므로 잠시(1초) 뒤에 푼다
                setTimeout(() => { forbiddenAlerted = false; }, 1000);
                return;

            case 404: return siemens.alert(messages.notFound);
            case 400: return siemens.alert(message || messages.invalid);
            default: return siemens.alert(message || messages.error);
        }
    }

    // 세션 만료로 로그인 페이지로 리다이렉트된 응답인지
    function isLoginRedirect(response) {
        if (!response.redirected) return false;
        const url = new URL(response.url);
        return /\/login(\b|$|\?)/.test(url.pathname + url.search);
    }

    // 응답의 Content-Disposition 에서 파일 이름 (filename*=UTF-8'' 를 먼저, 없으면 filename). 없으면 null
    function fileName(response) {
        const disposition = response.headers.get('Content-Disposition') || '';
        const encoded = /filename\*=UTF-8''([^;]+)/i.exec(disposition);
        const plain = /filename="?([^";]+)"?/i.exec(disposition);
        const name = encoded ? encoded[1] : plain ? plain[1] : null;
        if (!name) return null;
        try { return decodeURIComponent(name); } catch (error) { return name; }
    }

    async function readBody(response, dataType) {
        const text = await response.text();
        if (dataType === 'html') return text;
        if (!text) return null;
        try { return JSON.parse(text); } catch (error) { return text; }
    }

    // 서버 호출. Promise<응답 본문>. siemens.fetch, siemens.modal.open, siemens.excel.download 가 함께 쓴다.
    // GET 은 data 를 쿼리스트링으로, 그 외는 contentType 에 따라 보낸다 ('json': JSON 본문, 'multipart': FormData).
    // 이 함수가 브라우저의 fetch 와 이름이 같아 가리므로, 이 파일 안에서 브라우저 fetch 는 window.fetch 로 부른다.
    async function fetch(options) {
        const option = Object.assign({
            method: 'GET',
            dataType: 'json',       // json | html | blob (파일: { blob, fileName } 으로 resolve)
            loading: true,          // 로딩바 표시
            timeout: siemens.config.timeout,
            handleError: true       // false: 공통 에러 메시지를 띄우지 않음 (화면에서 try / catch 로 직접 처리)
        }, options);

        const method = option.method.toUpperCase();
        const headers = Object.assign({ 'X-Requested-With': 'XMLHttpRequest', 'x-ajax-call': 'true' }, csrfHeader());
        let url = siemens.url(option.url);
        let body;

        if (method === 'GET') {
            const query = siemens.converter.toParams(option.data).toString();
            if (query) url += (url.includes('?') ? '&' : '?') + query;

        } else if (option.contentType === 'multipart') {
            // Content-Type(경계 값 포함)은 브라우저가 붙이도록 비워 둔다
            body = new FormData(siemens.converter.toElement(option.data));

        } else {
            headers['Content-Type'] = 'application/json;charset=UTF-8';
            body = JSON.stringify(option.data);
        }

        if (option.loading) siemens.loading.show();

        const controller = new AbortController();
        const timer = setTimeout(() => controller.abort(), option.timeout);

        try {
            let response;
            try {
                response = await window.fetch(url, { method, headers, body, signal: controller.signal, cache: 'no-store', credentials: 'same-origin' });
            } catch (error) {
                throw new FetchError(error.name === 'AbortError' ? 'timeout' : 'network', 0, null);
            }
            if (isLoginRedirect(response)) throw new FetchError('http', 401, null);

            // 파일: 본문을 받는 동안 로딩바가 떠 있다. 오류 응답은 아래에서 JSON 으로 읽어 공통 처리한다
            if (response.ok && option.dataType === 'blob') return { blob: await response.blob(), fileName: fileName(response) };

            const data = await readBody(response, response.ok ? option.dataType : 'json');
            if (!response.ok) throw new FetchError('http', response.status, data);
            return data;
        } catch (error) {
            const fetchError = error instanceof FetchError ? error : new FetchError('http', 0, { message: error.message });
            if (option.handleError) { fetchError.handled = true; handleError(fetchError); }
            throw fetchError;
        } finally {
            clearTimeout(timer);
            if (option.loading) siemens.loading.hide();
        }
    }

    siemens.fetch = {
        // GET. data: 조회 조건 객체. options: { loading, handleError }
        // 예) const res = await siemens.fetch.get('/adm/user/list', { page: 1 });
        get: function (url, data, options) {
            return fetch(Object.assign({ url, data, method: 'GET' }, options));
        },

        // POST, 본문은 application/json (컨트롤러: @RequestBody). data: 객체 (폼은 siemens.converter.toJson 으로 바꿔 넘긴다)
        // 예) const res = await siemens.fetch.postJson('/adm/user/save', { idx: 3 });
        postJson: function (url, data) {
            return fetch({ url, data, method: 'POST', contentType: 'json' });
        },

        // POST, 파일을 함께 보낸다 (multipart/form-data, 컨트롤러: @RequestParam MultipartFile). form: 폼(선택자 / 요소). options: { handleError }
        // 예) const res = await siemens.fetch.multipart('/admin/pmts/excel-upload', form);
        multipart: function (url, form, options) {
            return fetch(Object.assign({ url, data: form, method: 'POST', contentType: 'multipart' }, options));
        },

        // handleError: false 로 부른 화면이 직접 다루지 않는 오류를 공통 처리(알림, 401 로그인 이동, 403)에 넘긴다.
        // 예) try { await siemens.fetch.multipart(url, form, { handleError: false }); }
        //     catch (error) { if (error.status === 400) showResult(error.data); else siemens.fetch.handleError(error); }
        handleError: function (error) {
            error.handled = true;
            return handleError(error);
        }
    };

    // 화면은 실패한 호출을 try / catch 없이 await 한다 (공통 알림은 이미 띄웠다).
    // 그대로 두면 브라우저가 콘솔에 Uncaught (in promise) 오류를 남기므로, 공통 처리한 오류는 여기서 조용히 끝낸다
    window.addEventListener('unhandledrejection', event => {
        if (event.reason instanceof FetchError && event.reason.handled) event.preventDefault();
    });

    // ===========================================================================
    // siemens.loading  (요청이 겹쳐도 마지막 요청이 끝날 때 닫힘)
    // ===========================================================================
    let loadingCount = 0;

    siemens.loading = {
        show: function () {
            loadingCount++;
            if (document.getElementById('siemens-loading')) return;
            const overlay = document.createElement('div');
            overlay.id = 'siemens-loading';
            overlay.className = 'siemens-loading';
            overlay.setAttribute('role', 'status');
            overlay.innerHTML = `<div class="spinner-border"><span class="visually-hidden">처리 중...</span></div>`;
            document.body.appendChild(overlay);
        },

        hide: function () {
            loadingCount = Math.max(0, loadingCount - 1);
            if (loadingCount > 0) return;
            const overlay = document.getElementById('siemens-loading');
            if (overlay) overlay.remove();
        }
    };

    // ===========================================================================
    // siemens.alert / confirm
    // ===========================================================================
    // 브라우저 alert / confirm 대신 Bootstrap 모달로 메시지를 띄운다. 닫히면 resolve 되므로 await 로 다음 동작을 이어 간다.
    // 다른 모달(등록 팝업 등) 위에도 뜬다 (.siemens-dialog 의 z-index). 여러 개가 겹쳐 불리면 차례로 하나씩 띄운다.
    // 확인: 확인 버튼 / Enter,  취소: 취소 버튼 / Esc / X
    let dialogQueue = Promise.resolve();

    // 다른 모달 위에 띄우는 모달(메시지 모달, siemens.modal.stack)의 backdrop 을 아래 모달보다 위로 올린다.
    // 모달을 띄운(show) 바로 뒤에 부른다: 방금 생긴 backdrop 이 맨 마지막에 있다
    function raiseBackdrop(className) {
        const backdrops = document.querySelectorAll('.modal-backdrop');
        if (backdrops.length) backdrops[backdrops.length - 1].classList.add(className);
    }

    // 위에 뜬 모달이 닫힐 때 Bootstrap 이 지운 스크롤 잠금(body 의 modal-open, overflow: hidden)을, 아래에 열린 모달이 남아 있으면 되살린다
    function restoreModalOpen() {
        if (!document.querySelector('.modal.show')) return;
        document.body.classList.add('modal-open');
        document.body.style.overflow = 'hidden';
    }

    function dialog(message, withCancel) {
        const run = dialogQueue.then(() => showDialog(message, withCancel));
        dialogQueue = run.catch(() => {});
        return run;
    }

    async function showDialog(message, withCancel) {
        // 모달 틀은 include/message-modal.jsp 의 <template> (head.jsp 가 모든 화면에 넣는다). 띄울 때마다 복사한다
        const template = document.getElementById('siemens-message-modal');
        const box = template.content.firstElementChild.cloneNode(true);

        box.setAttribute('role', withCancel ? 'alertdialog' : 'dialog');
        if (!withCancel) box.querySelector('[data-result="false"]').remove();

        // 메시지는 글자로만 넣는다 (서버 문구에 HTML 이 있어도 실행되지 않게). 줄바꿈(\n)은 CSS(pre-line)로 보인다
        box.querySelector('.siemens-dialog-message').textContent = siemens.util.nvl(message, '');
        document.body.append(box);

        let result = !withCancel;   // Esc / X 로 닫으면 alert 는 확인, confirm 은 취소
        const modal = new bootstrap.Modal(box, { backdrop: 'static', keyboard: true });

        box.addEventListener('click', event => {
            const button = event.target.closest('[data-result]');
            if (!button) return;
            result = button.dataset.result === 'true';
            modal.hide();
        });

        box.addEventListener('keydown', event => {
            // 버튼에 포커스가 있으면 그 버튼이 눌린다 (취소에서 Enter 는 취소). 그 밖에서는 Enter 가 확인
            if (event.key !== 'Enter' || event.isComposing || event.target.closest('button')) return;
            event.preventDefault();
            result = true;
            modal.hide();
        });

        // bootstrap modal event 모달창이 보여질 때
        box.addEventListener('shown.bs.modal', () => box.querySelector('[data-result="true"]').focus());
        // 사용자가 닫을 때(hidden.bs.modal)까지 기다릴 수 있게 그 이벤트를 Promise 로 감싼다. show 를 부르기 전에 걸어 둔다
        const hidden = new Promise(resolve => box.addEventListener('hidden.bs.modal', resolve, { once: true }));
        modal.show();
        
        raiseBackdrop('siemens-dialog-backdrop');
        await hidden;

        modal.dispose();
        box.remove();
        restoreModalOpen();
        return result;
    }

    // 알림. 예) await siemens.alert('저장되었습니다.');
    siemens.alert = async function (message) {
        await dialog(message, false);
    };

    // 확인 / 취소. Promise<boolean>. 예) if (!await siemens.confirm('삭제하시겠습니까?')) return;
    siemens.confirm = async function (message) {
        return dialog(message, true);
    };

    // ===========================================================================
    // siemens.modal  (gb-siemens modal_show)
    // ===========================================================================
    siemens.modal = {
        open: async function (url, params, { onClose = null } = {}) {
            const html = await fetch({ url, data: params, dataType: 'html' });
            siemens.modal.close();

            // 모달을 넣을 칸(#modal_area). 없으면 body 끝에 만든다
            let area = document.getElementById('modal_area');
            if (!area) {
                area = document.createElement('div');
                area.id = 'modal_area';
                document.body.appendChild(area);
            }

            const holder = document.createElement('div');
            holder.className = 'siemens-modal-holder';
            holder.innerHTML = html;
            area.appendChild(holder);

            // innerHTML 로 넣은 <script> 는 실행되지 않으므로 다시 만들어 실행 (jQuery .html() 과 같은 동작)
            holder.querySelectorAll('script').forEach(original => {
                const script = document.createElement('script');
                Array.from(original.attributes).forEach(attribute => script.setAttribute(attribute.name, attribute.value));
                script.textContent = original.textContent;
                original.replaceWith(script);
            });

            const box = holder.querySelector('.modal');
            if (!box) {
                holder.remove();
                throw new Error('응답에 .modal 요소가 없습니다: ' + url);
            }
            const modal = new bootstrap.Modal(box, { backdrop: 'static' });

            // 닫히면 (닫기 버튼, X, Esc, close) 조각을 지우고 onClose 를 부른다. 팝업 안에 겹쳐 띄운 모달이 닫힌 것은 무시한다
            box.addEventListener('hidden.bs.modal', event => {
                if (event.target !== box) return;
                modal.dispose();
                holder.remove();
                if (onClose) onClose(box.siemensResult);
            });

            modal.show();
            return box;
        },

        // 화면에 이미 있는 모달을 띄운다 (JSP 에 적어 둔 .modal). 열린 팝업 위에 겹쳐 띄울 때는 stack 을 쓴다.
        // 닫을 때는 siemens.modal.close(target). 예) siemens.modal.show('#equip-modal');
        show: function (target) {
            const box = siemens.converter.toElement(target);
            bootstrap.Modal.getOrCreateInstance(box).show();
        },

        // 열린 팝업을 닫는다 (팝업 안에서 저장 완료 후 호출). target 을 생략하면 #modal_area 에 떠 있는 팝업.
        // result: open 의 onClose 콜백에 넘길 값 (예: 저장했으면 true).
        // 애니메이션이 없어 이 함수가 끝나면 팝업은 이미 지워졌고 onClose 도 불린 뒤다
        // 예) siemens.modal.close(box, true);
        close: function (target, result) {
            const box = siemens.converter.toElement(target || '#modal_area .modal');
            if (!box) return;

            box.siemensResult = result;
            bootstrap.Modal.getOrCreateInstance(box).hide();
        },

        // 열린 팝업 위에 모달을 하나 더 띄운다 (팝업 안의 입력 창 등). open 은 열린 모달을 닫으므로 겹쳐 띄울 때는 이것을 쓴다.
        // target: 화면에 이미 있는 .modal 요소 (팝업 조각 안에 같이 넣어 둔다). 닫혀도 DOM 에 남아 다시 띄울 수 있고,
        // 팝업 조각이 닫히면 함께 지워진다. 메시지 모달(siemens.alert / confirm)은 이것보다 위에 뜬다.
        // Promise<void>: 닫히면 resolve
        // 예) await siemens.modal.stack('#my-schedule-form-noti-no-modal');
        stack: function (target) {
            const box = siemens.converter.toElement(target);
            box.classList.add('siemens-modal-stacked');
            const modal = bootstrap.Modal.getOrCreateInstance(box, { backdrop: 'static' });

            // 사용자가 닫을 때(hidden.bs.modal)까지 기다릴 수 있게 그 이벤트를 Promise 로 감싼다
            return new Promise(resolve => {
                box.addEventListener('hidden.bs.modal', () => {
                    restoreModalOpen();
                    resolve();
                }, { once: true });
                modal.show();
                raiseBackdrop('siemens-modal-stacked-backdrop');
            });
        }
    };

    // ===========================================================================
    // siemens.dropdown
    // ===========================================================================
    siemens.dropdown = {
        // 펼친 드롭다운을 닫는다. target: 드롭다운을 여는 버튼 (선택자 / 요소). 예) siemens.dropdown.close('#msTitle');
        close: function (target) {
            const button = siemens.converter.toElement(target);
            bootstrap.Dropdown.getOrCreateInstance(button).hide();
        }
    };

    // ===========================================================================
    // siemens.excel  (gb-siemens siemens.excel.download)
    // ===========================================================================
    siemens.excel = {
        // 엑셀 다운로드. 서버가 만든 파일을 GET 으로 받아 브라우저 저장으로 넘긴다 (컨트롤러: excelHelper.export).
        // 파일이 다 내려올 때까지 로딩바가 뜨고, 서버 오류는 다른 호출과 같은 공통 알림으로 보여 준다. 성공 메시지는 없다.
        // form: 조회 조건 폼(선택자 / 요소). 목록과 같은 조건으로 받는다.
        // Promise<void>: 저장 창으로 넘긴 뒤 resolve. 예) await siemens.excel.download('/admin/hr-table/excel', '#search-form');
        download: async function (url, form) {
            const params = siemens.form.toObject(form);
            const file = await fetch({ url, data: params, dataType: 'blob', timeout: siemens.config.downloadTimeout });

            const href = URL.createObjectURL(file.blob);
            const link = document.createElement('a');
            link.href = href;
            link.download = file.fileName || 'download.xlsx';
            document.body.appendChild(link);
            link.click();
            link.remove();

            // URL.revokeObjectURL(url)은 URL.createObjectURL()로 만든 blob: URL을 해제하는 브라우저 API
            setTimeout(() => URL.revokeObjectURL(href), 10000);
        }
    };

    // ===========================================================================
    // siemens.form
    // ===========================================================================
    siemens.form = {
        // 폼 데이터를 객체로 변환
        toObject: function (form) {
            const object = {};

            const formData = new FormData(siemens.converter.toElement(form));
            // 배열이면 배열 처리. 아니면 일반 처리
            formData.forEach((val, key) => {
                object[key] = key in object ? [].concat(object[key], val) : val;
            });
            return object;
        },

        // 브라우저 기본 검사(required, pattern 등). 틀린 항목을 빨갛게 표시하고 통과 여부를 돌려준다.
        // 예) if (!siemens.form.validate(form)) return;
        validate: function (form) {
            const element = siemens.converter.toElement(form);
            element.classList.add('was-validated');

            // checkValidity() 브라우저 내장함수
            // 1. validate가 폼에 was-validated 클래스를 붙입니다. 그러면 Bootstrap이 틀린 칸을 빨갛게 표시하고 invalid-feedback 문구("차량번호를 입력하세요.")를 보여 줍니다.
            // 2. checkValidity()가 통과 여부를 돌려줍니다.
            // disabled 는 검사하지 않습니다.
            return element.checkValidity();
        },

        // 입력 항목을 켜고 끈다. 끄는 항목은 값도 비운다(체크박스/라디오는 선택 해제).
        // fields: 요소 하나 또는 목록(NodeList, form.elements.이름).
        // 예) siemens.form.enable(form.elements.region, team === 'CSE')
        enable: function (fields, on) {
            const list = fields instanceof Element ? [fields] : Array.from(fields || []);

            list.forEach(field => {
                field.disabled = !on;
                if (on) return;

                if (field.type === 'checkbox' || field.type === 'radio') field.checked = false;
                else field.value = '';
            });
        },

        // 목록 필터 비교: names 의 입력값이 모두 "비어 있거나 row 의 같은 이름 값과 같으면" true.
        // 예) table.bindFilter(form, r => siemens.form.matches(form, r, ['team', 'region']))
        matches: function (form, row, names) {
            const elements = siemens.converter.toElement(form).elements;
            return names.every(name => !elements[name].value || String(siemens.util.nvl(row[name], '')) === elements[name].value);
        },

        // 입력란에서 Enter 를 누르면 fn 실행 (폼 전송은 막음). 예) siemens.form.onEnter('#searchNum', search)
        onEnter: function (input, fn) {
            siemens.converter.toElement(input).addEventListener('keydown', event => {
                if (event.key !== 'Enter') return;
                event.preventDefault();
                fn(event);
            });
        }
    };

    // ===========================================================================
    // siemens.dateNav  (◀ 2026년 4월 17일 ▶)
    // ===========================================================================
    siemens.dateNav = function (root, { format, onChange } = {}) {
        const box = siemens.converter.toElement(root);
        const input = box.querySelector('input');
        const text = box.querySelector('label span');
        const month = input.getAttribute('type') === 'month';
        const pattern = month ? 'yyyy-MM' : 'yyyy-MM-dd';

        const label = format || (date => date.getFullYear() + '년 ' + (date.getMonth() + 1) + '월' + (month ? '' : ' ' + date.getDate() + '일'));

        function set(value) {
            const date = value instanceof Date ? value : siemens.util.parseDate(value);
            if (!date) return;

            input.value = siemens.util.formatDate(date, pattern);
            if (text) text.textContent = label(date, input.value);
            if (onChange) onChange(input.value, date);
        }

        box.addEventListener('click', event => {
            const button = event.target.closest('[data-nav]');
            if (button) {
                // ◀ ▶: 하루(월 입력이면 한 달) 앞뒤로 옮긴다
                const step = button.dataset.nav === 'prev' ? -1 : 1;
                const date = siemens.util.parseDate(input.value) || new Date();
                if (month) date.setMonth(date.getMonth() + step, 1);
                else date.setDate(date.getDate() + step);
                set(date);

            } else if (event.target.closest('label') && input.showPicker) {
                event.preventDefault();

                try {
                    input.showPicker();
                } catch (error) {
                    // 달력을 열 수 없는 환경은 무시
                }
            }
        });

        input.addEventListener('change', () => { if (input.value) set(input.value); });
        // set(값 | Date): 날짜를 바꾸고 onChange 를 부른다. 예) nav.set(new Date())
        return { set };
    };

    // ===========================================================================
    // siemens.util
    // ===========================================================================
    siemens.util = {
        // null / undefined 인지 (0, 빈 문자열, false 는 값이 있는 것으로 본다). 예) if (siemens.util.isEmpty(row.count)) return;
        isEmpty: function (value) {
            return value === null || value === undefined;
        },

        // 값이 비어 있으면 대체값, 아니면 값 그대로 (gb-siemens 의 nvl).
        // 빈 값: null, undefined, 빈 문자열(''), 빈 배열([]). 0 과 false 는 값으로 본다.
        // 예) siemens.util.nvl(row.remark, '-')  →  remark 가 null 이거나 '' 이면 '-'
        nvl: function (value, replacement) {
            const empty = siemens.util.isEmpty(value) || value === '' || (Array.isArray(value) && value.length === 0);
            return empty ? replacement : value;
        },

        // Date → 문자열. pattern: yyyy MM dd HH mm.  예) siemens.util.formatDate(new Date(), 'yyyy-MM-dd')
        formatDate: function (date, pattern) {
            return pattern
                .replace('yyyy', date.getFullYear())
                .replace('MM', siemens.util.pad(date.getMonth() + 1, 2))
                .replace('dd', siemens.util.pad(date.getDate(), 2))
                .replace('HH', siemens.util.pad(date.getHours(), 2))
                .replace('mm', siemens.util.pad(date.getMinutes(), 2));
        },

        // 오늘 날짜 문자열. 예) siemens.util.today('yyyy-MM-dd')
        today: function (pattern) {
            return siemens.util.formatDate(new Date(), pattern);
        },

        // 'yyyy-MM-dd' | 'yyyyMMdd' | 'yyyy-MM' → Date (그 날 0시, 월만 주면 1일). 형식이 다르면 null
        parseDate: function (value) {
            const match = /^(\d{4})-?(\d{2})(?:-?(\d{2}))?$/.exec(String(siemens.util.nvl(value, '')).trim());
            if (!match) return null;

            const date = new Date(Number(match[1]), Number(match[2]) - 1, Number(match[3] || 1));
            return isNaN(date) ? null : date;
        },

        // HHmm → HH:mm (없으면 빈 문자열). 예) siemens.util.formatTime('0930') → '09:30'
        formatTime: function (value) {
            if (!value) return '';
            return value.substring(0, 2) + ':' + value.substring(2);
        },

        // 날짜(yyyy-MM-dd) + 시간(HHmm) → 달력 일정 시각. 시간이 없으면 시작은 0시, 종료(isEnd)는 그날 끝
        // 예) siemens.util.toDateTime('2026-12-31', '0930') → '2026-12-31T09:30'
        toDateTime: function (date, time, isEnd) {
            const emptyTime = isEnd ? '23:59' : '00:00';
            return date + 'T' + (siemens.util.formatTime(time) || emptyTime);
        },

        // 요일(Date.getDay(), 0: 일 ~ 6: 토) → 주말 표시 클래스. 평일은 빈 문자열 (색은 화면 CSS 가 정한다)
        // 예) siemens.util.weekendClass(date.getDay())
        weekendClass: function (day) {
            if (day === 0) return 'siemens-sun';
            if (day === 6) return 'siemens-sat';
            return '';
        },

        // 숫자 3자리 콤마. 예) 1234567.8 → '1,234,567.8'
        comma: function (value) {
            const parts = String(siemens.util.nvl(value, '')).replace(/,/g, '').split('.');
            parts[0] = parts[0].replace(/\B(?=(\d{3})+(?!\d))/g, ',');
            return parts.join('.');
        },

        // HTML 이스케이프. innerHTML 로 서버 데이터를 넣을 때 사용
        escapeHtml: function (value) {
            const str = String(siemens.util.nvl(value, ''))
              .replace(/&/g, '&amp;')
              .replace(/</g, '&lt;')
              .replace(/>/g, '&gt;')
              .replace(/"/g, '&quot;')
              .replace(/'/g, '&#39;');

            return str;
        },

        // option 태그 HTML. 값은 이스케이프한다. selected 와 같은 값이 선택되고, blank 가 true 면 맨 앞에 빈 항목 (글자를 주면 그 글자의 빈 항목).
        // 예) select.innerHTML = siemens.util.options(['PM', 'TS'], row.type, true)
        options: function (list, selected, blank) {
            const selectedValue = String(siemens.util.nvl(selected, ''));
            let html = '';

            // 맨 앞의 빈 항목. blank 가 true 면 글자 없이, 글자면 그 글자를 보여 준다
            if (blank) {
                const blankLabel = blank === true ? '' : siemens.util.escapeHtml(blank);
                html += `<option value="">${blankLabel}</option>`;
            }

            // 목록의 값마다 option 하나. selected 와 같은 값에 selected 를 붙인다 (숫자와 글자도 같게 보도록 글자로 바꿔 비교)
            (list || []).forEach(value => {
                const isSelected = String(siemens.util.nvl(value, '')) === selectedValue;
                const selectedAttribute = isSelected ? ' selected' : '';

                html += `<option${selectedAttribute}>${siemens.util.escapeHtml(value)}</option>`;
            });
            return html;
        },

        // 연속 호출을 wait(ms) 뒤 한 번만 실행 (검색어 입력, resize 등)
        debounce: function (fn, wait = 200) {
            let timer;
            return function (...args) {
                clearTimeout(timer);
                timer = setTimeout(() => fn.apply(this, args), wait);
            };
        },

        // 숫자 앞을 0 으로 채워 size 자리로. 예) siemens.util.pad(5, 2)  →  '05'
        pad: function (number, size) {
            return String(number).padStart(size, '0');
        }
    };
})();
