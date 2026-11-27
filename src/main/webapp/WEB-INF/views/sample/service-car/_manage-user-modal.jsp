<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%-- 운행기록부 모달 (정적) --%>
<div class="modal fade" tabindex="-1" aria-labelledby="svcCarUserTitle" aria-hidden="true" id="svcManageUserModal">
    <div class="modal-dialog modal-dialog-centered">
        <form class="modal-content" id="svcCarUserForm" novalidate>
            <div class="modal-header">
                <h5 class="modal-title" id="svcCarUserTitle">처분/종료</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 align-items-center mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="svcUserCarNumber">차량번호</label></div>
                    <div class="col-sm-8">
                        <input type="text" class="form-control" id="svcUserCarNumber" value="12가 3456" disabled>
                    </div>
                </div>
                <div class="row g-2 align-items-center mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="svcUserCurrent">현재사용자</label></div>
                    <div class="col-sm-8">
                        <input type="text" class="form-control" id="svcUserCurrent" disabled
                              >
                    </div>
                </div>
                <div class="row g-2 align-items-center mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="svcUserStart">취득/개시일</label></div>
                    <div class="col-sm-8">
                        <div class="input-group">
                            <span class="input-group-text"><i class="bi bi-calendar3"></i></span>
                            <input type="date" class="form-control" id="svcUserStart" name="assgn_start_date">
                        </div>
                    </div>
                </div>
                <div class="row g-2 align-items-center">
                    <div class="col-sm-4"><label class="col-form-label" for="svcUserEnd">처분/종료일</label></div>
                    <div class="col-sm-8">
                        <div class="input-group has-validation">
                            <span class="input-group-text"><i class="bi bi-calendar3"></i></span>
                            <input type="date" class="form-control" id="svcUserEnd" name="assgn_end_date">
                            <div class="invalid-feedback">처분/종료일은 취득/개시일 이후여야 합니다.</div>
                        </div>
                    </div>
                </div>
            </div>
            <div class="modal-footer">
                <button type="submit" class="btn btn-success">종료일 수정</button>
                <button type="button" class="btn btn-danger" id="svcUserDelete">사용자 삭제</button>
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
            </div>
        </form>
    </div>
    </div>
