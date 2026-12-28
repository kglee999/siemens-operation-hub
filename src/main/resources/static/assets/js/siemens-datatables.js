// DataTables 공통 (jQuery 없음). 목록 표의 프로젝트 표준.
// include/head.jsp 가 DataTables 와 이 파일을 모든 화면에 불러오므로 화면에서는 따로 넣지 않는다.
(function () {
    'use strict';

    const siemens = window.siemens = window.siemens || {};
    const escapeHtml = value => siemens.util.escapeHtml(value);

    // ===========================================================================
    // 기본값 (모든 표에 적용)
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
            paginate: { first: '«', previous: '‹', next: '›', last: '»' },
            // 열 필터(ColumnControl 확장)의 한글 문구
            columnControl: {
                dropdown: '필터',
                searchList: '값 선택',
                searchClear: '필터 해제',
                buttons: { searchClear: '필터 해제' },
                list: { all: '전체 선택', none: '전체 해제', empty: '(없음)', search: '검색...' }
            }
        }
    });
    // 서버(데이터)가 준 순서 그대로 (빈 배열은 assignDeep 으로 덮어써지지 않아 직접 지정)
    DataTable.defaults.order = [];

    // 열 필터 (표 옵션 filter / 열 옵션 filter): DataTables 공식 확장 ColumnControl 의 값 목록(searchList).
    // 열 제목의 버튼을 누르면 그 열의 값 목록에서 골라 거른다 (엑셀 필터처럼). 파일은 include/head.jsp 가 불러온다
    // orthogonal: 'filter' → 값 목록은 화면 HTML(셀 안 select 등)이 아니라 값 그대로 만든다
    const COLUMN_FILTER = [[{ extend: 'searchList', orthogonal: 'filter' }]];

    // ===========================================================================
    // 화면 크기 변경: 표를 감싼 영역의 너비가 바뀌면 열 너비를 다시 맞춘다.
    // autoWidth: false 라 DataTables 가 스스로 맞추지 않고, 스크롤 목록(scroll)은 제목 줄이 별도 표라 본문과 어긋난다.
    // 창 크기뿐 아니라 사이드바 접기 등으로 영역 너비만 바뀌어도 맞춘다 (ResizeObserver, 한 프레임에 한 번).
    // 스크롤 목록은 본문 영역을 본다: 행이 늘어 세로 스크롤바가 생기면 바깥 너비는 그대로이고 안쪽만 좁아진다
    // ===========================================================================
    function watchResize(table) {
        const container = table.table().container().querySelector('.dt-scroll-body') || table.table().container();
        let width = container.clientWidth;
        let frame = 0;
        const observer = new ResizeObserver(() => {
            if (frame || container.clientWidth === width) return;
            frame = requestAnimationFrame(() => {
                frame = 0;
                width = container.clientWidth;
                if (width === 0) return;   // 숨겨진 표(탭, 모달 안)는 보일 때 맞춘다
                // DataTables 는 스크롤 목록의 열마다 잰 너비를 min-width 로 남겨 두어, 지우지 않으면 좁아질 때 줄어들지 않는다
                // (열 옵션 width 로 정한 너비는 adjust 가 다시 넣는다)
                table.table().node().querySelectorAll(':scope > colgroup > col').forEach(col => {
                    col.style.width = '';
                    col.style.minWidth = '';
                });
                table.columns.adjust();
            });
        });
        observer.observe(container);
        table.on('destroy', () => {
            observer.disconnect();
            cancelAnimationFrame(frame);
        });
    }

    // ===========================================================================
    // 여러 줄 열 제목 (표 옵션 header): rows = [[{ title, colspan, rowspan }], ...] 로 thead 를 만든다 (title 은 HTML)
    // ===========================================================================
    function buildHeader(tableElement, rows) {
        const thead = document.createElement('thead');
        rows.forEach(cells => {
            const tr = document.createElement('tr');
            cells.forEach(cell => {
                const th = document.createElement('th');
                th.innerHTML = cell.title || '';
                if (cell.colspan) th.colSpan = cell.colspan;
                if (cell.rowspan) th.rowSpan = cell.rowspan;
                tr.append(th);
            });
            thead.append(tr);
        });
        tableElement.prepend(thead);
    }

    // ===========================================================================
    // 셀 그리기 (HTML 을 만들므로 값은 이스케이프한다). 보통은 열 옵션(number / ellipsis / select / input)으로 쓰고,
    // render 함수를 직접 만들 때만 siemens.dataTable.render 로 부른다.
    // 셀 안 입력 칸 옵션: { label(aria-label), field(바꿀 행 데이터의 키), className, disabled(function (rowData) → true 면 막음) }
    // ===========================================================================
    // 입력 칸의 공통 속성 (data-field, aria-label, disabled)
    function fieldAttributes(fieldOptions, rowData) {
        const field = fieldOptions.field ? ` data-field="${escapeHtml(fieldOptions.field)}"` : '';
        const label = fieldOptions.label ? ` aria-label="${escapeHtml(fieldOptions.label)}"` : '';
        const disabled = fieldOptions.disabled && fieldOptions.disabled(rowData) ? ' disabled' : '';
        return `${field}${label}${disabled}`;
    }

    // 기본 클래스 + 열 옵션 inputClass
    function fieldClass(baseClass, fieldOptions) {
        return baseClass + (fieldOptions.className ? ' ' + escapeHtml(fieldOptions.className) : '');
    }

    // 화면에 그릴 때(type === 'display')만 HTML 을 만들고, 검색 / 열 필터 / 정렬(type: filter, sort, type)에는 값 그대로 준다
    // (DataTables 의 orthogonal data. 열 필터의 값 목록에 HTML 이 나오지 않게 한다)
    const render = {
        // 긴 글자를 줄이고 마우스를 올리면 전체를 보여 준다 (title)
        ellipsis: function () {
            return (value, type) => (type !== 'display' ? value : `<span title="${escapeHtml(value)}">${escapeHtml(value)}</span>`);
        },

        // 숫자에 천 단위 쉼표. 값이 없으면 빈칸
        number: function () {
            return (value, type) => (type !== 'display' ? value
                : siemens.util.isEmpty(value) || value === '' ? '' : escapeHtml(siemens.util.comma(value)));
        },

        // 셀 안의 선택 상자. 현재 값은 data-state 에도 넣어 CSS 로 색을 줄 수 있다.
        // fieldOptions: 위의 공통 옵션 + blank(true | '선택')
        select: function (list, fieldOptions = {}) {
            return (value, type, rowData) => (type !== 'display' ? value
                : `<select class="${fieldClass('form-select form-select-sm', fieldOptions)}" data-state="${escapeHtml(value)}"${fieldAttributes(fieldOptions, rowData)}>
                       ${siemens.util.options(list, value, fieldOptions.blank)}
                   </select>`);
        },

        // 셀 안의 입력 칸. fieldOptions: 위의 공통 옵션 + readonly, title
        input: function (fieldOptions = {}) {
            const className = fieldClass('form-control form-control-sm', fieldOptions);
            const readonly = fieldOptions.readonly ? ' readonly' : '';
            const title = fieldOptions.title ? ` title="${escapeHtml(fieldOptions.title)}"` : '';

            return (value, type, rowData) => (type !== 'display' ? value
                : `<input type="text" class="${className}" value="${escapeHtml(value)}"${fieldAttributes(fieldOptions, rowData)}${readonly}${title}>`);
        }
    };

    // ===========================================================================
    // 열 선언 → DataTables 열
    // ===========================================================================
    // 이 파일만 쓰는 열 옵션 (DataTables 에는 넘기지 않는다)
    const OWN_COLUMN_OPTIONS = ['filter', 'select', 'input', 'number', 'ellipsis', 'blank', 'disabled', 'inputClass'];
    // HTML 제목 → 글자만 (aria-label 용)
    const stripTags = html => String(siemens.util.nvl(html, '')).replace(/<[^>]+>/g, ' ').trim();

    // ['key', '제목', { 추가 옵션 }] 또는 열 객체 → DataTables 열
    function toColumn(declaration) {
        const column = Array.isArray(declaration)
            ? Object.assign({ data: declaration[0], title: declaration[1] }, declaration[2])
            : Object.assign({}, declaration);

        // 열 옵션 filter: 이 열만 열 필터를 켜고(true) 끈다(false). 없으면 표 옵션 filter 를 따른다
        if (column.filter !== undefined) column.columnControl = column.filter ? COLUMN_FILTER : [];

        if (!column.render) {
            const fieldOptions = Object.assign({}, typeof column.input === 'object' ? column.input : null, {
                field: typeof column.data === 'string' ? column.data : '',
                label: stripTags(column.title),
                className: column.inputClass,
                disabled: column.disabled,
                blank: column.blank
            });

            if (column.select) column.render = render.select(column.select, fieldOptions);
            else if (column.input) column.render = render.input(fieldOptions);
            else if (column.number) column.render = render.number();
            else if (column.ellipsis) column.render = render.ellipsis();
        }
        // 검색 / 열 필터용 값(type: filter)도 이스케이프한다. DataTables 는 검색할 때, 열 필터는 값 목록을 만들 때 이 값을 innerHTML 로 넣는다
        if (typeof column.render === 'function') {
            const columnRender = column.render;
            column.render = (value, type, row, meta) => (type === 'filter'
                ? escapeHtml(columnRender(value, type, row, meta)) : columnRender(value, type, row, meta));
        }
        OWN_COLUMN_OPTIONS.forEach(key => delete column[key]);
        return column;
    }

    // ===========================================================================
    // siemens.dataTable
    // ===========================================================================
    // 이 파일만 쓰는 표 옵션 (DataTables 에는 넘기지 않는다)
    const OWN_TABLE_OPTIONS = ['url', 'params', 'form', 'serverPaging', 'count', 'scroll', 'empty', 'filter', 'header', 'onLoad', 'onEdit', 'onRowClick'];

    // DataTables 를 만든다. target 은 표(요소 또는 선택자), options 는 파일 머리말의 표 옵션 + DataTables 옵션. DataTables API 객체 반환.
    // options: 화면이 준 옵션 그대로 (이 파일의 옵션은 여기서 읽는다)
    // dataTableOptions: options 에서 이 파일의 옵션을 뺀 것 (DataTables 에 넘긴다)
    siemens.dataTable = function (target, options = {}) {
        const tableElement = siemens.converter.toElement(target);
        const dataTableOptions = Object.assign({}, options);
        OWN_TABLE_OPTIONS.forEach(key => delete dataTableOptions[key]);
        const countElement = siemens.converter.toElement(options.count);
        const searchForm = siemens.converter.toElement(options.form);

        // 같은 표에 다시 호출하면(열이 바뀌는 화면) 이전 것을 정리하고 새로 만든다
        if (DataTable.isDataTable(tableElement)) {
            new DataTable(tableElement).destroy();
            tableElement.querySelectorAll(':scope > thead, :scope > tbody').forEach(section => section.remove());
        }
        if (options.header) buildHeader(tableElement, options.header);

        // 스크롤 목록 (scroll: 높이 px): 페이징 없이 세로(높이 고정) / 가로 스크롤. 화면이 직접 준 DataTables 옵션이 우선한다
        if (options.scroll) {
            Object.assign(dataTableOptions, Object.assign({
                paging: false, info: false, scrollCollapse: true, scrollX: true,
                scrollY: options.scroll + 'px',
                layout: { topStart: null, topEnd: null, bottom: null }
            }, dataTableOptions));
        }
        if (options.empty) {
            dataTableOptions.language = Object.assign({ emptyTable: options.empty, zeroRecords: options.empty }, dataTableOptions.language);
        }

        // 표 옵션 filter: 모든 열에 열 필터 (열 옵션 filter 가 있는 열은 그 값을 따른다)
        if (options.filter) dataTableOptions.columnControl = COLUMN_FILTER;
        if (dataTableOptions.columns) dataTableOptions.columns = dataTableOptions.columns.map(toColumn);

        // 열 제목 줄을 th 로 미리 만든다. 없으면 열 필터(ColumnControl)가 DataTables 보다 먼저 td 로 만들어
        // jambo_table 의 thead th 모양(제목 배경색 등)이 빠진다
        if (dataTableOptions.columns && !tableElement.querySelector(':scope > thead')) {
            buildHeader(tableElement, [dataTableOptions.columns.map(column => ({ title: column.title }))]);
        }

        // 서버 조회 (url 필수): siemens.fetch.get 으로 목록을 받아 DataTables 에 넘긴다
        const params = options.params || (searchForm ? () => siemens.form.toObject(searchForm) : null);
        if (options.serverPaging) dataTableOptions.serverSide = true;

        dataTableOptions.ajax = async function (request, callback) {
            const query = Object.assign({}, typeof params === 'function' ? params() : params);
            // 서버 페이징: DataTables 가 알려 주는 시작 위치 / 건수를 조건에 붙인다
            if (options.serverPaging) Object.assign(query, { offset: request.start, limit: request.length });

            let data = null;
            try {
                const response = await siemens.fetch.get(options.url, query);
                // JsonResponse 면 그 안의 data, 아니면 응답 그대로 (샘플 화면의 JSON 배열)
                data = response && !Array.isArray(response) && response.data !== undefined ? response.data : response;
            } catch (error) {
                // 오류는 siemens.fetch 가 이미 알렸다. 표는 빈 목록으로 그린다
            }
            // data 의 모양: 배열, 또는 서버 페이징이면 { list, totalCount }
            const rows = Array.isArray(data) ? data : (data && data.list) || [];
            if (options.serverPaging) {
                const totalCount = data && typeof data.totalCount === 'number' ? data.totalCount : rows.length;
                callback({ draw: request.draw, recordsTotal: totalCount, recordsFiltered: totalCount, data: rows });
            } else {
                callback({ data: rows });
            }
            // data: 응답의 data 전체 (목록 외에 합계 등을 함께 줄 때). 조회에 실패하면 null
            if (options.onLoad) options.onLoad(rows, data);
        };

        // 셀 값은 기본으로 HTML 이스케이프 (render 가 있는 열은 render 가 이스케이프한다)
        dataTableOptions.columnDefs = [{ targets: '_all', render: DataTable.render.text() }].concat(dataTableOptions.columnDefs || []);
        const table = new DataTable(tableElement, dataTableOptions);
        watchResize(table);

        // 다시 조회. Promise<table>: 다시 그린 뒤 resolve. 예) await table.reload();
        // DataTables 의 ajax.reload 는 콜백만 받으므로, 콜백을 await 할 수 있게 Promise 로 감싼다
        table.reload = async function () {
            await new Promise(resolve => table.ajax.reload(resolve));
            return table;
        };

        // 열 필터(ColumnControl)에서 고른 값을 모두 풀고 다시 그린다
        table.clearColumnFilters = function () {
            table.columns().columnControl.searchClear();
            table.draw();
            return table;
        };

        // 조회 조건 폼: 검색(submit)하면 목록만 다시 조회
        if (searchForm) {
            searchForm.addEventListener('submit', event => {
                event.preventDefault();
                table.reload();
            });
        }

        // 셀 안의 입력 칸(data-field): 바뀐 값을 행 데이터에 넣는다. 선택 상자는 다른 칸의 사용 여부가 바뀔 수 있어 그 줄을 다시 그린다
        // (DataTables 의 이벤트 위임 table.on(이벤트, 선택자, 함수) 사용)
        table.on('change', 'tbody [data-field]', event => {
            const field = event.target.dataset.field;
            const row = table.row(event.target.closest('tr'));
            const rowData = row.data();
            if (!rowData) return;

            rowData[field] = event.target.value;
            const redraw = !options.onEdit || options.onEdit(rowData, field, event.target.value) !== false;
            if (!redraw || event.target.tagName !== 'SELECT') return;

            // 서버 페이징에서 draw 는 다시 조회하므로(고친 값이 사라진다) 그 줄의 칸만 새로 만든다
            row.invalidate();
            if (!options.serverPaging) row.draw(false);
        });

        // 행 클릭 (링크, 버튼, 입력 칸을 누른 것은 제외)
        if (options.onRowClick) {
            table.on('click', 'tbody tr', event => {
                if (event.target.closest('a, button, input, select, textarea, label')) return;
                const rowData = table.row(event.target.closest('tr')).data();
                if (rowData) options.onRowClick(rowData);
            });
        }

        // 조회한 목록을 화면에서 거른다 (검색 폼 → 목록 필터). 폼 값이 바뀌면 다시 그린다.
        // test(rowData, form.elements) 가 true 인 행만 보인다.  reset: 누르면 폼과 열 필터를 초기화할 버튼(선택자)
        // 예) table.bindFilter('#searchForm', r => siemens.form.matches('#searchForm', r, ['team', 'region']), { reset: '#btnReset' });
        table.bindFilter = function (form, test, { reset } = {}) {
            const filterForm = siemens.converter.toElement(form);
            const draw = () => table.draw();
            table.search.fixed('siemensFormFilter', (search, rowData) => test(rowData, filterForm.elements));
            filterForm.addEventListener('change', draw);
            filterForm.addEventListener('input', siemens.util.debounce(draw));

            const resetButton = siemens.converter.toElement(reset);
            if (resetButton) {
                resetButton.addEventListener('click', () => {
                    filterForm.reset();
                    table.clearColumnFilters();
                });
            }
            return table;
        };

        // 건수 표시: 그릴 때마다 갱신 (검색 / 필터를 거친 뒤의 건수)
        if (countElement) {
            const updateCount = () => {
                countElement.textContent = table.rows({ search: 'applied' }).count();
            };
            table.on('draw', updateCount);
            updateCount();
        }
        return table;
    };

    siemens.dataTable.render = render;
})();
