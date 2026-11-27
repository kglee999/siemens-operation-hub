<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%-- 운행기록부 모달 (정적) --%>
<div class="modal fade" tabindex="-1" aria-labelledby="svcRecordAddTitle" aria-hidden="true" id="svcRecordAddModal">
    <div class="modal-dialog modal-dialog-centered">
        <form class="modal-content" id="svcRecordAddForm" novalidate>
            <input type="hidden" name="use_date" value="20261024">
            <div class="modal-header">
                <h5 class="modal-title" id="svcRecordAddTitle">운행기록부 입력
                    <small class="text-navy">1 개월 전, 1 개월 후 데이터까지만 입력하실 수 있습니다.</small></h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 align-items-center mb-2">
                    <div class="col-sm-4"><label class="col-form-label">사용날짜</label></div>
                    <div class="col-sm-8"><p class="form-static" id="svcUseDateText">2026년 10월 24일 토요일</p></div>
                </div>
                <div class="row g-2 align-items-center mb-2">
                    <div class="col-sm-4"><label class="col-form-label" for="svcCarNumber">차량번호</label></div>
                    <div class="col-sm-8">
                        <input type="text" class="form-control" id="svcCarNumber" name="car_number"
                               value="12가 3456" readonly>
                    </div>
                </div>
                            <div class="modal-footer">
                <button type="submit" class="btn btn-success">저장하기</button>
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
            </div>
        </form>
    </div>
    </div>
