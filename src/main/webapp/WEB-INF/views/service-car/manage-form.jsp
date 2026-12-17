<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 차량 등록 / 수정 팝업 (CS Webtool serviceCar/serviceCar_manage_add.jsp). /service-car/manage/form 이 돌려주는 조각.
     car 가 있으면 수정이고 삭제 버튼이 나온다. 사용자를 검색해 확인한 뒤 저장하면 그 사용자를 새로 배정한다.
     저장 / 삭제 뒤에는 siemens.modal.close(팝업, true) 로 닫고, 화면이 목록을 다시 조회한다. --%>
<c:set var="isModify" value="${not empty car}"/>
<div class="modal fade" id="car-form-modal" tabindex="-1" aria-labelledby="car-form-title" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <form class="modal-content" id="car-form" novalidate>
            <input type="hidden" name="idx" value="<c:out value='${car.idx}'/>">
            <%-- 검색으로 확인한 사용자의 사번 --%>
            <input type="hidden" name="pernr" value="">
            <div class="modal-header">
                <h5 class="modal-title" id="car-form-title">차량 ${isModify ? '수정' : '등록'}</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="car-form-car-num">차량번호</label></div>
                    <div class="col-sm-8">
                        <input type="text" class="form-control" id="car-form-car-num" name="carNum" value="<c:out value='${car.carNum}'/>" maxlength="20" required placeholder="차량번호를 입력하세요">
                        <div class="invalid-feedback">차량번호를 입력하세요.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="car-form-car-type">차종</label></div>
                    <div class="col-sm-8">
                        <input type="text" class="form-control" id="car-form-car-type" name="carType" value="<c:out value='${car.carType}'/>" maxlength="50" required placeholder="차종을 입력하세요">
                        <div class="invalid-feedback">차종을 입력하세요.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="car-form-contract-start-date">계약기간</label></div>
                    <div class="col-sm-8">
                        <div class="input-group has-validation">
                            <input type="date" class="form-control" id="car-form-contract-start-date" name="contractStartDate" value="<c:out value='${isModify ? car.contractStartDateInput : today}'/>" required>
                            <span class="input-group-text">~</span>
                            <input type="date" class="form-control" id="car-form-contract-end-date" name="contractEndDate" value="<c:out value='${isModify ? car.contractEndDateInput : today}'/>" required aria-label="계약 종료일">
                            <div class="invalid-feedback">계약기간을 선택하세요.</div>
                        </div>
                    </div>
                </div>
                <div class="row g-2 align-items-center mb-2">
                    <div class="col-sm-4"><label class="col-form-label">차량구분</label></div>
                    <div class="col-sm-8">
                        <c:forEach var="o" items="${ownerList}" varStatus="s">
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="owner" id="car-form-owner-${s.index}" value="<c:out value='${o.code}'/>" ${o.code eq car.owner or (empty car.owner and s.first) ? 'checked' : ''}>
                                <label class="form-check-label" for="car-form-owner-${s.index}"><c:out value="${o.name}"/></label>
                            </div>
                        </c:forEach>
                    </div>
                </div>
                <div class="row g-2 align-items-center">
                    <div class="col-sm-4"><label class="col-form-label">입력제한(1개월)</label></div>
                    <div class="col-sm-8">
                        <div class="form-check form-check-inline">
                            <input class="form-check-input" type="radio" name="limitYn" id="car-form-limit-yn-1" value="1" ${isModify and car.limitYn ne 1 ? '' : 'checked'}>
                            <label class="form-check-label" for="car-form-limit-yn-1">제한</label>
                        </div>
                        <div class="form-check form-check-inline">
                            <input class="form-check-input" type="radio" name="limitYn" id="car-form-limit-yn-0" value="0" ${isModify and car.limitYn ne 1 ? 'checked' : ''}>
                            <label class="form-check-label" for="car-form-limit-yn-0">미제한</label>
                        </div>
                    </div>
                </div>

                <div class="ln_solid"></div>

                <div class="row g-2 align-items-start mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="car-form-keyword">사용자 검색</label></div>
                    <div class="col-sm-4"><input type="text" class="form-control" id="car-form-keyword" name="keyword" placeholder="이름 또는 사번" autocomplete="off"></div>
                    <div class="col-sm-2"><button type="button" class="btn btn-success w-100" id="car-form-user-search">검색</button></div>
                    <div class="col-sm-2"><span class="col-form-label d-block text-danger" id="car-form-user-status">미확인</span></div>
                </div>
                <div class="row g-2 align-items-center">
                    <div class="col-sm-4"><label class="col-form-label" for="car-form-start-date">취득/개시일</label></div>
                    <div class="col-sm-8"><input type="date" class="form-control" id="car-form-start-date" name="startDate" value="<c:out value='${today}'/>"></div>
                </div>
            </div>
            <div class="modal-footer">
                <button type="submit" class="btn btn-success">${isModify ? '수정하기' : '등록하기'}</button>
                <c:if test="${isModify}"><button type="button" class="btn btn-danger" id="car-form-delete">차량정보 삭제</button></c:if>
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
            </div>
        </form>
    </div>
</div>
<script>
    (function () {
        'use strict';

        const modal = document.getElementById('car-form-modal');
        const form = document.getElementById('car-form');
        const el = form.elements;
        const userStatus = document.getElementById('car-form-user-status');

        // 확인한 사용자의 사번을 넣는다 (빈 값이면 미확인)
        function setUser(pernr) {
            el.pernr.value = pernr;
            userStatus.textContent = pernr ? '확인완료' : '미확인';
            userStatus.classList.toggle('text-danger', !pernr);
            userStatus.classList.toggle('text-primary', !!pernr);
        }

        // 이름 또는 사번으로 사용자를 확인한다. 없거나 동명이인이면 siemens.fetch 가 알리고 미확인으로 남는다
        async function searchUser() {
            const keyword = el.keyword.value.trim();
            setUser('');
            if (!keyword) {
                await siemens.alert('사용자명을 입력해주세요.');
                return;
            }
            const response = await siemens.fetch.get('/service-car/manage/user', { keyword: keyword });
            // 조회하는 동안 검색어를 바꿨으면 그 결과는 쓰지 않는다
            if (el.keyword.value.trim() !== keyword) return;
            setUser(response.data.pernr);
            await siemens.alert('사용자가 확인되었습니다.');
        }

        document.getElementById('car-form-user-search').addEventListener('click', searchUser);
        siemens.form.onEnter(el.keyword, searchUser);
        // 확인한 뒤 검색어를 바꾸면 다시 확인해야 한다
        el.keyword.addEventListener('input', function () { setUser(''); });

        form.addEventListener('submit', async function (e) {
            e.preventDefault();
            if (!siemens.form.validate(form)) return;
            if (el.keyword.value.trim() && !el.pernr.value) {
                await siemens.alert('사용자가 확인되지 않았습니다.');
                el.keyword.focus();
                return;
            }

            const data = siemens.converter.toJson(form);
            delete data.keyword;
            // 날짜는 yyyyMMdd 로 저장한다
            ['contractStartDate', 'contractEndDate', 'startDate'].forEach(function (key) {
                data[key] = (data[key] || '').replace(/-/g, '');
            });
            Object.keys(data).forEach(function (key) {
                if (data[key] === '') data[key] = null;
            });

            await siemens.fetch.postJson(data.idx ? '/service-car/manage/update' : '/service-car/manage/insert', data);
            await siemens.alert(data.idx ? '차량이 수정되었습니다.' : '차량이 추가되었습니다.');
            await siemens.modal.close(modal, true);
        });

        const btnDelete = document.getElementById('car-form-delete');
        if (btnDelete) {
            btnDelete.addEventListener('click', async function () {
                if (!await siemens.confirm('삭제하시겠습니까?')) return;

                await siemens.fetch.postJson('/service-car/manage/delete', { idx: Number(el.idx.value) });
                await siemens.alert('차량이 삭제되었습니다.');
                await siemens.modal.close(modal, true);
            });
        }
    })();
</script>
