// Handsontable 6.2.2 공통 기본값 (CS Webtool 과 같은 버전, MIT 라이선스 마지막 버전, jQuery 없음).
// 7.0 부터는 상용 라이선스가 필요하므로 버전을 올리지 말 것.
//
// 라이브러리(handsontable, ko-KR)와 이 파일은 include/head.jsp 가 모든 화면에 불러온다 (라이브러리 경로는 그 안에만 있다).
// 모양은 style.css 의 #HANDSONTABLE 영역에서 jambo_table 과 같게 맞춤.
//
// 사용: const hot = siemens.grid('#grid', { colHeaders: [...], columns: [...], data: [...] });
//   - 기본값: 가운데 정렬, 줄 높이 23px, 열 너비는 지정한 대로(stretchH: 'none'), 너비는 .table-responsive 에 맞춤 (영역 너비가 바뀌면 따라감)
//   - 읽기 전용 열: columns 에 readOnly: true  → Handsontable 기본 회색 글자 (htDimmed, #777. CS Webtool 대부분의 화면과 같다)
//   - 읽기 전용 칸을 빨간 글자로 (CS Webtool 의 듀티 화면): 옵션에 readOnlyCellClassName: 'not-editable-cell'
//   - 읽기 전용 칸을 편집 칸과 같은 글자색 + 옅은 회색 배경으로 (admin/pmts.jsp): 옵션에 readOnlyCellClassName: 'siemens-readonly' (style.css)
(function () {
    'use strict';

    const DEFAULTS = {
        rowHeaders: true,
        className: 'htCenter htMiddle',     // 모든 칸 가운데 정렬 (열마다 다시 적지 않는다)
        stretchH: 'none',
        rowHeights: 23,
        contextMenu: ['row_above', 'row_below'],
        outsideClickDeselects: false,
        language: 'ko-KR'
    };

    const siemens = window.siemens = window.siemens || {};

    // 그리드를 만들고 Handsontable 인스턴스 반환. target 은 요소 또는 선택자
    siemens.grid = function (target, options) {
        const gridElement = siemens.converter.toElement(target);
        gridElement.classList.add('siemens-grid');

        const option = Object.assign({}, DEFAULTS, options);
        // 화면이 너비를 주지 않았으면 감싼 .table-responsive 의 너비에 맞춘다
        const wrapper = gridElement.closest('.table-responsive');
        const fitToWrapper = option.width === undefined && !!wrapper;

        // 감싼 영역의 너비. 소수점은 내림 (올림되면 1px 넘쳐 스크롤이 생긴다)
        // getBoundingClientRect 요소가 화면에서 차지하는 사각형의 위치와 크기를 돌려주는 브라우저 기본 함수
        const wrapperWidth = () => Math.floor(wrapper.getBoundingClientRect().width);
        if (fitToWrapper) option.width = wrapperWidth();

        const grid = new Handsontable(gridElement, option);

        // 창 크기, 사이드 메뉴 접기 등으로 감싼 영역의 너비가 바뀌면 그리드도 따라간다.
        // (처음 너비로 고정해 두면 영역이 좁아졌을 때 그리드가 넘쳐 아래에 가로 스크롤이 생긴다)
        if (fitToWrapper) {
            let lastWidth = option.width;

            // 특정 요소의 크기가 바뀔 때마다 콜백을 불러 주는 브라우저 기본 API
            new ResizeObserver(() => {
                const width = wrapperWidth();
                if (!width || width === lastWidth || grid.isDestroyed) return;   // 숨겨진 상태(0)는 건너뜀
                lastWidth = width;
                grid.updateSettings({ width: width });

            }).observe(wrapper);
        }
        // cells 콜백이 인스턴스를 참조하는 경우 처음 그릴 땐 인스턴스가 없으므로 한 번 더 그림
        if (option.cells) grid.render();
        return grid;
    };
})();
