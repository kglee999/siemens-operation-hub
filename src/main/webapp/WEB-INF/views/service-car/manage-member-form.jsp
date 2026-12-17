<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 차량 사용자 처분/종료 팝업 (CS Webtool serviceCar/serviceCar_manage_user_add.jsp). /service-car/manage/member/form 이 돌려주는 조각.
     기간을 바꾸면 그 기간 밖의 운행기록이, 사용자를 삭제하면 그 사용자의 운행기록이 모두 삭제된다. --%>
<div class="modal fade" id="car-member-form-modal" tabindex="-1" aria-labelledby="car-member-form-title" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <form class="modal-content" id="car-member-form" novalidate>
            <input type="hidden" name="idx" value="<c:out value='${member.idx}'/>">
            <div class="modal-header">
                <h5 class="modal-title" id="car-member-form-title">처분/종료</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 align-items-center mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="car-member-form-car-num">차량번호</label></div>
                    <div class="col-sm-8"><input type="text" class="form-control" id="car-member-form-car-num" value="<c:out value='${member.carNum}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-center mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="car-member-form-user">현재사용자</label></div>
                    <div class="col-sm-8"><input type="text" class="form-control" id="car-member-form-user" value="<c:out value='${member.korName}'/> (<c:out value='${member.pernr}'/>)" disabled></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="car-member-form-start-date">취득/개시일</label></div>
                    <div class="col-sm-8">
                        <input type="date" class="form-control" id="car-member-form-start-date" name="startDate" value="<c:out value='${member.startDateInput}'/>" required>
                        <div class="invalid-feedback">취득/개시일을 선택하세요.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-start">
                    <div class="col-sm-4"><label class="col-form-label" for="car-member-form-end-date">처분/종료일</label></div>
                    <div class="col-sm-8">
                        <input type="date" class="form-control" id="car-member-form-end-date" name="endDate" value="<c:out value='${member.endDateInput}'/>" required>
                        <div class="invalid-feedback">처분/종료일을 선택하세요.</div>
                    </div>
                </div>
            </div>
            <div class="modal-footer">
                <button type="submit" class="btn btn-success">종료일 수정</button>
                <button type="button" class="btn btn-danger" id="car-member-form-delete">사용자 삭제</button>
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
            </div>
        </form>
    </div>
</div>
<script>
    (function () {
        'use strict';

        const modal = document.getElementById('car-member-form-modal');
        const form = document.getElementById('car-member-form');

        form.addEventListener('submit', async function (e) {
            e.preventDefault();
            if (!siemens.form.validate(form)) return;

            const data = siemens.converter.toJson(form);
            data.startDate = data.startDate.replace(/-/g, '');
            data.endDate = data.endDate.replace(/-/g, '');

            await siemens.fetch.postJson('/service-car/manage/member/update', data);
            await siemens.alert('저장이 완료되었습니다.');
            await siemens.modal.close(modal, true);
        });

        document.getElementById('car-member-form-delete').addEventListener('click', async function () {
            if (!await siemens.confirm('삭제하시겠습니까?')) return;

            await siemens.fetch.postJson('/service-car/manage/member/delete', { idx: Number(form.elements.idx.value) });
            await siemens.alert('사용자가 삭제되었습니다.');
            await siemens.modal.close(modal, true);
        });
    })();
</script>
