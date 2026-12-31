<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 장비 검색 (Functional Location / Serial No 중 선택 → Search → 일치하는 장비 목록에서 선택).
     SK Request 의 New Request 와 RUH Triggering 이 함께 쓴다. 샘플 장비만 검색되는 정적 조각.
     param: id(필수, 영역 id), extra(목록 넷째 열 제목), extraKey(그 열의 데이터 키), notFound(없을 때 메시지),
            box(Y 이면 검색 결과 박스를 검색 전에도 보여 준다)
     사용: 화면 스크립트에서  const search = equipSearch('영역 id');  search.value() → 선택한 장비(없으면 null), search.reset() --%>
<div class="equip-search" id="<c:out value='${param.id}'/>"
     data-extra-key="<c:out value='${param.extraKey}'/>" data-not-found="<c:out value='${param.notFound}'/>" data-box="<c:out value='${param.box}'/>">
    <div class="siemens-radio mb-2">
        <div class="form-check form-check-inline">
            <input class="form-check-input" type="radio" name="${param.id}Type" id="${param.id}Fl" value="FL" checked>
            <label class="form-check-label" for="${param.id}Fl">Functional Location</label>
        </div>
        <div class="form-check form-check-inline">
            <input class="form-check-input" type="radio" name="${param.id}Type" id="${param.id}Sn" value="SN">
            <label class="form-check-label" for="${param.id}Sn">Serial No</label>
        </div>
    </div>
    <div class="input-group equip-search-input">
        <span class="input-group-text" data-role="prefix">728-</span>
        <input type="text" class="form-control" data-role="keyword" inputmode="numeric" maxlength="6" placeholder="6자리 숫자" aria-label="검색 번호">
        <button type="button" class="btn btn-success" data-role="search">Search</button>
    </div>
    <div class="scroll-box mt-2" data-role="result" hidden>
        <table class="table jambo_table">
            <thead>
            <tr><th>End User FLOC KR</th><th>Equipment Name</th><th>Location</th><th><c:out value="${param.extra}"/></th><th>Check</th></tr>
            </thead>
            <tbody></tbody>
        </table>
    </div>
</div>
<script>
    // 여러 화면이 같은 조각을 쓰므로 한 번만 정의
    window.equipSearch = window.equipSearch || (function () {
        'use strict';

        // 샘플 장비. 실제로는 Search 때 서버에서 조회한다
        const EQUIPS = [
            { fl: '728-106384', sn: '83864', bl: 'CT', hospital: '성남시의료원', equip: 'SOMATOM Definition Edge', location: '영상의학과 기업검진센터 CT실', contract: 'Contract', active: 'ACTV', country: 'KR', serviceBy: '', appBy: 'SHL', ruhReady: 'Yes' },
            { fl: '728-106384', sn: '176964', bl: 'AX', hospital: '한강병원', equip: 'Icono Biplane', location: 'Room #6', contract: 'Warranty', active: 'ACTV', country: 'KR', serviceBy: '', appBy: 'SHL', ruhReady: 'No' },
            { fl: '728-106555', sn: '83924', bl: 'CT', hospital: '고려대학교 구로병원', equip: 'SOMATOM Definition Edge', location: '본관 CT실', contract: 'On Call', active: 'ACTV', country: 'KR', serviceBy: 'DONGBO', appBy: '', ruhReady: 'Yes' },
            { fl: '728-105208', sn: '92599', bl: 'CT', hospital: '인천광역시의료원', equip: 'SOMATOM Scope Power (DE)', location: '영상의학과 CT실', contract: 'Contract', active: 'INAC', country: 'KR', serviceBy: '', appBy: 'SHL', ruhReady: 'No' },
            { fl: '728-109440', sn: '175210', bl: 'MR', hospital: '명지병원 일산', equip: 'MAGNETOM Vida (DE)', location: 'MRI실', contract: 'Installation', active: 'ACTV', country: 'KR', serviceBy: '', appBy: 'SHL', ruhReady: 'No' }
        ];

        return function (id) {
            const root = document.getElementById(id);
            const esc = siemens.util.escapeHtml;
            const prefix = root.querySelector('[data-role=prefix]');
            const keyword = root.querySelector('[data-role=keyword]');
            const result = root.querySelector('[data-role=result]');
            const tbody = result.querySelector('tbody');
            const extraKey = root.dataset.extraKey;
            const box = root.dataset.box === 'Y';
            let found = [];

            function type() { return root.querySelector('input[type=radio]:checked').value; }

            // 결과 비우기: 박스를 쓰는 화면은 숨기지 않고 안내 문구를 보여 준다
            function clearResult() {
                found = [];
                tbody.innerHTML = box ? `<tr><td colspan="5" class="equip-empty">장비를 검색해 주세요.</td></tr>` : '';
                result.hidden = !box;
            }

            function reset() {
                keyword.value = '';
                clearResult();
            }

            // Functional Location: '728-' + 숫자 6자리,  Serial No: 숫자만
            function syncType() {
                const fl = type() === 'FL';
                prefix.hidden = !fl;
                keyword.maxLength = fl ? 6 : 10;
                keyword.placeholder = fl ? '6자리 숫자' : '숫자만 입력';
                reset();
            }
            root.querySelectorAll('input[type=radio]').forEach(function (r) { r.addEventListener('change', syncType); });
            keyword.addEventListener('input', function () { keyword.value = keyword.value.replace(/\D/g, ''); });

            function search() {
                const v = keyword.value;
                const fl = type() === 'FL';
                found = fl && v.length !== 6 ? [] : EQUIPS.filter(function (e) { return fl ? e.fl === '728-' + v : e.sn === v; });
                if (!v || !found.length) {
                    clearResult();
                    siemens.alert(root.dataset.notFound || '찾을 수 없는 번호입니다. 다시 확인해 주세요.');
                    return;
                }
                tbody.innerHTML = found.map(function (e, i) {
                    const checked = found.length === 1 ? 'checked' : '';
                    return `
                        <tr>
                            <td>\${esc(e.hospital)}</td>
                            <td>\${esc(e.equip)}</td>
                            <td>\${esc(e.location)}</td>
                            <td>\${esc(e[extraKey])}</td>
                            <td><input class="form-check-input" type="radio" name="\${id}Pick" value="\${i}" \${checked} aria-label="선택"></td>
                        </tr>`;
                }).join('');
                result.hidden = false;
            }
            if (box) clearResult();
            root.querySelector('[data-role=search]').addEventListener('click', search);
            siemens.form.onEnter(keyword, search);

            return {
                // 선택한 장비. 없으면 null
                value: function () {
                    const picked = tbody.querySelector('input:checked');
                    return picked ? found[picked.value] : null;
                },
                reset: function () {
                    root.querySelector('input[type=radio][value=FL]').checked = true;
                    syncType();
                }
            };
        };
    })();
</script>
