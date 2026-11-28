<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 스케쥴 등록/수정 모달 (My Schedule, Team Schedule 공용. 정적 퍼블: 저장하면 화면의 목록만 바뀐다).
     Team Schedule 은 <jsp:param name="team" value="Y"/> 로 포함하면 대상자(Name) 선택이 나온다.
     화면에서 쓰는 함수: scheduleModal.open(row 또는 { date }), scheduleModal.onSave = function (row, isNew) {}, scheduleModal.onDelete = function (row) {} --%>
<div class="modal fade" tabindex="-1" aria-labelledby="schedModalTitle" aria-hidden="true" id="schedModal">
    <div class="modal-dialog modal-dialog-centered modal-lg">
        <form class="modal-content sched-form" id="schedForm" novalidate>
            <div class="modal-header">
                <h5 class="modal-title" id="schedModalTitle">New Schedule</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>
            <div class="modal-body">
                <c:if test="${param.team eq 'Y'}">
                <div class="row g-2">
                    <div class="col-md-6">
                        <div class="row g-2 align-items-start mb-2">
                            <div class="col-4"><label class="col-form-label" for="schedName">Name</label></div>
                            <div class="col-8">
                                <select class="form-select" id="schedName" name="name" required>
                                    <option value="">선택</option>
                                    <option value="이기현" data-team="CSE" data-pernr="51559757">이기현 (CSE)</option>
                                    <option value="임준용" data-team="CSE" data-pernr="51559856">임준용 (CSE)</option>
                                    <option value="임훈진" data-team="CSE" data-pernr="51559351">임훈진 (CSE)</option>
                                    <option value="김윤식" data-team="CSE" data-pernr="51559311">김윤식 (CSE)</option>
                                    <option value="김명균" data-team="CSE" data-pernr="51551615">김명균 (CSE)</option>
                                    <option value="이정민" data-team="CSE" data-pernr="51559379">이정민 (CSE)</option>
                                    <option value="황승모" data-team="CSE" data-pernr="51559355">황승모 (CSE)</option>
                                    <option value="임항준" data-team="CSE" data-pernr="51559317">임항준 (CSE)</option>
                                    <option value="지석훈" data-team="CSE" data-pernr="51559656">지석훈 (CSE)</option>
                                    <option value="황석범" data-team="APP" data-pernr="51555199">황석범 (APP)</option>
                                    <option value="김현수" data-team="APP" data-pernr="51555511">김현수 (APP)</option>
                                    <option value="권양훈" data-team="APP" data-pernr="51559855">권양훈 (APP)</option>
                                </select>
                                <div class="invalid-feedback">대상자를 선택하세요.</div>
                            </div>
                        </div>
                    </div>
                </div>
                </c:if>
                <div class="row g-2">
                    <div class="col-md-6">
                        <div class="row g-2 align-items-start mb-2">
                            <div class="col-4"><label class="col-form-label" for="schedDate">Date</label></div>
                            <div class="col-8">
                                <input type="date" class="form-control" id="schedDate" name="date" required>
                                <div class="invalid-feedback">날짜를 입력하세요.</div>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <div class="row g-2 align-items-start mb-2">
                            <div class="col-4"><label class="col-form-label" for="schedStart">Time</label></div>
                            <div class="col-8">
                                <div class="input-group">
                                    <input type="time" class="form-control" id="schedStart" name="start" step="600" required aria-label="Start Time">
                                    <span class="input-group-text">~</span>
                                    <input type="time" class="form-control" id="schedEnd" name="end" step="600" required aria-label="End Time">
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <div class="row g-2 align-items-start mb-2">
                            <div class="col-4"><label class="col-form-label" for="schedWork">Work Type</label></div>
                            <div class="col-8">
                                <select class="form-select" id="schedWork" name="work" required>
                                    <option value="">선택</option>
                                    <option>Service</option>
                                    <option>Leave</option>
                                    <option>Compen</option>
                                    <option>Office</option>
                                    <option>Training</option>
                                    <option>OJT</option>
                                    <option>Mobile Work</option>
                                </select>
                                <div class="invalid-feedback">Work Type 을 선택하세요.</div>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <div class="row g-2 align-items-start mb-2">
                            <div class="col-4"><label class="col-form-label" for="schedService">Service</label></div>
                            <div class="col-8">
                                <select class="form-select" id="schedService" name="service" data-service-only>
                                    <option value="">선택</option>
                                    <option>Support</option>
                                    <option>Training</option>
                                    <option>RM</option>
                                    <option>UI</option>
                                    <option>PM</option>
                                    <option>Repair</option>
                                    <option>Installation</option>
                                    <option>VIP Visit</option>
                                    <option>Sales Support</option>
                                    <option>724 Standby</option>
                                    <option>Escalation</option>
                                </select>
                                <div class="invalid-feedback">Service 를 선택하세요.</div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="ln_solid"></div>
                <p class="guide-text">아래 항목은 Work Type 이 Service 일 때만 입력합니다.</p>

                <div class="row g-2">
                    <div class="col-md-6">
                        <div class="row g-2 align-items-center mb-2">
                            <div class="col-4"><label class="col-form-label" for="schedHospital">Hospital Name</label></div>
                            <div class="col-8"><input type="text" class="form-control" id="schedHospital" name="hospital" data-service-only></div>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <div class="row g-2 align-items-center mb-2">
                            <div class="col-4"><label class="col-form-label" for="schedEquip">Equipment Name</label></div>
                            <div class="col-8"><input type="text" class="form-control" id="schedEquip" name="equip" data-service-only></div>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <div class="row g-2 align-items-center mb-2">
                            <div class="col-4"><label class="col-form-label" for="schedFl">Functional Location</label></div>
                            <div class="col-8"><input type="text" class="form-control" id="schedFl" name="fl" data-service-only></div>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <div class="row g-2 align-items-center mb-2">
                            <div class="col-4"><label class="col-form-label" for="schedContract">Contract Status</label></div>
                            <div class="col-8">
                                <select class="form-select" id="schedContract" name="contract" data-service-only>
                                    <option value="">선택</option>
                                    <option>Contract</option>
                                    <option>Extended Warranty</option>
                                    <option>On Call</option>
                                </select>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <div class="row g-2 align-items-center mb-2">
                            <div class="col-4"><label class="col-form-label" for="schedNotiRel">Noti Release</label></div>
                            <div class="col-8">
                                <select class="form-select" id="schedNotiRel" name="notiRel" data-service-only>
                                    <option value="">선택</option>
                                    <option>노티있음</option>
                                    <option>노티요청</option>
                                </select>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <div class="row g-2 align-items-center mb-2">
                            <div class="col-4"><label class="col-form-label" for="schedNotiNo">Noti No.</label></div>
                            <div class="col-8"><input type="text" class="form-control" id="schedNotiNo" name="notiNo" maxlength="12" inputmode="numeric" data-service-only></div>
                        </div>
                    </div>
                </div>

                <div class="ln_solid"></div>

                <div class="row g-2">
                    <div class="col-md-12">
                        <div class="row g-2 align-items-start mb-2">
                            <div class="col-4 col-md-2"><label class="col-form-label" for="schedDesc">Description</label></div>
                            <div class="col-8 col-md-10"><textarea class="form-control" id="schedDesc" name="desc" rows="2" maxlength="200"></textarea></div>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <div class="row g-2 align-items-center mb-2">
                            <div class="col-4"><label class="col-form-label" for="schedMonitor">Real-time Monitor</label></div>
                            <div class="col-8">
                                <select class="form-select" id="schedMonitor" name="monitor">
                                    <option>등록</option>
                                    <option>숨김</option>
                                    <option>취소</option>
                                </select>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <div class="modal-footer">
                <button type="submit" class="btn btn-success">저장하기</button>
                <button type="button" class="btn btn-danger" id="schedDelete" hidden>삭제</button>
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
            </div>
        </form>
    </div>
</div>
<script>
    // 공통 스크립트(bootstrap, siemens.js)는 이 모달 뒤에 로드되므로 DOMContentLoaded 에서 연결한다.
    window.scheduleModal = { onSave: null, onDelete: null };
    document.addEventListener('DOMContentLoaded', function () {
        'use strict';

        const el = document.getElementById('schedModal');
        const form = document.getElementById('schedForm');
        const title = document.getElementById('schedModalTitle');
        const btnDelete = document.getElementById('schedDelete');
        let current = null;   // 수정 중인 행 (새 스케쥴이면 null)

        // Work Type 이 Service 일 때만 Service 관련 항목 입력
        function syncService() {
            const isService = form.elements.work.value === 'Service';
            siemens.form.enable(form.querySelectorAll('[data-service-only]'), isService);
            form.elements.service.required = isService;
        }
        form.elements.work.addEventListener('change', syncService);

        scheduleModal.open = function (row) {
            row = row || {};
            current = row.work ? row : null;
            form.reset();
            form.classList.remove('was-validated');
            Array.prototype.forEach.call(form.elements, function (f) {
                if (f.name && row[f.name] !== undefined) f.value = row[f.name];
            });
            if (!current && !form.elements.monitor.value) form.elements.monitor.value = '등록';
            syncService();
            // syncService 가 비운 값을 다시 채움
            if (current && current.work === 'Service') {
                form.querySelectorAll('[data-service-only]').forEach(function (f) { f.value = current[f.name] || ''; });
            }
            title.textContent = current ? 'Edit Schedule' : 'New Schedule';
            btnDelete.hidden = !current;
            bootstrap.Modal.getOrCreateInstance(el).show();
        };

        form.addEventListener('submit', function (e) {
            e.preventDefault();
            if (!siemens.form.validate(form)) return;
            const data = siemens.form.toObject(form);
            if (data.end <= data.start) { siemens.alert('End Time 은 Start Time 보다 늦어야 합니다.'); return; }
            if (form.elements.name) {
                const opt = form.elements.name.selectedOptions[0];
                data.team = opt.dataset.team;
                data.pernr = opt.dataset.pernr;
            }
            ['service', 'hospital', 'equip', 'fl', 'contract', 'notiRel', 'notiNo'].forEach(function (k) { if (data[k] === undefined) data[k] = ''; });
            const isNew = !current;
            let row = Object.assign(current || {}, data);
            bootstrap.Modal.getInstance(el).hide();
            if (scheduleModal.onSave) scheduleModal.onSave(row, isNew);
            siemens.toast('저장되었습니다.');
        });

        btnDelete.addEventListener('click', function () {
            siemens.confirm('스케쥴을 삭제하시겠습니까?', { okText: '삭제' }).then(function (ok) {
                if (!ok) return;
                bootstrap.Modal.getInstance(el).hide();
                if (scheduleModal.onDelete) scheduleModal.onDelete(current);
                siemens.toast('삭제되었습니다.');
            });
        });
    });
</script>
