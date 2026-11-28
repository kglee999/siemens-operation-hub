<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 계정 정보 팝업 (시안: Company 가 Siemens 일 때). siemens.modal.open 또는 data-modal-url 로 연다.
     mode=request 이면 제목이 '계정 등록 요청' (로그인 화면), 아니면 'My Account' (사이드 메뉴).
     Team / Region 선택에 따라 아래 항목이 켜지고 선택 값이 바뀐다. 저장은 동작하지 않는 정적 화면. --%>
<c:set var="title" value="${param.mode eq 'request' ? '계정 등록 요청' : 'My Account'}"/>
<div class="modal fade" id="accountModal" tabindex="-1" aria-labelledby="accountModalTitle" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <form class="modal-content" id="accountForm" novalidate>
            <div class="modal-header">
                <h5 class="modal-title" id="accountModalTitle"><c:out value="${title}"/></h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="accCompany">Company</label></div>
                    <div class="col-8">
                        <select class="form-select" id="accCompany" name="company" required><option value="">선택</option><option selected>Siemens</option><option>Partner</option></select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="accTeam">Team</label></div>
                    <div class="col-8">
                        <select class="form-select" id="accTeam" name="team" required><option value="">선택</option><option>CSE</option><option>APP</option><option>RSC</option><option>CCC</option><option>Others</option></select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="accPernr">Personnel No</label></div>
                    <div class="col-8">
                        <input type="text" class="form-control" id="accPernr" name="pernr" placeholder="사번을 입력해 주세요" maxlength="8" required>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="accGid">GID</label></div>
                    <div class="col-8">
                        <input type="text" class="form-control" id="accGid" name="gid" maxlength="20">
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="accNameEn">Name(ENG)</label></div>
                    <div class="col-8">
                        <input type="text" class="form-control" id="accNameEn" name="nameEn" placeholder="Hong GilDong" maxlength="50" required>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="accNameKo">이름(한글)</label></div>
                    <div class="col-8">
                        <input type="text" class="form-control" id="accNameKo" name="nameKo" placeholder="홍길동" maxlength="20" required>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="accMobile">Mobile</label></div>
                    <div class="col-8">
                        <input type="tel" class="form-control" id="accMobile" name="mobile" placeholder="010-0000-0000" maxlength="13" required>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="accEmail">E-mail</label></div>
                    <div class="col-8">
                        <input type="email" class="form-control" id="accEmail" name="email" maxlength="100" required>
                    </div>
                </div>
                <%-- 아래 항목은 Team / Region 에 따라 활성화 --%>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="accRole">Role</label></div>
                    <div class="col-8">
                        <select class="form-select" id="accRole" name="role" disabled><option value="">선택</option><option>Staff</option><option>Manager</option></select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="accRegion">Region</label></div>
                    <div class="col-8">
                        <select class="form-select" id="accRegion" name="region" disabled><option value="">선택</option><option>SG</option><option>RE</option><option>RW</option></select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="accSubRegion">Sub Region</label></div>
                    <div class="col-8">
                        <select class="form-select" id="accSubRegion" name="subRegion" disabled><option value="">선택</option><option>대구</option><option>부산</option></select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="accModality">Main Modality</label></div>
                    <div class="col-8">
                        <select class="form-select" id="accModality" name="modality" disabled><option value="">선택</option><option>ATAX</option><option>CT</option><option>MR</option><option>MI</option><option data-team="APP">D&amp;A</option></select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="accSubModality">Sub Modality</label></div>
                    <div class="col-8">
                        <select class="form-select" id="accSubModality" name="subModality" disabled><option value="">선택</option><option>ATAX</option><option>CT</option><option>MR</option><option>MI</option></select>
                    </div>
                </div>
                <div class="row g-2 align-items-start">
                    <div class="col-4"><span class="col-form-label">724 Standby</span></div>
                    <div class="col-8">
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="standby" id="accStandbyOn" value="ON" disabled><label class="form-check-label" for="accStandbyOn">On</label></div>
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="standby" id="accStandbyOff" value="OFF" checked disabled><label class="form-check-label" for="accStandbyOff">Off</label></div>
                        <div class="guide-text">* On 선택 시, 비업무시간에 고객 전화를 받을 수 있습니다.</div>
                    </div>
                </div>
            </div>
            <div class="modal-footer">
                <button type="submit" class="btn btn-success" id="accSubmit">계정 등록 요청</button>
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
            </div>
        </form>
    </div>
</div>
<script>
    (function () {
        'use strict';
        const form = document.getElementById('accountForm');
        const el = form.elements;

        const enable = siemens.form.enable;   // 꺼지는 항목은 값도 비운다

        function sync() {
            const team = el.team.value;
            const cse = team === 'CSE', app = team === 'APP';
            enable(el.role, cse || app);
            enable(el.region, cse);
            enable(el.subRegion, cse && el.region.value === 'RE');
            enable(el.modality, cse || app);
            enable(el.subModality, cse);
            // D&A 는 APP 에서만 선택 가능
            el.modality.querySelectorAll('[data-team]').forEach(function (o) { o.hidden = o.disabled = !app; });
            if (!app && el.modality.value === 'D&A') el.modality.value = '';
            form.querySelectorAll('[name=standby]').forEach(function (r) { r.disabled = !cse; });
            if (!cse) document.getElementById('accStandbyOff').checked = true;
        }
        el.team.addEventListener('change', sync);
        el.region.addEventListener('change', sync);
        sync();

        form.addEventListener('submit', function (e) {
            e.preventDefault();
            if (!siemens.form.validate(form)) return;
            siemens.modal.close().then(function () { siemens.toast('계정 등록을 요청했습니다.', 'success'); });
        });
    })();
</script>
