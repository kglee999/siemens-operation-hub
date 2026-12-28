<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 운행기록부 입력 팝업 (CS Webtool serviceCar/serviceCar_record_add.jsp). /service-car/record/form 이 돌려주는 조각.
     주행 전 계기판 거리는 차량이 처음 배정된 날(firstDay)에만 나온다. 저장 뒤에는 siemens.modal.close(팝업, true) 로 닫는다. --%>
<div class="modal" id="record-form-modal" tabindex="-1" aria-labelledby="record-form-title" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <form class="modal-content" id="record-form" novalidate>
            <input type="hidden" name="memberIdx" value="<c:out value='${record.memberIdx}'/>">
            <input type="hidden" name="useDate" value="<c:out value='${record.useDate}'/>">
            <div class="modal-header">
                <h5 class="modal-title" id="record-form-title">운행기록부 입력
                    <small class="text-navy sub-line">1 개월 전, 1 개월 후 데이터까지만 입력하실 수 있습니다.</small></h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 align-items-center mb-2">
                    <div class="col-sm-4"><span class="col-form-label">사용날짜</span></div>
                    <div class="col-sm-8"><p class="form-static"><c:out value="${useDateNm}"/></p></div>
                </div>
                <div class="row g-2 align-items-center mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="record-form-car-num">차량번호</label></div>
                    <div class="col-sm-8"><input type="text" class="form-control" id="record-form-car-num" value="<c:out value='${member.carNum}'/>" disabled></div>
                </div>
                <c:if test="${firstDay}">
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="record-form-before-panel-km">주행 전 계기판 거리(km)</label></div>
                    <div class="col-sm-8">
                        <input type="number" class="form-control" id="record-form-before-panel-km" name="beforePanelKm" value="<c:out value='${record.beforePanelKm}'/>" min="0" max="99999999" step="any">
                        <div class="invalid-feedback">0 이상의 숫자를 입력하세요.</div>
                    </div>
                </div>
                </c:if>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="record-form-work-km">출/퇴근용(km)</label></div>
                    <div class="col-sm-8">
                        <input type="number" class="form-control" id="record-form-work-km" name="workKm" value="<c:out value='${record.workKm}'/>" min="0" max="99999999" step="any">
                        <div class="invalid-feedback">0 이상의 숫자를 입력하세요.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="record-form-company-work-km">일반업무용(km)</label></div>
                    <div class="col-sm-8">
                        <input type="number" class="form-control" id="record-form-company-work-km" name="companyWorkKm" value="<c:out value='${record.companyWorkKm}'/>" min="0" max="99999999" step="any">
                        <div class="invalid-feedback">0 이상의 숫자를 입력하세요.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="record-form-personal-work-km">개인업무용(km)</label></div>
                    <div class="col-sm-8">
                        <input type="number" class="form-control" id="record-form-personal-work-km" name="personalWorkKm" value="<c:out value='${record.personalWorkKm}'/>" min="0" max="99999999" step="any">
                        <div class="invalid-feedback">0 이상의 숫자를 입력하세요.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="record-form-charge-kwh">전기차 충전량(kWh)</label></div>
                    <div class="col-sm-8">
                        <input type="number" class="form-control" id="record-form-charge-kwh" name="chargeKwh" value="<c:out value='${record.chargeKwh}'/>" min="0" max="99999999" step="0.01" placeholder="전기차일 경우에만 입력">
                        <div class="invalid-feedback">0 이상의 숫자를 소수 2자리까지 입력하세요.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-center">
                    <div class="col-sm-4"><label class="col-form-label" for="record-form-remark">비고</label></div>
                    <div class="col-sm-8"><input type="text" class="form-control" id="record-form-remark" name="remark" value="<c:out value='${record.remark}'/>" maxlength="200"></div>
                </div>
            </div>
            <div class="modal-footer">
                <button type="submit" class="btn btn-success">저장하기</button>
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
            </div>
        </form>
    </div>
</div>
<script>
    (function () {
        'use strict';

        const form = document.getElementById('record-form');

        form.addEventListener('submit', async function (e) {
            e.preventDefault();
            if (!siemens.form.validate(form)) return;

            // 비운 거리는 서버가 0 으로, 비운 충전량은 빈 값으로 저장한다
            const data = siemens.converter.toJson(form);
            Object.keys(data).forEach(function (key) {
                if (data[key] === '') data[key] = null;
            });

            await siemens.fetch.postJson('/service-car/record/save', data);
            await siemens.alert('입력이 완료되었습니다.');
            await siemens.modal.close(document.getElementById('record-form-modal'), true);
        });
    })();
</script>
