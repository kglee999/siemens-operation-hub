<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 계정 정보 팝업. AccountController 의 GET /account/form 이 돌려주는 조각이고 siemens.modal.open 으로 연다.
     mode=request 이면 제목이 '계정 등록 요청' (로그인 화면), 아니면 'My Account' (사이드 메뉴).
     Team / Region 선택에 따라 아래 항목이 켜지고 선택 값이 바뀐다.
     '계정 등록 요청' 버튼은 메일 서비스가 생기면 연결한다. --%>
<c:set var="title" value="${param.mode eq 'request' ? '계정 등록 요청' : 'My Account'}"/>
<div class="modal" id="account-form-modal" tabindex="-1" aria-labelledby="account-form-title" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <form class="modal-content" id="account-form" novalidate>
            <div class="modal-header">
                <h5 class="modal-title" id="account-form-title"><c:out value="${title}"/></h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="account-form-company">Company</label></div>
                    <div class="col-8">
                        <select class="form-select" id="account-form-company" name="company" required>
                            <c:forEach var="v" items="${companyCodes}">
                                <option value="<c:out value='${v.code}'/>"><c:out value="${v.name}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="account-form-team">Team</label></div>
                    <div class="col-8">
                        <select class="form-select" id="account-form-team" name="team" required>
                            <option value="">선택</option>
                            <c:forEach var="v" items="${teamList}">
                                <option value="<c:out value='${v.code}'/>"><c:out value="${v.code}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="account-form-pernr">Personnel No</label></div>
                    <div class="col-8">
                        <input type="text" class="form-control" id="account-form-pernr" name="pernr" placeholder="사번을 입력해 주세요" maxlength="8" required>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="account-form-gid">GID</label></div>
                    <div class="col-8">
                        <input type="text" class="form-control" id="account-form-gid" name="gid" maxlength="10">
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="account-form-name">Name(ENG)</label></div>
                    <div class="col-8">
                        <input type="text" class="form-control" id="account-form-name" name="name" placeholder="Hong GilDong" maxlength="50" required>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="account-form-kor-name">이름(한글)</label></div>
                    <div class="col-8">
                        <input type="text" class="form-control" id="account-form-kor-name" name="korName" placeholder="홍길동" maxlength="20" required>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="account-form-mobile">Mobile</label></div>
                    <div class="col-8">
                        <input type="tel" class="form-control" id="account-form-mobile" name="mobile" placeholder="010-0000-0000" maxlength="13" required>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="account-form-email">E-mail</label></div>
                    <div class="col-8">
                        <input type="email" class="form-control" id="account-form-email" name="email" maxlength="100" required>
                    </div>
                </div>
                <%-- 아래 항목은 Team / Region 에 따라 활성화 --%>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="account-form-role">Role</label></div>
                    <div class="col-8">
                        <select class="form-select" id="account-form-role" name="role" disabled>
                            <option value="">선택</option>
                            <c:forEach var="v" items="${roleCodes}">
                                <option value="<c:out value='${v.code}'/>"><c:out value="${v.name}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="account-form-region">Region</label></div>
                    <div class="col-8">
                        <select class="form-select" id="account-form-region" name="region" disabled>
                            <option value="">선택</option>
                            <c:forEach var="v" items="${regionList}">
                                <option value="<c:out value='${v.code}'/>"><c:out value="${v.code}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="account-form-sub-region">Sub Region</label></div>
                    <div class="col-8">
                        <select class="form-select" id="account-form-sub-region" name="subRegion" disabled>
                            <%-- data-region: 이 Sub Region 이 속한 Region --%>
                            <option value="">선택</option>
                            <c:forEach var="v" items="${subRegionList}">
                                <option value="<c:out value='${v.code}'/>" data-region="${v.region.code}"><c:out value="${v.code}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="account-form-main-modality">Main Modality</label></div>
                    <div class="col-8">
                        <select class="form-select" id="account-form-main-modality" name="mainModality" disabled>
                            <%-- data-team: 이 Modality 를 고를 수 있는 Team (공백으로 구분) --%>
                            <option value="">선택</option>
                            <c:forEach var="v" items="${mainModalityList}">
                                <option value="<c:out value='${v.code}'/>" data-team="${v.mainTeamCodes}"><c:out value="${v.code}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="account-form-sub-modality">Sub Modality</label></div>
                    <div class="col-8">
                        <select class="form-select" id="account-form-sub-modality" name="subModality" disabled>
                            <option value="">선택</option>
                            <c:forEach var="v" items="${subModalityList}">
                                <option value="<c:out value='${v.code}'/>"><c:out value="${v.code}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="row g-2 align-items-start">
                    <div class="col-4"><span class="col-form-label">724 Standby</span></div>
                    <div class="col-8">
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="standbyYn" id="account-form-standby-on" value="1" disabled><label class="form-check-label" for="account-form-standby-on">On</label></div>
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="standbyYn" id="account-form-standby-off" value="0" checked disabled><label class="form-check-label" for="account-form-standby-off">Off</label></div>
                        <div class="guide-text">* On 선택 시, 비업무시간에 고객 전화를 받을 수 있습니다.</div>
                    </div>
                </div>
            </div>
            <div class="modal-footer">
                <button type="submit" class="btn btn-success" id="account-form-submit">계정 등록 요청</button>
            </div>
        </form>
    </div>
</div>
<script>
    (function () {
        'use strict';

        const form = document.getElementById('account-form');
        const el = form.elements;
        const enable = siemens.form.enable;   // 꺼지는 항목은 값도 비운다

        el.team.addEventListener('change', sync);
        el.region.addEventListener('change', sync);
        sync();

        form.addEventListener('submit', function (e) {
            e.preventDefault();
            if (!siemens.form.validate(form)) return;

            // 요청 처리는 메일 서비스가 생기면 연결한다 (사번 중복 확인 포함)
            siemens.alert('계정 등록 요청은 아직 연결되지 않았습니다.');
        });

        // Team / Region 에 따라 고를 수 있는 항목을 맞춘다
        function sync() {
            const team = el.team.value;
            const cse = team === 'CSE';
            const cseOrApp = cse || team === 'APP';

            enable(el.role, cseOrApp);
            enable(el.region, cse);

            // Sub Region 은 고른 Region 에 속한 값이 있을 때만 (지금은 RE 의 대구 / 부산)
            const region = el.region.value;
            let hasSubRegion = false;
            el.subRegion.querySelectorAll('[data-region]').forEach(function (o) {
                o.hidden = o.disabled = o.dataset.region !== region;
                if (!o.disabled) hasSubRegion = true;
            });
            enable(el.subRegion, hasSubRegion);

            // Team 에서 고를 수 없는 Main Modality 는 숨긴다 (D&A 는 APP 만)
            el.mainModality.querySelectorAll('[data-team]').forEach(function (o) {
                o.hidden = o.disabled = !o.dataset.team.split(' ').includes(team);
            });
            const selected = el.mainModality.selectedOptions[0];
            if (selected && selected.disabled) el.mainModality.value = '';
            enable(el.mainModality, cseOrApp);
            enable(el.subModality, cse);

            // 724 Standby 는 CSE 만. 꺼지면 Off 로 되돌린다
            el.standbyYn.forEach(function (radio) { radio.disabled = !cse; });
            if (!cse) document.getElementById('account-form-standby-off').checked = true;
        }
    })();
</script>
