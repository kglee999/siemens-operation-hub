// DataTables 공통 (jQuery 없음). 목록 표의 프로젝트 표준.
// include/head.jsp(CSS) 와 include/scripts.jsp(JS) 가 모든 화면에 로드하므로 화면에서는 따로 넣지 않는다.
// 모양은 style.css 의 #DATATABLES / #TABLE FILTER 영역 (jambo_table 과 같은 모양).
//
// 사용: 각 화면 JSP 에는 빈 표만 두고, script 에서 siemens.dataTable(표, 옵션) 을 호출한다. DataTables API 객체를 돌려준다.
//      <table class="table table-striped jambo_table" id="tableList"></table>
//
//      const table = siemens.dataTable('#tableList', {
//          url: '/adm/user/list',            // 비동기 조회 주소. JSON 배열 (또는 { data: [...] })
//          form: '#searchForm',              // 조회 조건 폼. 폼 값이 조건으로 가고, 검색(submit)하면 다시 조회한다
//          columns: [                        // 열: [데이터 키, 제목] 또는 [데이터 키, 제목, { 추가 옵션 }]
//              ['pernr', '사번'],
//              ['name', '이름'],
//              ['email', 'Email', { className: 'a-left' }],
//              ['status', '상태', { select: ['On', 'Hold'] }]
//          ]
//      });
//      table.reload();                       // 다시 조회 (저장 후 등). Promise
//
// 화면에서 선언하는 것은 주소, 조회 조건, 열뿐이다. 나머지(한글 문구, 페이징, 모양, 이스케이프, 입력 값 반영)는 여기서 처리한다.
// 열 제목(thead)과 내용(tbody)은 JSP 에 쓰지 않는다. 합계 줄(tfoot)만 JSP 에 둔다.
//
// 표 옵션 (필요한 것만)
//   url, params      조회 주소와 조건(객체 또는 함수). form 을 주면 params 는 생략한다
//   form             조회 조건 폼(선택자). submit 하면 화면을 다시 열지 않고 목록만 다시 조회한다
//   columns          아래 "열" 참고
//   serverPaging     true 면 서버 페이징: 페이지를 옮길 때마다 조건에 offset / limit 을 붙여 한 페이지만 조회한다.
//                    서버는 ListResponse({ list, totalCount })를 JsonResponse 의 data 로 돌려준다.
//                    전체 목록이 화면에 없으므로 bindFilter / 열 필터(filter)처럼 화면에서 거르는 기능은 쓸 수 없다
//   count            건수를 표시할 요소(선택자). 검색/필터가 적용된 건수 (서버 페이징이면 전체 건수)
//   scroll           세로 스크롤 높이(px 숫자 또는 '60vh'). 주면 페이징 없이 스크롤 목록이 된다 (가로 스크롤 포함)
//   empty            목록이 없을 때 문구 (기본 '데이터가 없습니다.')
//   filter           true 면 모든 열에 열 필터(▼). 열마다 켜고 끌 때는 열 옵션 filter
//   header           두 줄 이상의 열 제목 [[{ title, colspan, rowspan, className }], ...]. columns 는 맨 아랫줄 순서
//   onLoad(rows, table)               조회가 끝날 때마다 (목록 밖의 화면을 함께 갱신할 때)
//   onEdit(rowData, key, value, row)  셀 안의 입력 값이 바뀐 뒤. 행 데이터에는 이미 반영돼 있다. false 를 돌려주면 그 줄을 다시 그리지 않는다
//   onRowClick(rowData, event)        행을 눌렀을 때 (링크, 버튼, 입력 칸을 누른 것은 제외)
//   그 밖의 DataTables 옵션은 그대로 넘어간다 (paging: false, ordering: true, createdRow ...)
//
// 열: ['key', '제목', { ... }] 또는 DataTables 열 객체 { data, title, ... }. 제목은 HTML 이다(<br> 가능).
//   className        셀 클래스 (td.a-left 왼쪽 정렬 등)
//   number: true     천 단위 쉼표
//   ellipsis: true   긴 글자 말줄임 + 마우스를 올리면 전체 표시 (말줄임 CSS 클래스는 className 으로)
//   select: [목록]   셀 안의 선택 상자.  blank: true | '선택' (맨 앞 빈 항목)
//   input: true      셀 안의 입력 칸.    input: { readonly, placeholder, title }
//   inputClass       select / input 에 붙일 클래스,  disabled: true | function (rowData) → boolean
//   filter           열 필터(▼) 켜기 / 끄기
//   render           직접 그릴 때 function (value, type, rowData) → HTML. 값은 siemens.util.escapeHtml 로 감싼다
//   render 가 없는 열의 값은 자동으로 HTML 이스케이프된다.
//   select / input 은 바뀐 값을 행 데이터(rowData[key])에 자동으로 넣는다. 화면은 onEdit 에서 저장만 하면 된다.
//
// 추가 함수
//   table.reload()                             다시 조회. Promise<table>
//   table.bindFilter(form, test, { reset })    조회한 목록을 화면에서 거를 때. test(rowData, form.elements) 가 true 인 행만 보인다
//   table.clearColumnFilters()                 열 필터 해제
//   그 밖의 조건은 DataTables 고정 검색: table.search.fixed('이름', (s, rowData) => true/false);  table.draw();
//
// 조회 조건에 따라 열이 바뀌는 화면은 같은 표에 siemens.dataTable 을 다시 호출한다 (이전 것은 자동으로 정리된다).
// 서버 조회 없이 스크립트 배열을 넣을 때만 url 대신 data: rows 를 쓴다.
//
// 본문(tbody)에 병합 셀(rowspan/colspan)이 있는 표에는 DataTables 를 쓸 수 없다(일반 표로 둔다). 합계 줄은 tfoot 에 둔다.
(function () {
    'use strict';
    if (!window.DataTable) return;

    // ===========================================================================
    // 기본값
    // ===========================================================================
    DataTable.util.object.assignDeep(DataTable.defaults, {
        pageLength: 100,        // 한 페이지 건수: CS Webtool 의 siemens.admin.pageSize 와 같은 값
        autoWidth: false,
        ordering: false,        // 열 제목 정렬은 쓰지 않는다 (서버가 준 순서 그대로)
        // 위쪽(건수 선택, 건수 정보, 검색창)은 표시하지 않고, 아래 가운데에 페이징만 둔다
        layout: {
            topStart: null,
            topEnd: null,
            bottomStart: null,
            bottomEnd: null,
            bottom: 'paging'
        },
        language: {
            zeroRecords: '검색 결과가 없습니다.',
            emptyTable: '데이터가 없습니다.',
            loadingRecords: '불러오는 중...',
            paginate: { first: '«', previous: '‹', next: '›', last: '»' }
        }
    });
    // 서버(데이터)가 준 순서 그대로 (빈 배열은 assignDeep 으로 덮어써지지 않아 직접 지정)
    DataTable.defaults.order = [];

    // ===========================================================================
    // 열 필터 (표 옵션 filter / 열 옵션 filter)
    // ===========================================================================
    const EMPTY = '(빈 값)';
    const str = v => (v === null || v === undefined ? '' : String(v));

    function checkItem(id, label, value, checked) {
        const div = document.createElement('div');
        div.className = 'form-check';
        const input = document.createElement('input');
        input.type = 'checkbox';
        input.className = 'form-check-input';
        input.id = id;
        input.checked = checked;
        if (value === null) input.dataset.all = ''; else input.value = value;
        const lab = document.createElement('label');
        lab.className = 'form-check-label';
        lab.htmlFor = id;
        lab.textContent = label;
        div.append(input, lab);
        return div;
    }

    function attachColumnFilters(dt, filterCols) {
        let selected = {};   // 열 번호 → 허용 값 Set (없으면 전체)

        dt.search.fixed('siemensColumnFilter', (searchStr, rowData, rowIdx) =>
            Object.keys(selected).every(col => selected[col].has(str(dt.cell(rowIdx, Number(col)).data()))));

        function apply() {
            dt.columns().every(function () {
                const btn = this.header().querySelector('.th-filter-btn');
                if (btn) btn.classList.toggle('active', this.index() in selected);
            });
            dt.draw();
        }

        // 값 목록(체크박스) + 초기화/확인 버튼. 열 때마다 현재 데이터로 다시 만든다
        function buildMenu(menu, col, dropdown) {
            const values = Array.from(new Set(dt.column(col).data().toArray().map(str)))
                .sort((a, b) => a.localeCompare(b, 'ko', { numeric: true }));
            const current = selected[col];

            const list = document.createElement('div');
            list.className = 'th-filter-list';
            list.append(checkItem('thf-' + col + '-all', '(전체 선택)', null, !current));
            values.forEach((v, i) => list.append(checkItem('thf-' + col + '-' + i, v === '' ? EMPTY : v, v, !current || current.has(v))));

            const foot = document.createElement('div');
            foot.className = 'th-filter-foot';
            foot.innerHTML = '<button type="button" class="btn btn-default btn-sm" data-act="reset">초기화</button>' +
                '<button type="button" class="btn btn-success btn-sm" data-act="ok">확인</button>';
            menu.replaceChildren(list, foot);

            const all = list.querySelector('[data-all]');
            const boxes = Array.from(list.querySelectorAll('input:not([data-all])'));
            list.addEventListener('change', e => {
                if (e.target === all) boxes.forEach(b => { b.checked = all.checked; });
                else all.checked = boxes.every(b => b.checked);
            });
            foot.addEventListener('click', e => {
                const act = e.target.dataset.act;
                if (!act) return;
                const checked = boxes.filter(b => b.checked);
                if (act === 'reset' || checked.length === boxes.length) delete selected[col];
                else selected[col] = new Set(checked.map(b => b.value));
                dropdown.hide();
                apply();
            });
        }

        dt.columns().every(function () {
            const th = this.header();
            const col = this.index();
            if (filterCols.indexOf(col) < 0) return;

            const wrap = document.createElement('span');
            wrap.className = 'dropdown th-filter';
            const btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'th-filter-btn';
            btn.setAttribute('aria-expanded', 'false');
            btn.setAttribute('aria-label', th.textContent.trim() + ' 필터');
            btn.innerHTML = '<i class="bi bi-caret-down-fill"></i>';
            const menu = document.createElement('div');
            menu.className = 'dropdown-menu th-filter-menu';
            wrap.append(btn, menu);
            (th.querySelector('.dt-column-title') || th).append(wrap);

            // 스크롤 영역(overflow) 밖으로도 메뉴가 보이도록 fixed 배치
            const dropdown = new bootstrap.Dropdown(btn, { autoClose: 'outside', popperConfig: { strategy: 'fixed' } });
            btn.addEventListener('show.bs.dropdown', () => buildMenu(menu, col, dropdown));
            // 제목을 누르면 정렬되므로, 필터 버튼·메뉴의 클릭/키 입력은 제목으로 올라가지 않게 막고 직접 연다
            btn.addEventListener('click', e => { e.stopPropagation(); dropdown.toggle(); });
            btn.addEventListener('keydown', e => e.stopPropagation());
            ['click', 'keydown', 'keypress', 'mousedown'].forEach(type => menu.addEventListener(type, e => e.stopPropagation()));
        });

        dt.clearColumnFilters = function () {
            selected = {};
            apply();
            return dt;
        };
    }

    // ===========================================================================
    // siemens.dataTable
    // ===========================================================================
    const siemens = window.siemens = window.siemens || {};

    const $el = target => (typeof target === 'string' ? document.querySelector(target) : target);
    const esc = v => siemens.util.escapeHtml(v);

    // 묶음 제목: rows = [[{ title, colspan, rowspan, className }], ...] 으로 thead 를 만든다 (title 은 HTML)
    function buildHeader(table, rows) {
        const thead = document.createElement('thead');
        rows.forEach(cells => {
            const tr = document.createElement('tr');
            cells.forEach(c => {
                const th = document.createElement('th');
                th.innerHTML = c.title || '';
                if (c.colspan) th.colSpan = c.colspan;
                if (c.rowspan) th.rowSpan = c.rowspan;
                if (c.className) th.className = c.className;
                tr.append(th);
            });
            thead.append(tr);
        });
        table.prepend(thead);
    }

    // ===========================================================================
    // 셀 렌더 (HTML 을 만들므로 값은 이스케이프한다). 보통은 열 옵션(number / ellipsis / select / input)으로 쓰고,
    // render 함수를 직접 만들 때만 siemens.dataTable.render 로 부른다.
    // ===========================================================================
    const attrs = (o, row) =>
        (o.field ? ' data-field="' + esc(o.field) + '"' : '') +
        (o.label ? ' aria-label="' + esc(o.label) + '"' : '') +
        ((typeof o.disabled === 'function' ? o.disabled(row) : o.disabled) ? ' disabled' : '');
    const cls = (base, o) => base + (o.className ? ' ' + esc(o.className) : '');

    const render = {
        // 긴 글자를 줄이고 마우스를 올리면 전체를 보여 준다 (title)
        ellipsis: function () {
            return v => '<span title="' + esc(v) + '">' + esc(v) + '</span>';
        },

        // 숫자에 천 단위 쉼표. 값이 없으면 빈칸
        number: function () {
            return v => (v === null || v === undefined || v === '' ? '' : esc(siemens.util.comma(v)));
        },

        // 셀 안의 선택 상자. 현재 값은 data-state 에도 넣어 CSS 로 색을 줄 수 있다.
        // options: { label(aria-label), field(바꿀 행 데이터의 키), className, disabled(true | function (row)), blank(true | '선택') }
        select: function (list, o = {}) {
            return (v, type, row) =>
                '<select class="' + cls('form-select form-select-sm', o) + '" data-state="' + esc(v) + '"' + attrs(o, row) + '>' +
                siemens.util.options(list, v, { blank: o.blank }) + '</select>';
        },

        // 셀 안의 입력 칸. options: select 와 같은 공통 옵션 + readonly, placeholder, title
        input: function (o = {}) {
            return (v, type, row) =>
                '<input type="text" class="' + cls('form-control form-control-sm', o) + '" value="' + esc(v) + '"' + attrs(o, row) +
                (o.readonly ? ' readonly' : '') + (o.placeholder ? ' placeholder="' + esc(o.placeholder) + '"' : '') +
                (o.title ? ' title="' + esc(o.title) + '"' : '') + '>';
        }
    };

    // 열 선언 → DataTables 열. ['key', '제목', { 추가 옵션 }] 또는 객체. 공통 추가 옵션은 DataTables 에 넘기지 않는다
    const COLUMN_EXTRA = ['filter', 'select', 'input', 'number', 'ellipsis', 'blank', 'disabled', 'inputClass'];
    const plain = html => str(html).replace(/<[^>]+>/g, ' ').trim();

    function toColumn(c, tableFilter) {
        const d = Array.isArray(c) ? Object.assign({ data: c[0], title: c[1] }, c[2]) : Object.assign({}, c);
        const filter = d.filter === undefined ? !!tableFilter : !!d.filter;
        if (!d.render) {
            const io = Object.assign({}, typeof d.input === 'object' ? d.input : null, {
                field: typeof d.data === 'string' ? d.data : '', label: plain(d.title),
                className: d.inputClass, disabled: d.disabled, blank: d.blank
            });
            if (d.select) d.render = render.select(d.select, io);
            else if (d.input) d.render = render.input(io);
            else if (d.number) d.render = render.number();
            else if (d.ellipsis) d.render = render.ellipsis();
        }
        COLUMN_EXTRA.forEach(k => delete d[k]);
        return { column: d, filter };
    }

    // 표의 공통 추가 옵션 (DataTables 에 넘기지 않는다)
    const TABLE_EXTRA = ['url', 'params', 'form', 'serverPaging', 'count', 'scroll', 'empty', 'filter', 'header', 'onLoad', 'onEdit', 'onRowClick'];

    // DataTables 를 만든다. el 은 표(요소 또는 선택자), options 는 파일 머리말의 표 옵션 + DataTables 옵션. DataTables API 객체 반환.
    siemens.dataTable = function (el, options = {}) {
        const target = $el(el);
        const x = options;   // 추가 옵션은 x 에서 읽는다
        const o = Object.assign({}, options);
        TABLE_EXTRA.forEach(k => delete o[k]);
        const countBox = $el(x.count);
        const searchForm = $el(x.form);

        // 같은 표에 다시 호출하면(열이 바뀌는 화면) 이전 것을 정리하고 새로 만든다
        if (DataTable.isDataTable(target)) {
            new DataTable(target).destroy();
            Array.from(target.querySelectorAll(':scope > thead, :scope > tbody')).forEach(n => n.remove());
        }
        if (x.header) buildHeader(target, x.header);

        // 스크롤 목록: 페이징 없이 세로(높이 고정) / 가로 스크롤
        if (x.scroll) {
            Object.assign(o, Object.assign({
                paging: false, info: false, scrollCollapse: true, scrollX: true,
                scrollY: typeof x.scroll === 'number' ? x.scroll + 'px' : x.scroll,
                layout: { topStart: null, topEnd: null, bottom: null }
            }, o));
        }
        if (x.empty) o.language = Object.assign({ emptyTable: x.empty, zeroRecords: x.empty }, o.language);

        const filterCols = [];
        if (o.columns) {
            o.columns = o.columns.map((c, i) => {
                const t = toColumn(c, x.filter);
                if (t.filter) filterCols.push(i);
                return t.column;
            });
        }

        let dt;
        if (x.url) {
            const params = x.params || (searchForm ? () => siemens.form.toObject(searchForm) : null);
            if (x.serverPaging) o.serverSide = true;
            o.ajax = async function (request, callback) {
                const query = Object.assign({}, typeof params === 'function' ? params() : params);
                // 서버 페이징: DataTables 가 알려 주는 시작 위치 / 건수를 조건에 붙인다
                if (x.serverPaging) Object.assign(query, { offset: request.start, limit: request.length });

                let body = null;
                try {
                    const res = await siemens.fetch.get(x.url, query);
                    body = res && !Array.isArray(res) && res.data !== undefined ? res.data : res;
                } catch (e) {
                    // 오류는 siemens.fetch 가 이미 알렸다. 표는 빈 목록으로 그린다
                }
                // 응답: 배열, { data: [...] }, 서버 페이징이면 { data: { list, totalCount } }
                const rows = Array.isArray(body) ? body : (body && body.list) || [];
                const total = body && typeof body.totalCount === 'number' ? body.totalCount : rows.length;
                callback(x.serverPaging ? { draw: request.draw, recordsTotal: total, recordsFiltered: total, data: rows } : { data: rows });
                if (x.onLoad) x.onLoad(rows, dt);
            };
        }
        // 스크립트 데이터의 셀 값은 기본으로 이스케이프 (JSP 가 그린 표는 <c:out> 으로 이미 처리됨)
        if (o.data || o.ajax) {
            o.columnDefs = [{ targets: '_all', render: DataTable.render.text() }].concat(o.columnDefs || []);
        }
        dt = new DataTable(target, o);

        // 다시 조회 (url 이 없으면 다시 그리기). Promise<dt>: 다시 그린 뒤 resolve. 예) await table.reload();
        // DataTables 의 ajax.reload 는 콜백만 받으므로, 콜백을 await 할 수 있게 Promise 로 감싼다
        dt.reload = async function () {
            if (!x.url) return dt.draw();
            await new Promise(resolve => dt.ajax.reload(resolve));
            return dt;
        };
        dt.clearColumnFilters = function () { dt.draw(); return dt; };
        if (filterCols.length > 0) attachColumnFilters(dt, filterCols);

        // 조회 조건 폼: 검색(submit)하면 목록만 다시 조회
        if (searchForm) searchForm.addEventListener('submit', e => { e.preventDefault(); dt.reload(); });

        // 셀 안의 입력 칸(data-field): 바뀐 값을 행 데이터에 넣는다. 선택 상자는 다른 칸의 사용 여부가 바뀔 수 있어 그 줄을 다시 그린다
        const body = dt.table().body();
        body.addEventListener('change', e => {
            const field = e.target.dataset ? e.target.dataset.field : '';
            const row = field ? dt.row(e.target.closest('tr')) : null;
            const rowData = row && row.data();
            if (!rowData) return;
            rowData[field] = e.target.value;
            const redraw = !x.onEdit || x.onEdit(rowData, field, e.target.value, row) !== false;
            if (redraw && e.target.tagName === 'SELECT') row.invalidate().draw(false);
        });
        if (x.onRowClick) {
            body.addEventListener('click', e => {
                if (e.target.closest('a, button, input, select, textarea, label')) return;
                const rowData = dt.row(e.target.closest('tr')).data();
                if (rowData) x.onRowClick(rowData, e);
            });
        }

        // 조회한 목록을 화면에서 거른다 (검색 폼 → 목록 필터). 폼 값이 바뀌면 다시 그린다.
        // test(rowData, form.elements) 가 true 인 행만 보인다.  reset: 누르면 폼과 열 필터를 초기화할 버튼(선택자)
        // 예) table.bindFilter('#searchForm', r => siemens.form.matches('#searchForm', r, ['team', 'region']), { reset: '#btnReset' });
        dt.bindFilter = function (form, test, { reset } = {}) {
            const f = $el(form);
            const draw = () => dt.draw();
            dt.search.fixed('siemensFormFilter', (searchStr, rowData) => test(rowData, f.elements));
            f.addEventListener('change', draw);
            f.addEventListener('input', siemens.util.debounce(draw));
            const btn = $el(reset);
            if (btn) btn.addEventListener('click', () => { f.reset(); dt.clearColumnFilters(); });
            return dt;
        };

        if (countBox) {
            const update = () => { countBox.textContent = x.serverPaging ? dt.page.info().recordsDisplay : dt.rows({ search: 'applied' }).count(); };
            dt.on('draw', update);
            update();
        }
        return dt;
    };

    siemens.dataTable.render = render;
})();
