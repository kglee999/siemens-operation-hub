<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%-- CS Webtool operation/hrData/form.jsp 퍼블: 사용자 정보 추가/수정 모달 (정적). --%>
<div class="modal fade" id="hrModal" tabindex="-1" aria-labelledby="hrModalTitle" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <form class="modal-content" id="hrDataAddForm" novalidate>
            <div class="modal-header">
                <h5 class="modal-title" id="hrModalTitle">사용자 정보 추가 <small class="text-navy">사용자 정보를 추가하실 수 있습니다.</small></h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="mCompany">Company</label></div>
                    <div class="col-8">
                        <select class="form-select" id="mCompany" name="company"><option>Siemens</option><option>Partner</option></select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="mTeam">Team</label></div>
                    <div class="col-8">
                        <select class="form-select" id="mTeam" name="team" required>
                            <option value="">선택</option><option>APP</option><option>CCC</option><option>CSE</option><option>Others</option>
                        </select>
                        <div class="invalid-feedback">Team 을 선택하세요.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="mPernr">Personnel No</label></div>
                    <div class="col-8">
                        <input type="text" class="form-control" id="mPernr" name="pernr" maxlength="8" placeholder="Personnel No" required>
                        <div class="invalid-feedback">사번을 입력하세요.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="mGid">GID</label></div>
                    <div class="col-8"><input type="text" class="form-control" id="mGid" name="gid" maxlength="10" placeholder="GID"></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="mName">Name(ENG)</label></div>
                    <div class="col-8"><input type="text" class="form-control" id="mName" name="name" maxlength="45" placeholder="Hong GilDong"></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="mKorName">이름(한글)</label></div>
                    <div class="col-8">
                        <input type="text" class="form-control" id="mKorName" name="kor_name" maxlength="45" placeholder="홍길동" required>
                        <div class="invalid-feedback">이름(한글)을 입력하세요.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="mMobile">Mobile</label></div>
                    <div class="col-8"><input type="text" class="form-control" id="mMobile" name="mobile" maxlength="45" placeholder="010-0000-0000"></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="mEmail">E-mail</label></div>
                    <div class="col-8"><input type="text" class="form-control" id="mEmail" name="email" maxlength="90" placeholder="gildong.hong@siemens-healthineers.com"></div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="mRole">Role</label></div>
                    <div class="col-8">
                        <select class="form-select" id="mRole" name="role" required><option value="">선택</option><option>Staff</option><option>Manager</option></select>
                        <div class="invalid-feedback">Role 을 선택하세요.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="mManager">Manager</label></div>
                    <div class="col-8">
                        <select class="form-select" id="mManager" name="manager"><option value="">선택 안함</option><option>박민수 (100402)</option></select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="mAccess">Access Level</label></div>
                    <div class="col-8">
                        <select class="form-select" id="mAccess" name="access_level"><option value="">선택</option><option selected>Basic</option><option>Advanced</option><option>Admin</option></select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="mRegion">Region</label></div>
                    <div class="col-8">
                        <select class="form-select" id="mRegion" name="region"><option value="">선택</option><option>RE</option><option>RW</option><option>SG</option></select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="mSubRegion">Sub Region</label></div>
                    <div class="col-8">
                        <select class="form-select" id="mSubRegion" name="sub_region"><option value="">선택</option><option>부산</option><option>대구</option></select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="mMainModality">Main Modality</label></div>
                    <div class="col-8">
                        <select class="form-select" id="mMainModality" name="main_modality"><option value="">선택</option><option>ATAX</option><option>CT</option><option>MI</option><option>MR</option></select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><label class="col-form-label" for="mSubModality">Sub Modality</label></div>
                    <div class="col-8">
                        <select class="form-select" id="mSubModality" name="sub_modality"><option value="">선택</option><option>CT</option><option>MR</option></select>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><span class="col-form-label">Status</span></div>
                    <div class="col-8">
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="status" id="mStatus1" value="1" checked><label class="form-check-label" for="mStatus1">On</label></div>
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="status" id="mStatus0" value="0"><label class="form-check-label" for="mStatus0">Hold</label></div>
                    </div>
                </div>
                <div class="row g-2 align-items-start mb-2">
                    <div class="col-4"><span class="col-form-label">724 Standby</span></div>
                    <div class="col-8">
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="standby_yn" id="mStandby1" value="1" checked><label class="form-check-label" for="mStandby1">On</label></div>
                        <div class="form-check form-check-inline"><input class="form-check-input" type="radio" name="standby_yn" id="mStandby0" value="0"><label class="form-check-label" for="mStandby0">Off</label></div>
                        <div class="guide-text">* On 선택 시, 비업무시간에 고객 전화를 받을 수 있습니다.</div>
                    </div>
                </div>
                <div class="row g-2 align-items-start">
                    <div class="col-4"><span class="col-form-label">724 Off 설정 기간</span></div>
                    <div class="col-8">
                        <div class="input-group">
                            <input type="date" class="form-control" name="standby_off_start_dt" aria-label="시작일">
                            <span class="input-group-text">~</span>
                            <input type="date" class="form-control" name="standby_off_end_dt" aria-label="종료일">
                        </div>
                        <div class="guide-text">* Off 설정 기간동안에는 비업무시간 고객 전화가 가지 않습니다.</div>
                        <div class="guide-text">* Off 설정 기간을 미래시간으로 설정해 놓을 경우, 해당 날짜동안 '724 Standby' 항목의 값이 Off로 변경되며, 설정 기간동안 724 CSE List에서 제외됩니다.</div>
                        <div class="guide-text">* 설정기간이 종료되면 '724 Standby' 항목이 On으로 reset되며, Off 설정 기간도 값없음으로 reset됩니다.</div>
                    </div>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
                <button type="button" class="btn btn-success">저장하기</button>
            </div>
        </form>
    </div>
</div>
