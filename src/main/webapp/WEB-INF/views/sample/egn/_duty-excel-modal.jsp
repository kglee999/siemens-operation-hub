<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%-- CS Webtool operation/duty/excel_add.jsp 퍼블: 724 당직 관리 엑셀 업로드 모달 (정적). --%>
<div class="modal fade" id="dutyExcelModal" tabindex="-1" aria-labelledby="dutyExcelTitle" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-lg">
        <form class="modal-content" id="dutyExcelUploadForm">
            <div class="modal-header">
                <h5 class="modal-title" id="dutyExcelTitle">724 당직 관리 엑셀 업로드
                    <small class="text-navy sub-line">컬럼 순서 : 당직날짜(YYYYMMDD) / Region(SG, RW) / Modality(CT) / 엔지니어1 ~ 10 (첫 행은 제목)</small>
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-md-2"><span class="col-form-label">업로드 양식</span></div>
                    <div class="col-md-10"><a class="modal-link" href="#">다운로드</a></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-md-2"><label class="col-form-label" for="modal_excelFile">파일명</label></div>
                    <div class="col-md-10"><input type="file" class="form-control" name="excelFile" id="modal_excelFile"></div>
                </div>
                <div class="row g-2 align-items-start">
                    <div class="col-md-2"><span class="col-form-label">업로드 결과</span></div>
                    <div class="col-md-10"><pre class="upload-result" id="excelUploadResult"></pre></div>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-success">등록</button>
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
            </div>
        </form>
    </div>
</div>
