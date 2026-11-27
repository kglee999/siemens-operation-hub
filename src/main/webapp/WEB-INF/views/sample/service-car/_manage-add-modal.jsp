<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%-- 운행기록부 모달 (정적) --%>
<div class="modal fade" tabindex="-1" aria-labelledby="svcCarAddTitle" aria-hidden="true" id="svcManageAddModal">
    <div class="modal-dialog modal-dialog-centered">
        <form class="modal-content" id="svcCarAddForm" novalidate>
            <input type="hidden" name="empl_num">
            <div class="modal-header">
                <h5 class="modal-title" id="svcCarAddTitle">차량 등록</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="svcCarNumber">차량번호</label></div>
                    <div class="col-sm-8">
                        <input type="text" class="form-control" id="svcCarNumber" name="car_number" required
                               placeholder="차량번호를 입력하세요">
                        <div class="invalid-feedback">차량번호를 입력하세요.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="svcCarType">차종</label></div>
                    <div class="col-sm-8">
                        <input type="text" class="form-control" id="svcCarType" name="car_type" required
                               placeholder="차종을 입력하세요">
                        <div class="invalid-feedback">차종을 입력하세요.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-center mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="svcContractStart">계약기간</label></div>
                    <div class="col-sm-8">
                        <div class="input-group">
                            <input type="date" class="form-control" id="svcContractStart" name="contract_start_date">
                            <span class="input-group-text">~</span>
                            <input type="date" class="form-control" name="contract_end_date" aria-label="계약 종료일">
                        </div>
                    </div>
                </div>
                <div class="row g-2 align-items-center mb-2">
                    <div class="col-sm-4"><label class="col-form-label">차량구분</label></div>
                    <div class="col-sm-8">
                        <div class="form-check form-check-inline">
                            <input class="form-check-input" type="radio" name="car_own" id="svcCarOwnC" value="C"
                                  >
                            <label class="form-check-label" for="svcCarOwnC">회사</label>
                        </div>
                        <div class="form-check form-check-inline">
                            <input class="form-check-input" type="radio" name="car_own" id="svcCarOwnP" value="P"
                                  >
                            <label class="form-check-label" for="svcCarOwnP">개인</label>
                        </div>
                    </div>
                </div>
                <div class="row g-2 align-items-center">
                    <div class="col-sm-4"><label class="col-form-label">입력제한(1개월)</label></div>
                    <div class="col-sm-8">
                        <div class="form-check form-check-inline">
                            <input class="form-check-input" type="radio" name="limit_yn" id="svcLimitY" value="Y"
                                  >
                            <label class="form-check-label" for="svcLimitY">제한</label>
                        </div>
                        <div class="form-check form-check-inline">
                            <input class="form-check-input" type="radio" name="limit_yn" id="svcLimitN" value="N"
                                  >
                            <label class="form-check-label" for="svcLimitN">미제한</label>
                        </div>
                    </div>
                </div>

                <div class="ln_solid"></div>

                <div class="row g-2 align-items-start mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="svcEgnNm">사용자 검색</label></div>
                    <div class="col-sm-4">
                        <input type="text" class="form-control" id="svcEgnNm" name="egn_nm" placeholder="이름 또는 사번" autocomplete="off">
                        <div class="invalid-feedback">사용자가 확인되지 않았습니다.</div>
                    </div>
                    <div class="col-sm-2"><button type="button" class="btn btn-success w-100" id="svcUserSearch">검색</button></div>
                    <div class="col-sm-2"><span class="col-form-label d-block check-status text-danger" id="svcUserStatus">미확인</span></div>
                </div>
                <div class="row g-2 align-items-center">
                    <div class="col-sm-4"><label class="col-form-label" for="svcAssgnStart">취득/개시일</label></div>
                    <div class="col-sm-8">
                        <div class="input-group">
                            <span class="input-group-text"><i class="bi bi-calendar3"></i></span>
                            <input type="date" class="form-control" id="svcAssgnStart" name="assgn_start_date" value="2026-10-24">
                        </div>
                    </div>
                </div>
                <p class="form-text mb-0">샘플 사용자: 홍길동(E10012), 김민준(E10231), 이서연(E10544), 박지훈(E10388), 최유진(E10790)</p>
            </div>
            <div class="modal-footer">
                <button type="submit" class="btn btn-success">등록하기</button>
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
            </div>
        </form>
    </div>
    </div>
