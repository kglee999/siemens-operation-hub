<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- PM/TS 그룹 관리 엑셀 업로드 팝업 (CS Webtool adm/adm_pmts_excel_add.jsp).
     PmtsController 의 /admin/pmts/excel-upload-form 이 돌려주는 조각이고, 화면(pmts.jsp)에서 siemens.modal.open 으로 연다.
     CS Webtool 과 같이 업로드가 끝나면 완료 알림만 띄우고 팝업은 그대로 두며, 팝업이 닫히면 화면(pmts.jsp)이 open 의 onClose 콜백으로 목록을 다시 조회한다.
     업로드한 엑셀의 내용이 잘못됐으면(HTTP 400) 알림 없이 업로드 결과에 오류 목록(data: ["...", ...], 파일을 읽지 못한 경우는 문구 하나)이 나오고, 아무것도 저장되지 않는다. --%>
<div class="modal fade" id="pmts-excel-upload-modal" tabindex="-1" aria-labelledby="pmts-excel-upload-title" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <form class="modal-content" id="pmts-excel-upload-form">
            <div class="modal-header">
                <h5 class="modal-title" id="pmts-excel-upload-title">PM/TS 그룹 관리(DI) 엑셀 업로드
                    <small class="text-navy sub-line">PM/TS 그룹 관리(DI) 엑셀을 업로드 하실 수 있습니다.</small>
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-md-2"><span class="col-form-label">업로드 양식</span></div>
                    <div class="col-md-10"><a class="modal-link" href="<c:url value='/admin/pmts/excel-upload-sample'/>">다운로드</a></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-md-2"><label class="col-form-label" for="pmts-excel-upload-file">파일명</label></div>
                    <div class="col-md-10"><input type="file" class="form-control" name="excelFile" id="pmts-excel-upload-file" accept=".xlsx,.xls"></div>
                </div>
                <div class="row g-2 align-items-start">
                    <div class="col-md-2"><span class="col-form-label">업로드 결과</span></div>
                    <div class="col-md-10"><div class="upload-result" id="pmts-excel-upload-result"></div></div>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-success" id="pmts-excel-upload-submit">등록</button>
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
            </div>
        </form>
    </div>
</div>
<script>
    (function () {
        'use strict';

        const form = document.getElementById('pmts-excel-upload-form');
        const result = document.getElementById('pmts-excel-upload-result');

        // 업로드 결과에 오류 목록을 한 줄씩 보여 준다 (서버 값은 textContent 로 넣어 이스케이프)
        function showErrors(errors) {
            const title = Object.assign(document.createElement('p'), {
                className: 'text-danger fw-bold mb-1',
                textContent: '오류 ' + errors.length + '건: 아무것도 저장되지 않았습니다. 엑셀을 고친 뒤 다시 업로드하세요.'
            });
            const list = Object.assign(document.createElement('ol'), { className: 'text-danger mb-0 ps-4' });
            const error = errors.map(text => Object.assign(document.createElement('li'), { textContent: text }));
            list.append(...error);

            result.replaceChildren(title, list);
        }

        document.getElementById('pmts-excel-upload-submit').addEventListener('click', async function () {
            if (!form.elements.excelFile.value) {
                await siemens.alert('엑셀 파일을 입력해주세요.');
                return;
            }
            result.replaceChildren();

            try {
                await siemens.fetch.multipart('/admin/pmts/excel-upload', form, { handleError: false });
            } catch (err) {
                // 엑셀 내용 오류(HTTP 400)는 업로드 결과에 남긴다: data 가 목록이면 그대로, 문구 하나(파일을 읽지 못함)면 한 건으로.
                // 그 밖의 오류(세션 만료, 권한, 서버 오류)는 공통 처리
                const data = err.status === 400 && err.data ? err.data.data : null;
                if (Array.isArray(data) && data.length) showErrors(data);
                else if (typeof data === 'string' && data) showErrors([data]);
                else siemens.fetch.handleError(err);
                return;
            }
            result.textContent = '업로드가 완료되었습니다.';
            await siemens.alert('업로드가 완료되었습니다.');
        });
    })();
</script>
