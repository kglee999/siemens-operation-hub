<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%-- CS Webtool adm/adm_pmts_excel_add.jsp 퍼블: PM/TS 그룹 관리(DI) 엑셀 업로드 모달 (정적). --%>
<div class="modal fade" id="pmtsExcelModal" tabindex="-1" aria-labelledby="pmtsExcelTitle" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <form class="modal-content" id="excelUploadForm">
            <div class="modal-header">
                <h5 class="modal-title" id="pmtsExcelTitle">PM/TS 그룹 관리(DI) 엑셀 업로드
                    <small class="text-navy sub-line">PM/TS 그룹 관리(DI) 엑셀을 업로드 하실 수 있습니다.</small>
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-md-2"><span class="col-form-label">업로드 양식</span></div>
                    <div class="col-md-10"><a class="modal-link" href="#">다운로드</a></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-md-2"><label class="col-form-label" for="pmts_excelFile">파일명</label></div>
                    <div class="col-md-10"><input type="file" class="form-control" name="excelFile" id="pmts_excelFile"></div>
                </div>
                <div class="row g-2 align-items-start">
                    <div class="col-md-2"><span class="col-form-label">업로드 결과</span></div>
                    <div class="col-md-10"><pre class="upload-result" id="pmtsUploadResult"></pre></div>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-success">등록</button>
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
            </div>
        </form>
    </div>
</div>
