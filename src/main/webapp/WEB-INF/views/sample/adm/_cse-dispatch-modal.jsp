<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%-- CS Webtool dispatch/list.jsp 의 장비 선택 팝업 (Functional Location / Serial No 중복 시 표시). 정적. --%>
<div class="modal fade" id="searchResultModal" tabindex="-1" aria-labelledby="searchResultTitle" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title" id="searchResultTitle">장비 선택 <small class="text-navy">장비를 선택하시면 병원명이 자동으로 입력됩니다.</small></h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <table class="table table-bordered cse-modal-table" id="dispatchModalList"></table>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
            </div>
        </div>
    </div>
</div>
