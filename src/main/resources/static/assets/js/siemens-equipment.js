// 장비 검색 공통 함수: Main DB(siemens_main_db_cfrm)에서 번호에 검색어가 들어 있는 장비를 찾아 (최대 100건) 하나를 고른다. include/head.jsp 가 모든 화면에 불러온다.
//
// 사용: const equip = siemens.equipment.init('#equip-area', { onSelect: function (equipment) { ... } });   // 고른 장비, 비워지면 null
//       고를 수 없는 장비가 있으면 blockText: function (equipment) { return '안내 문구'; } 를 같이 넘긴다. 문구가 있으면 알리고 선택을 푼다
//       equip.value();   // 고른 장비 (없으면 null)
//       equip.set(equipment);   // 저장된 장비를 고른 상태로 보여 준다 (수정 화면). onSelect 는 부르지 않는다
//       equip.reset();   // 검색 구분을 Functional Location 으로 되돌리고 결과를 비운다
// 영역 안의 요소 (schedule/my-schedule-form.jsp 참고): 라디오 searchType, 입력 searchKey, .equip-prefix (728-), .equip-search (버튼), .equip-list (tbody)
(function () {
    'use strict';

    const siemens = window.siemens = window.siemens || {};

    siemens.equipment = {
        // 장비 조회. searchType: FUNC_LOC / SERIAL_NO, searchKey: 번호 (Functional Location 은 앞의 728- 이 없어도 된다)
        // Promise<장비 목록>. 없으면 빈 배열
        search: async function (searchType, searchKey) {
            const response = await siemens.fetch.get('/snowflake/mainDb/search', { searchType, searchKey });
            return response.data;
        },

        // 장비 검색 영역: 검색 버튼, 결과 표, 장비 선택
        init: function (target, { onSelect, blockText } = {}) {
            const root = siemens.converter.toElement(target);
            const searchKey = root.querySelector('input[name="searchKey"]');
            const listBody = root.querySelector('.equip-list');
            let list = [];
            let selected = null;

            root.querySelector('.equip-search').addEventListener('click', async function () {
                const key = searchKey.value.trim();
                if (!key) {
                    await siemens.alert('검색할 번호를 입력하세요.');
                    return;
                }

                const equipmentList = await siemens.equipment.search(searchType(), key);
                render(equipmentList);
            });

            root.addEventListener('change', async function (e) {
                if (e.target.name === 'searchType') {
                    applyPrefix();
                    render([]);
                }
                if (e.target.name === 'equipmentNo') {
                    const equipment = list[e.target.dataset.index];
                    const text = blockText ? blockText(equipment) : '';
                    if (text) {
                        e.target.checked = false;
                        select(null);
                        await siemens.alert(text);
                        return;
                    }
                    select(equipment);
                }
            });

            function searchType() {
                return root.querySelector('input[name="searchType"]:checked').value;
            }

            // 728- 은 Functional Location 으로 찾을 때만 보인다
            function applyPrefix() {
                root.querySelector('.equip-prefix').hidden = searchType() !== 'FUNC_LOC';
            }

            function select(equipment) {
                selected = equipment;
                if (onSelect) onSelect(equipment);
            }

            // 결과를 그린다
            function renderList(equipmentList) {
                const esc = siemens.util.escapeHtml;
                list = equipmentList;
                const rows = list.map((item, i) => `
                    <tr>
                        <td>${esc(item.endUserFlocKr)}</td>
                        <td>${esc(item.equipmentName)}</td>
                        <td>${esc(item.serialNo)}</td>
                        <td>${esc(item.contractStatus)}</td>
                        <td>${esc(item.applicationType)}</td>
                        <td><input class="form-check-input" type="radio" name="equipmentNo" value="${esc(item.equipmentNo)}" data-index="${i}" aria-label="선택"></td>
                    </tr>`).join('');
                listBody.innerHTML = rows || `<tr><td colspan="6">검색된 장비가 없습니다.</td></tr>`;
            }

            // 결과를 그리고 고른 장비는 비운다
            function render(equipmentList) {
                renderList(equipmentList);
                select(null);
            }

            applyPrefix();

            return {
                value: function () {
                    return selected;
                },
                set: function (equipment) {
                    // Functional Location 은 앞의 728- 이 칸 앞에 붙어 있으므로 뺀 번호만 넣는다
                    if (searchType() === 'FUNC_LOC') searchKey.value = siemens.util.nvl(equipment.funcLoc, '').replace(/^728-/, '');
                    renderList([equipment]);
                    listBody.querySelector('input[name="equipmentNo"]').checked = true;
                    selected = equipment;
                },
                reset: function () {
                    root.querySelector('input[name="searchType"][value="FUNC_LOC"]').checked = true;
                    applyPrefix();
                    render([]);
                }
            };
        }
    };
})();
