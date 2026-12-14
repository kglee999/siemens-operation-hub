<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Main DB 장비 상세 팝업 (조회만). 구성은 등록 / 수정 팝업(admin/hr-table-form.jsp)과 같고, 값은 입력칸에 넣고 모두 disabled 로 막는다.
     항목이 많아 한 줄에 두 항목씩 (라벨 col-4 = 130px 고정 + 값 col 이 남은 폭을 나눠 가짐, style.css 의 모달 .col-4 규칙) 넓은 팝업(modal-xl)에 놓는다.
     MainDbController 의 /snowflake/mainDb/form 이 돌려주는 조각이고, 화면(main-db.jsp)에서 siemens.modal.open 으로 연다.
     제목은 Snowflake 표시명이라 maint_* 컬럼이 "Warr ...", warr_* 컬럼이 "Maint ..." 로 보인다 (MainDb 참고) --%>
<div class="modal fade" id="main-db-form-modal" tabindex="-1" aria-labelledby="main-db-form-title" aria-hidden="true">
    <div class="modal-dialog modal-xl modal-dialog-centered modal-dialog-scrollable">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title" id="main-db-form-title">장비 정보 <small class="text-navy"><c:out value="${equipment.equipmentNo}"/></small></h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-equipment-no">Equipment No</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-equipment-no" value="<c:out value='${equipment.equipmentNo}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-equipment-name">Equipment Name</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-equipment-name" value="<c:out value='${equipment.equipmentName}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-serial-no">Serial No</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-serial-no" value="<c:out value='${equipment.serialNo}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-material-no">Material No</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-material-no" value="<c:out value='${equipment.materialNo}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-func-loc">Functional Location</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-func-loc" value="<c:out value='${equipment.funcLoc}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-bl">BL</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-bl" value="<c:out value='${equipment.bl}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-bl-sub">BL sub</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-bl-sub" value="<c:out value='${equipment.blSub}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-cs-region">CS Region</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-cs-region" value="<c:out value='${equipment.csRegion}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-area">Area</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-area" value="<c:out value='${equipment.area}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-country">Country</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-country" value="<c:out value='${equipment.country}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-end-user-no">End User No</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-end-user-no" value="<c:out value='${equipment.endUserNo}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-end-user-floc">End User FLOC</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-end-user-floc" value="<c:out value='${equipment.endUserFloc}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-end-user-floc-kr">End User FLOC KR</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-end-user-floc-kr" value="<c:out value='${equipment.endUserFlocKr}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-cse-1">1st CSE</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-cse-1" value="<c:out value='${equipment.cse1}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-cse-1-no">1st CSE No</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-cse-1-no" value="<c:out value='${equipment.cse1No}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-cse-2">2nd CSE</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-cse-2" value="<c:out value='${equipment.cse2}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-cse-2-no">2nd CSE No</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-cse-2-no" value="<c:out value='${equipment.cse2No}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-active">Active</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-active" value="<c:out value='${equipment.active}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-service-by">Service by</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-service-by" value="<c:out value='${equipment.serviceBy}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-application-by">Application By</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-application-by" value="<c:out value='${equipment.applicationBy}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-application-type">Application Type</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-application-type" value="<c:out value='${equipment.applicationType}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-contract-status">Contract Status</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-contract-status" value="<c:out value='${equipment.contractStatus}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-contract-type-1">Contract Type 1</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-contract-type-1" value="<c:out value='${equipment.contractType1}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-maint-start-date">Warr Start Date</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-maint-start-date" value="<c:out value='${equipment.maintStartDate}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-maint-end-date">Warr End Date</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-maint-end-date" value="<c:out value='${equipment.maintEndDate}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-mc-pm-qm-freq">WARR PM/QM Freq</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-mc-pm-qm-freq" value="<c:out value='${equipment.mcPmQmFreq}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-warr-start-date">Maint Start Date</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-warr-start-date" value="<c:out value='${equipment.warrStartDate}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-warr-end-date">Maint End Date</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-warr-end-date" value="<c:out value='${equipment.warrEndDate}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-warr-pm-qm-freq">MC PM/QM Freq</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-warr-pm-qm-freq" value="<c:out value='${equipment.warrPmQmFreq}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-eos-date">Eos Date</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-eos-date" value="<c:out value='${equipment.eosDate}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-iso-in-house-demo">ISO/In-House/Demo</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-iso-in-house-demo" value="<c:out value='${equipment.isoInHouseDemo}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-inst-noti-ihot">Inst Noti_IHOT</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-inst-noti-ihot" value="<c:out value='${equipment.instNotiIhot}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-inst-noti-sint">Inst Noti_SINT</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-inst-noti-sint" value="<c:out value='${equipment.instNotiSint}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-project-no">Project No</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-project-no" value="<c:out value='${equipment.projectNo}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-ssm">SSM</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-ssm" value="<c:out value='${equipment.ssm}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-vip">VIP</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-vip" value="<c:out value='${equipment.vip}'/>" disabled></div>
                </div>
                <div class="row g-2 align-items-start">
                    <div class="col-4"><label class="col-form-label" for="main-db-form-created-at">Created At</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-created-at" value="<c:out value='${equipment.createdAt}'/>" disabled></div>
                    <div class="col-4"><label class="col-form-label" for="main-db-form-updated-at">Updated At</label></div>
                    <div class="col"><input type="text" class="form-control" id="main-db-form-updated-at" value="<c:out value='${equipment.updatedAt}'/>" disabled></div>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
            </div>
        </div>
    </div>
</div>
