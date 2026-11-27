<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%-- 운행기록부 모달 (정적) --%>
<div class="modal fade" tabindex="-1" aria-labelledby="svcExcelTitle" aria-hidden="true" id="svcRecordExcelModal">
    <div class="modal-dialog modal-dialog-centered">
        <form class="modal-content" id="svcExcelForm" novalidate>
            <div class="modal-header">
                <h5 class="modal-title" id="svcExcelTitle">운행기록부 엑셀 업로드
                    <small class="text-navy">운행기록부 엑셀을 업로드 하실 수 있습니다.</small></h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <div id="svcExcelInput">
                    <div class="row g-2 align-items-center mb-2">
                        <div class="col-sm-4"><label class="col-form-label">업로드 양식</label></div>
                        <div class="col-sm-8">
                            <p class="form-static"><a href="#" id="svcExcelSample"><i class="bi bi-download"></i> 다운로드</a></p>
                        </div>
                    </div>
                    <div class="row g-2 align-items-start">
                        <div class="col-sm-4"><label class="col-form-label" for="svcExcelFile">파일명</label></div>
                        <div class="col-sm-8">
                            <input type="file" class="form-control" id="svcExcelFile" name="excelFile" accept=".xlsx,.xls" required>
                            <div class="invalid-feedback">엑셀 파일을 입력해주세요.</div>
                        </div>
                    </div>
                </div>
                <div id="svcExcelResult" hidden>
                    <p class="modal-result-title mt-0">업로드 결과</p>
                    <pre class="upload-result"></pre>
                </div>
            </div>
            <div class="modal-footer">
                <button type="submit" class="btn btn-success" id="svcExcelSubmit">등록</button>
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
            </div>
        </form>
    </div>
    </div>
