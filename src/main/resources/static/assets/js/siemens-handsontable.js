/*
 * Handsontable 6.2.2 공통 기본값 (CS Webtool 과 같은 버전, MIT 라이선스 마지막 버전, jQuery 없음).
 * 7.0 부터는 상용 라이선스가 필요하므로 버전을 올리지 말 것.
 *
 * 그리드를 쓰는 화면만 아래 두 조각을 포함한다 (라이브러리 경로는 그 안에만 있다):
 *   <head> 안, head.jsp 뒤:    include/grid-head.jsp     (CSS)
 *   scripts.jsp 뒤:            include/grid-scripts.jsp  (handsontable, ko-KR, 이 파일)
 * 모양은 style.css 의 #HANDSONTABLE 영역에서 jambo_table 과 같게 맞춤.
 *
 * 사용: const hot = siemens.grid('#grid', { colHeaders: [...], columns: [...], data: [...] });
 *   - 기본값: 가운데 정렬, 줄 높이 23px, 열 너비는 지정한 대로(stretchH: 'none'), 너비는 .table-responsive 에 맞춤 (영역 너비가 바뀌면 따라감)
 *   - 읽기 전용 열: columns 에 readOnly: true  → 빨간 글자 (not-editable-cell)
 *   - 빈 줄 노란 배경: cells: siemens.grid.emptyRowCells()
 */
(function () {
    'use strict';
    if (!window.Handsontable) return;

    const DEFAULTS = {
        rowHeaders: true,
        className: 'htCenter htMiddle',     // 모든 칸 가운데 정렬 (열마다 다시 적지 않는다)
        stretchH: 'none',
        rowHeights: 23,
        contextMenu: ['row_above', 'row_below'],
        readOnlyCellClassName: 'not-editable-cell',
        outsideClickDeselects: false
    };
    if (Handsontable.languages && Handsontable.languages.getLanguageDictionary && Handsontable.languages.getLanguageDictionary('ko-KR')) {
        DEFAULTS.language = 'ko-KR';
    }

    window.siemens = window.siemens || {};

    /** 그리드를 만들고 Handsontable 인스턴스 반환. el 은 요소 또는 선택자 */
    window.siemens.grid = function (el, options) {
        const target = typeof el === 'string' ? document.querySelector(el) : el;
        target.classList.add('siemens-grid');
        const o = Object.assign({}, DEFAULTS, options || {});
        // 너비를 주지 않으면 감싼 .table-responsive 너비에 맞춘다 (넘치는 열은 그리드 안에서 가로 스크롤)
        const wrap = target.closest('.table-responsive');
        const auto = o.width === undefined && !!wrap;
        const fit = () => Math.floor(wrap.getBoundingClientRect().width);   // 소수점 너비는 내림 (올림되면 1px 넘쳐 스크롤이 생긴다)
        if (auto) o.width = fit();
        const hot = new Handsontable(target, o);
        // 창 크기, 사이드 메뉴 접기 등으로 감싼 영역의 너비가 바뀌면 그리드도 따라간다.
        // (처음 너비로 고정해 두면 영역이 좁아졌을 때 그리드가 넘쳐 아래에 가로 스크롤이 생긴다)
        if (auto && window.ResizeObserver) {
            let last = o.width;
            new ResizeObserver(() => {
                const width = fit();
                if (!width || width === last || hot.isDestroyed) return;   // 숨겨진 상태(0)는 건너뜀
                last = width;
                hot.updateSettings({ width: width });
            }).observe(wrap);
        }
        // cells 콜백이 인스턴스를 참조하는 경우(emptyRowCells) 처음 그릴 땐 인스턴스가 없으므로 한 번 더 그림
        if (options && options.cells) hot.render();
        return hot;
    };

    /**
     * cells 옵션용: 읽기 전용이 아닌 칸이 모두 비어 있는 줄에 노란 배경(hot-empty-row).
     * 예) siemens.grid('#grid', { ..., cells: siemens.grid.emptyRowCells() })
     */
    window.siemens.grid.emptyRowCells = function () {
        return function (row) {
            const hot = this.instance;   // cells 콜백의 this 는 칸 설정 객체이고 instance 를 가짐
            if (!hot) return {};
            const values = hot.getDataAtRow(row) || [];
            const settings = hot.getSettings().columns;
            const empty = values.every(function (v, col) {
                const ro = Array.isArray(settings) && settings[col] && settings[col].readOnly;
                return ro || v === null || v === undefined || v === '';
            });
            return empty ? { className: 'htCenter htMiddle hot-empty-row' } : {};
        };
    };
})();
