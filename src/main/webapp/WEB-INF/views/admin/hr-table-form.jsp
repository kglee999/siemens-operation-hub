<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%-- HR Table 사용자 정보 추가 / 수정 팝업 (CS Webtool operation/hrData/form.jsp).
     HrTableController 의 /admin/hr-table/form 이 돌려주는 조각이고, 화면(hr-table.jsp)에서 siemens.modal.open 으로 연다.
     hrData 가 있으면 수정: Company, Team 은 바꿀 수 없고 삭제 버튼이 나온다.
     Admin 이 아니면 조회만 한다 (입력칸 disabled, 저장 / 삭제 버튼 없음).
     저장 / 삭제 뒤에는 siemens.modal.close(팝업, true) 로 닫고, 화면(hr-table.jsp)이 open 의 onClose 콜백에서 목록을 다시 조회한다. --%>
<c:set var="isModify" value="${not empty hrData}"/>
<%-- 저장 / 삭제는 Admin 만. Advanced 는 입력칸을 막고 닫기 버튼만 둔다 --%>
<sec:authorize access="principal.isAdmin()" var="editable"/>
<div class="modal fade" id="hr-form-modal" tabindex="-1" aria-labelledby="hr-form-title" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <form class="modal-content" id="hr-form" data-editable="${editable}" novalidate>
            <input type="hidden" name="idx" value="<c:out value='${hrData.idx}'/>">
            <div class="modal-header">
                <h5 class="modal-title" id="hr-form-title">사용자 정보 ${isModify ? '수정' : '추가'} <small class="text-navy">사용자 정보를 ${isModify ? '수정' : '추가'}하실 수 있습니다.</small></h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="hr-form-company">Company</label></div>
                    <div class="col-8">
                        <select class="form-select" id="hr-form-company" name="company" ${isModify ? 'disabled' : ''}>
                            <c:forEach var="cd" items="${companyCodes}">
                                <option value="<c:out value='${cd.code}'/>" <c:if test="${cd.code eq hrData.company}">selected</c:if>><c:out value="${cd.name}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="hr-form-team">Team</label></div>
                    <div class="col-8">
                        <select class="form-select" id="hr-form-team" name="team" required ${isModify ? 'disabled' : ''}>
                            <option value="">선택</option>
                            <c:forEach var="t" items="${teamList}">
                                <option value="<c:out value='${t.code}'/>" <c:if test="${t.code eq hrData.team}">selected</c:if>><c:out value="${t.code}"/></option>
                            </c:forEach>
                        </select>
                        <div class="invalid-feedback">Team 을 선택하세요.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="hr-form-pernr">Personnel No</label></div>
                    <div class="col-8">
                        <input type="text" class="form-control" id="hr-form-pernr" name="pernr" maxlength="8" placeholder="Personnel No" required value="<c:out value='${hrData.pernr}'/>">
                        <div class="invalid-feedback">사번을 입력하세요.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="hr-form-gid">GID</label></div>
                    <div class="col-8"><input type="text" class="form-control" id="hr-form-gid" name="gid" maxlength="10" placeholder="GID" value="<c:out value='${hrData.gid}'/>"></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="hr-form-name">Name(ENG)</label></div>
                    <div class="col-8"><input type="text" class="form-control" id="hr-form-name" name="name" maxlength="45" placeholder="Hong GilDong" value="<c:out value='${hrData.name}'/>"></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="hr-form-kor-name">이름(한글)</label></div>
                    <div class="col-8">
                        <input type="text" class="form-control" id="hr-form-kor-name" name="korName" maxlength="45" placeholder="홍길동" required value="<c:out value='${hrData.korName}'/>">
                        <div class="invalid-feedback">이름(한글)을 입력하세요.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="hr-form-mobile">Mobile</label></div>
                    <div class="col-8"><input type="text" class="form-control" id="hr-form-mobile" name="mobile" maxlength="45" placeholder="010-0000-0000" value="<c:out value='${hrData.mobile}'/>"></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="hr-form-email">E-mail</label></div>
                    <div class="col-8"><input type="text" class="form-control" id="hr-form-email" name="email" maxlength="90" placeholder="gildong.hong@siemens-healthineers.com" value="<c:out value='${hrData.email}'/>"></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="hr-form-role">Role</label></div>
                    <div class="col-8">
                        <select class="form-select" id="hr-form-role" name="role" required>
                            <option value="">선택</option>
                            <c:forEach var="cd" items="${roleCodes}">
                                <option value="<c:out value='${cd.code}'/>" <c:if test="${cd.code eq hrData.role}">selected</c:if>><c:out value="${cd.name}"/></option>
                            </c:forEach>
                        </select>
                        <div class="invalid-feedback">Role 을 선택하세요.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="hr-form-manager">Manager</label></div>
                    <div class="col-8">
                        <select class="form-select" id="hr-form-manager" name="manager">
                            <option value="">선택 안함</option>
                            <c:forEach var="mgr" items="${managers}">
                                <%-- 본인은 Manager 로 고를 수 없다 --%>
                                <c:if test="${mgr.idx ne hrData.idx}">
                                    <option value="${mgr.idx}" <c:if test="${mgr.idx eq hrData.manager}">selected</c:if>><c:out value="${empty mgr.korName ? mgr.name : mgr.korName}"/> (<c:out value="${mgr.pernr}"/>)</option>
                                </c:if>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="hr-form-access-level">Access Level</label></div>
                    <div class="col-8">
                        <select class="form-select" id="hr-form-access-level" name="accessLevel">
                            <option value="">선택</option>
                            <c:forEach var="cd" items="${authCodes}">
                                <%-- 추가할 때의 기본값은 Basic --%>
                                <option value="<c:out value='${cd.code}'/>" <c:if test="${isModify ? cd.code eq hrData.accessLevel : cd.code eq 'BAS'}">selected</c:if>><c:out value="${cd.name}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="hr-form-region">Region</label></div>
                    <div class="col-8">
                        <select class="form-select" id="hr-form-region" name="region">
                            <option value="">선택</option>
                            <c:forEach var="r" items="${regionList}">
                                <option value="<c:out value='${r.code}'/>" <c:if test="${r.code eq hrData.region}">selected</c:if>><c:out value="${r.code}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="hr-form-sub-region">Sub Region</label></div>
                    <div class="col-8">
                        <select class="form-select" id="hr-form-sub-region" name="subRegion">
                            <option value="">선택</option>
                            <%-- data-region: 이 Sub Region 이 속한 Region --%>
                            <c:forEach var="r" items="${subRegionList}">
                                <option value="<c:out value='${r.code}'/>" data-region="${r.region.code}" <c:if test="${r.code eq hrData.subRegion}">selected</c:if>><c:out value="${r.code}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="hr-form-main-modality">Main Modality</label></div>
                    <div class="col-8">
                        <%-- data-team: 이 Modality 를 고를 수 있는 Team (공백으로 구분) --%>
                        <select class="form-select" id="hr-form-main-modality" name="mainModality">
                            <option value="">선택</option>
                            <c:forEach var="m" items="${mainModalityList}">
                                <option value="<c:out value='${m.code}'/>" data-team="${m.mainTeamCodes}" <c:if test="${m.code eq hrData.mainModality}">selected</c:if>><c:out value="${m.code}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="hr-form-sub-modality">Sub Modality</label></div>
                    <div class="col-8">
                        <select class="form-select" id="hr-form-sub-modality" name="subModality">
                            <option value="">선택</option>
                            <c:forEach var="m" items="${subModalityList}">
                                <option value="<c:out value='${m.code}'/>" data-team="${m.subTeamCodes}" <c:if test="${m.code eq hrData.subModality}">selected</c:if>><c:out value="${m.code}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><span class="col-form-label">Status</span></div>
                    <div class="col-8">
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="status" id="hr-form-status-1" value="1" <c:if test="${not isModify or hrData.status ne 0}">checked</c:if>><label class="form-check-label" for="hr-form-status-1">On</label></div>
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="status" id="hr-form-status-0" value="0" <c:if test="${isModify and hrData.status eq 0}">checked</c:if>><label class="form-check-label" for="hr-form-status-0">Hold</label></div>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><span class="col-form-label">724 Standby</span></div>
                    <div class="col-8">
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="standbyYn" id="hr-form-standby-1" value="1" <c:if test="${not isModify or hrData.standbyYn ne 0}">checked</c:if>><label class="form-check-label" for="hr-form-standby-1">On</label></div>
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="standbyYn" id="hr-form-standby-0" value="0" <c:if test="${isModify and hrData.standbyYn eq 0}">checked</c:if>><label class="form-check-label" for="hr-form-standby-0">Off</label></div>
                        <div class="guide-text">* On 선택 시, 비업무시간에 고객 전화를 받을 수 있습니다.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-start">
                    <div class="col-4"><span class="col-form-label">724 Off 설정 기간</span></div>
                    <div class="col-8">
                        <div class="input-group">
                            <%-- DB 는 yyyyMMdd, 날짜 입력 칸은 yyyy-MM-dd: 변환한 값은 HrData.getStandbyOffStartDate / EndDate --%>
                            <input type="date" class="form-control" name="standbyOffStartDt" aria-label="시작일" value="<c:out value='${hrData.standbyOffStartDate}'/>">
                            <span class="input-group-text">~</span>
                            <input type="date" class="form-control" name="standbyOffEndDt" aria-label="종료일" value="<c:out value='${hrData.standbyOffEndDate}'/>">
                        </div>
                        <div class="guide-text">* Off 설정 기간동안에는 비업무시간 고객 전화가 가지 않습니다.</div>
                        <div class="guide-text">* Off 설정 기간을 미래시간으로 설정해 놓을 경우, 해당 날짜동안 '724 Standby' 항목의 값이 Off로 변경되며, 설정 기간동안 724 CSE List에서 제외됩니다.</div>
                        <div class="guide-text">* 설정기간이 종료되면 '724 Standby' 항목이 On으로 reset되며, Off 설정 기간도 값없음으로 reset됩니다.</div>
                    </div>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
                <c:if test="${editable}">
                    <c:if test="${isModify}"><button type="button" class="btn btn-danger" id="hr-form-delete">삭제하기</button></c:if>
                    <button type="submit" class="btn btn-success">저장하기</button>
                </c:if>
            </div>
        </form>
    </div>
</div>
<script>
    (function () {
        'use strict';

        const modal = document.getElementById('hr-form-modal');
        const form = document.getElementById('hr-form');
        const enable = siemens.form.enable;
        const el = form.elements;

        el.team.addEventListener('change', sync);
        el.region.addEventListener('change', sync);
        sync();

        // 등록/수정창 입력창 disabled
        // 조회만 하는 사용자(Advanced)는 입력칸을 모두 막는다
        if (form.dataset.editable !== 'true') {
            Array.from(el).forEach(function (field) {
                if (field.tagName !== 'BUTTON') field.disabled = true;
            });
        }

        form.addEventListener('submit', async function (e) {
            e.preventDefault();
            if (!siemens.form.validate(form)) return;

            const data = siemens.converter.toJson(form);
            // 날짜는 yyyyMMdd 로 저장한다
            data.standbyOffStartDt = (data.standbyOffStartDt || '').replace(/-/g, '');
            data.standbyOffEndDt = (data.standbyOffEndDt || '').replace(/-/g, '');
            if ((data.standbyOffStartDt === '') !== (data.standbyOffEndDt === '')) {
                await siemens.alert('724 Off 설정 기간의 시작일과 종료일을 모두 선택하세요.');
                return;
            }
            // 비어 있는 값은 null 로 보낸다 (숫자 항목 idx, manager 포함)
            Object.keys(data).forEach(function (key) {
                if (data[key] === '') data[key] = null;
            });

            // 등록과 수정은 주소가 다르다: 등록할 때만 필수인 항목(Company, Team)을 서버가 구분해서 검사한다
            // 성공하면 완료 알림을 확인한 뒤 팝업을 닫고 목록을 다시 조회한다.
            // 실패(HTTP 400, JsonResponse 의 data 가 안내 문구)는 siemens.fetch 가 알림으로 띄우고 reject 하므로
            // try / catch 없이 await 한다 (실패하면 그 뒤의 줄은 실행되지 않는다)
            const url = data.idx ? '/admin/hr-table/update' : '/admin/hr-table/insert';

            await siemens.fetch.postJson(url, data);
            await siemens.alert(data.idx ? '사용자 수정이 완료되었습니다.' : '사용자 저장이 완료되었습니다.');
            await siemens.modal.close(modal, true);
        });

        const btnDelete = document.getElementById('hr-form-delete');
        if (btnDelete) {
            btnDelete.addEventListener('click', async function () {
                if (!await siemens.confirm('이 사용자를 삭제하시겠습니까?')) return;

                await siemens.fetch.postJson('/admin/hr-table/delete', { idx: Number(el.idx.value) });
                await siemens.alert('사용자를 삭제했습니다.');
                await siemens.modal.close(modal, true);
            });
        }

        // Team / Region 에 따라 고를 수 있는 항목을 맞춘다
        function sync() {
            const team = el.team.value;
            filterModality(el.mainModality, team);
            filterModality(el.subModality, team);
            enable(el.subModality, team === 'CSE');          // Sub Modality 는 CSE 만
            // Sub Region 은 고른 Region 에 속한 값이 있을 때만 (지금은 RE 의 대구 / 부산)
            const region = el.region.value;
            let hasSubRegion = false;
            el.subRegion.querySelectorAll('[data-region]').forEach(function (o) {
                o.hidden = o.disabled = o.dataset.region !== region;
                if (!o.disabled) hasSubRegion = true;
            });
            enable(el.subRegion, hasSubRegion);
        }

        // Team 에서 고를 수 없는 Modality 는 숨긴다 (Team 을 고르기 전에는 모두 숨김)
        function filterModality(select, team) {
            select.querySelectorAll('[data-team]').forEach(function (o) {
                o.hidden = o.disabled = team === '' || o.dataset.team.split(' ').indexOf(team) < 0;
            });
            const selected = select.selectedOptions[0];
            if (selected && selected.disabled) select.value = '';
        }
    })();
</script>
