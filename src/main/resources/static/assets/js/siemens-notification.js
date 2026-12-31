// 기존 노티 공통 함수: 장비의 노티(siemens_p58_viqmel)를 조회해 목록을 그린다. include/head.jsp 가 모든 화면에 불러온다.
//
// 사용: const notification = siemens.notification.init('#noti-area', { onLoad: function () { ... } });   // 목록을 다시 그린 뒤 부른다
//       notification.load(equipmentNo);   // 그 장비의 노티를 조회해 그린다. 장비 번호가 없으면 목록을 비운다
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

            function render(list) {
                const esc = siemens.util.escapeHtml;
                notificationList = list;
                const rows = list.map(item => `
                    <tr>
                        <td>${esc(item.notificationNo)}</td>
                        <td>${esc(item.description)}</td>
                        <td>${esc(item.creationDateText)}</td>
                        <td><input class="form-check-input" type="radio" name="notiPick" value="${esc(item.notificationNo)}" aria-label="${esc(item.notificationNo)} 선택"></td>
                    </tr>`).join('');
                listBody.innerHTML = rows || `<tr><td colspan="4">조회된 노티가 없습니다.</td></tr>`;
                if (onLoad) onLoad();
            }

            return {
                load: async function (equipmentNo) {
                    render([]);
                    if (!equipmentNo) return;

                    const list = await siemens.notification.search(equipmentNo);
                    render(list);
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
