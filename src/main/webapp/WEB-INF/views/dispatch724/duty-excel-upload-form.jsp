<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<div class="modal fade" id="duty-excel-upload-modal" tabindex="-1" aria-labelledby="duty-excel-upload-title" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-lg">
        <form class="modal-content" id="duty-excel-upload-form">
            <div class="modal-header">
                <h5 class="modal-title" id="duty-excel-upload-title">724 당직 관리 엑셀 업로드
                    <small class="text-navy sub-line">컬럼 순서 : 당직날짜(YYYYMMDD) / Region(SG, RW) / Modality(CT) / 엔지니어1 ~ 10 (첫 행은 제목)</small>
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-md-2"><span class="col-form-label">업로드 양식</span></div>
                    <div class="col-md-10"><a class="modal-link" href="<c:url value='/dispatch724/duty/excel-upload-sample'/>">다운로드</a></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-md-2"><label class="col-form-label" for="duty-excel-upload-file">파일명</label></div>
                    <div class="col-md-10"><input type="file" class="form-control" name="excelFile" id="duty-excel-upload-file" accept=".xlsx,.xls"></div>
                </div>
                <div class="row g-2 align-items-start">
                    <div class="col-md-2"><span class="col-form-label">업로드 결과</span></div>
                    <div class="col-md-10"><div class="upload-result" id="duty-excel-upload-result"></div></div>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-success" id="duty-excel-upload-submit">등록</button>
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
            </div>
        </form>
    </div>
</div>
<script>
    (function () {
        'use strict';

        const form = document.getElementById('duty-excel-upload-form');
        const result = document.getElementById('duty-excel-upload-result');

        // 업로드 결과에 오류 목록을 한 줄씩 보여 준다 (서버 값은 textContent 로 넣어 이스케이프)
        function showErrors(errors) {
            const title = Object.assign(document.createElement('p'), {
                className: 'text-danger fw-bold mb-1',
                textContent: '오류 ' + errors.length + '건: 아무것도 저장되지 않았습니다. 엑셀을 고친 뒤 다시 업로드하세요.'
            });
            const list = Object.assign(document.createElement('ol'), { className: 'text-danger mb-0 ps-4' });
            list.append(...errors.map(text => Object.assign(document.createElement('li'), { textContent: text })));

            result.replaceChildren(title, list);
        }

        document.getElementById('duty-excel-upload-submit').addEventListener('click', async function () {
            if (!form.elements.excelFile.value) {
                await siemens.alert('엑셀 파일을 입력해주세요.');
                return;
            }
            result.replaceChildren();

            try {
                await siemens.fetch.multipart('/dispatch724/duty/excel-upload', form, { handleError: false });

            } catch (err) {
                // 엑셀 내용 오류(HTTP 400)는 업로드 결과에 남기고, 그 밖의 오류(세션 만료, 권한, 서버 오류)는 공통 처리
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
