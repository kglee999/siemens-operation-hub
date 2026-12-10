<%@ page pageEncoding="UTF-8" %>
<%-- siemens.alert / siemens.confirm 이 쓰는 메시지 모달의 틀. include/head.jsp 가 모든 화면에 넣는다.
     <template> 라서 화면에는 보이지 않고, siemens.js 가 띄울 때마다 복사해서 쓴다 (alert 는 취소 버튼을 지운다).
     메시지는 스크립트가 .siemens-dialog-message 에 글자로 넣는다. --%>
<template id="siemens-message-modal">
    <div class="modal fade siemens-dialog" tabindex="-1" aria-modal="true">
        <div class="modal-dialog modal-dialog-centered modal-sm">
            <div class="modal-content">
                <div class="modal-body siemens-dialog-message"></div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-success" data-result="true">확인</button>
                    <button type="button" class="btn btn-default" data-result="false">취소</button>
                </div>
            </div>
        </div>
    </div>
</template>
