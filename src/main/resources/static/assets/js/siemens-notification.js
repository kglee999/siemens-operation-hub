// 기존 노티 공통 함수: 장비의 노티(siemens_p58_viqmel)를 조회해 목록을 그린다. include/head.jsp 가 모든 화면에 불러온다.
//
// 사용: const notification = siemens.notification.init('#noti-area', { onLoad: function () { ... } });   // 목록을 다시 그린 뒤 부른다
//       notification.load(equipmentNo);   // 그 장비의 노티를 조회해 그린다. 장비 번호가 없으면 목록을 비운다
//       notification.load(equipmentNo, saved);   // 수정 화면: 저장된 노티 { notiNo, description, notiCreationDate } 를 고른 상태로 그린다
//       notification.value();   // 목록에서 고른 노티 (없으면 null)
// 영역 안의 요소 (schedule/my-schedule-form.jsp 참고): .noti-list (tbody). 고른 노티는 라디오 notiPick 의 값 (Notification No)
(function () {
    'use strict';

    const siemens = window.siemens = window.siemens || {};

    siemens.notification = {
        // 장비의 노티 조회. Promise<노티 목록 (최근 생성일 순서)>.
        search: async function (equipmentNo) {
            const response = await siemens.fetch.get('/schedule/notification/list', { equipmentNo });
            return response.data;
        },

        // 노티 목록 영역
        init: function (target, { onLoad } = {}) {
            const root = siemens.converter.toElement(target);
            const listBody = root.querySelector('.noti-list');
            let notificationList = [];
            let loadCount = 0;

            // 목록을 그린다. pickedNo 는 고른 상태로 보여 줄 노티 번호
            function render(list, pickedNo) {
                const esc = siemens.util.escapeHtml;
                notificationList = list;
                const rows = list.map(item => `
                    <tr>
                        <td>${esc(item.notificationNo)}</td>
                        <td>${esc(item.description)}</td>
                        <td>${esc(item.creationDateText)}</td>
                        <td><input class="form-check-input" type="radio" name="notiPick" value="${esc(item.notificationNo)}" aria-label="${esc(item.notificationNo)} 선택" ${item.notificationNo === pickedNo ? 'checked' : ''}></td>
                    </tr>`).join('');
                listBody.innerHTML = rows || `<tr><td colspan="4">조회된 노티가 없습니다.</td></tr>`;
                if (onLoad) onLoad();
            }

            // 기존에 저장한 노티값이 현재 노티 테이블에 삭제되어 없을시
            function addSaved(list, saved) {
                const isListed = list.some(item => item.notificationNo === saved.notiNo);
                if (isListed || !saved.notiCreationDate) return;

                list.unshift({
                    notificationNo: saved.notiNo,
                    description: saved.description,
                    creationDate: saved.notiCreationDate,
                    creationDateText: siemens.util.formatDate(siemens.util.parseDate(saved.notiCreationDate), 'yyyy-MM-dd')
                });
            }

            return {
                load: async function (equipmentNo, saved) {
                    loadCount++;
                    const myCount = loadCount;
                    render([]);
                    if (!equipmentNo) return;

                    const list = await siemens.notification.search(equipmentNo);
                    // 조회하는 동안 장비를 바꿨으면 이전 장비의 목록은 버린다
                    if (myCount !== loadCount) return;

                    if (saved) addSaved(list, saved);
                    render(list, saved ? saved.notiNo : '');
                },
                value: function () {
                    const picked = listBody.querySelector('input[name="notiPick"]:checked');
                    if (!picked) return null;
                    return notificationList.find(item => item.notificationNo === picked.value);
                }
            };
        }
    };
})();
