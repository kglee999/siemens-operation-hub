<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 운행기록부 엑셀 업로드 팝업 (CS Webtool serviceCar/serviceCar_record_excel_add.jsp). /service-car/record/excel-upload-form 이 돌려주는 조각.
     CS Webtool 과 같이 업로드가 끝나면 완료 알림, 저장하지 못한 행이 있으면 그 안내 알림을 띄우고 팝업을 닫는다.
     팝업이 닫히면 화면(record.jsp)이 목록을 다시 조회한다. 파일을 읽지 못하면(HTTP 400) 공통 알림이 나오고 팝업은 그대로다. --%>
<div class="modal fade" id="record-excel-upload-modal" tabindex="-1" aria-labelledby="record-excel-upload-title" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <form class="modal-content" id="record-excel-upload-form">
            <div class="modal-header">
                <h5 class="modal-title" id="record-excel-upload-title">운행기록부 엑셀 업로드
                    <small class="text-navy sub-line">운행기록부 엑셀을 업로드 하실 수 있습니다.</small>
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-md-2"><span class="col-form-label">업로드 양식</span></div>
                    <div class="col-md-10"><a class="modal-link" href="<c:url value='/service-car/record/excel-upload-sample'/>">다운로드</a></div>
                </div>
                <div class="row g-2 align-items-start">
                    <div class="col-md-2"><label class="col-form-label" for="record-excel-upload-file">파일명</label></div>
                    <div class="col-md-10"><input type="file" class="form-control" name="excelFile" id="record-excel-upload-file" accept=".xlsx,.xls"></div>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-success" id="record-excel-upload-submit">등록</button>
            </div>
        </form>
    </div>
</div>
<script>
    (function () {
        'use strict';

        const form = document.getElementById('record-excel-upload-form');

        document.getElementById('record-excel-upload-submit').addEventListener('click', async function () {
            if (!form.elements.excelFile.value) {
                await siemens.alert('엑셀 파일을 입력해주세요.');
                return;
            }

            // data: 저장하지 못한 행의 안내 문구 목록 (맞는 행은 저장됐다)
            const response = await siemens.fetch.multipart('/service-car/record/excel-upload', form);
            await siemens.alert('업로드가 완료되었습니다.');
            if (response.data.length) await siemens.alert(response.data.join('\n'));
            await siemens.modal.close(document.getElementById('record-excel-upload-modal'));
        });
    })();
</script>
