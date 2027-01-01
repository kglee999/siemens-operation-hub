<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c"      uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%-- 스케쥴 등록 / 수정 팝업 (My Schedule).
     항목마다 data-show 에 표시 조건의 이름을 적고, 스크립트의 SHOW 가 그 조건을 정한다. 조건은 Work Type, 팀, 고른 Service 의 규칙
     (ScheduleType 의 formOption, 컨트롤러가 폼의 data-rules 에 JSON 으로 넣는다)과 앞 항목의 선택으로 정해진다.
     숨긴 항목의 입력은 꺼(disabled) 두므로 확인 표와 저장 값에서 빠진다. --%>
<c:set var="isModify" value="${not empty schedule.idx}"/>
<div class="modal" id="my-schedule-form-modal" tabindex="-1" aria-labelledby="my-schedule-form-title" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-dialog-scrollable modal-lg">
        <form class="modal-content sched-form" id="my-schedule-form" data-rules="<c:out value='${rulesJson}'/>" data-schedule="<c:out value='${scheduleJson}'/>" novalidate>
            <input type="hidden" name="idx" value="<c:out value='${schedule.idx}'/>">
            <div class="modal-header">
                <h5 class="modal-title" id="my-schedule-form-title">${isModify ? 'Edit Schedule' : 'New Schedule'}</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>

            <div class="modal-body">
                <%-- 1) Schedule Period: One Day 는 날짜를 고르지 않고, Long-term 만 Start Date / End Date 를 고른다 --%>
                <div class="sched-row">
                    <div class="sched-label">Schedule Period</div>
                    <div class="sched-field">
                        <div class="siemens-radio">
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="dateType" id="my-schedule-form-date-type-0" value="0" ${schedule.dateType ne 1 ? 'checked' : ''}>
                                <label class="form-check-label" for="my-schedule-form-date-type-0">One Day</label>
                            </div>
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="dateType" id="my-schedule-form-date-type-1" value="1" ${schedule.dateType eq 1 ? 'checked' : ''}>
                                <label class="form-check-label" for="my-schedule-form-date-type-1">Long-term</label>
                            </div>
                        </div>
                        <div class="sched-period mt-2">
                            <%-- Start Date / End Date: 한 줄에 하나씩 --%>
                            <div class="sched-period-item" data-show="long">
                                <label for="my-schedule-form-start-date">Start Date</label>
                                <input type="date" class="form-control" id="my-schedule-form-start-date" name="startDate" value="<c:out value='${schedule.startDateInput}'/>" required>
                            </div>
                            <div class="sched-period-item" data-show="long">
                                <label for="my-schedule-form-end-date">End Date</label>
                                <input type="date" class="form-control" id="my-schedule-form-end-date" name="endDate" value="<c:out value='${schedule.endDateInput}'/>" required>
                            </div>
                        </div>
                    </div>
                </div>

                <%-- 2) Schedule Type (Work Type) --%>
                <div class="sched-row">
                    <div class="sched-label">Schedule Type</div>
                    <div class="sched-field">
                        <div class="siemens-radio">
                            <c:forEach var="item" items="${workTypeList}">
                                <div class="form-check form-check-inline">
                                    <input class="form-check-input" type="radio" name="workType" id="my-schedule-form-work-type-${item.code}" value="${item.code}" ${item.code eq schedule.workType ? 'checked' : ''} required>
                                    <label class="form-check-label" for="my-schedule-form-work-type-${item.code}"><c:out value="${item.name}"/></label>
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                </div>

                <%-- 3) Service: Work Type 이 Service 일 때. 목록은 담당자 팀(CSE / APP)의 것 --%>
                <div class="sched-row" data-show="service">
                    <div class="sched-label">Service</div>
                    <div class="sched-field">
                        <div class="siemens-radio">
                            <c:forEach var="item" items="${serviceList}">
                                <div class="form-check form-check-inline">
                                    <input class="form-check-input" type="radio" name="service" id="my-schedule-form-service-${item.code}" value="${item.code}" ${item.code eq schedule.service ? 'checked' : ''} required>
                                    <label class="form-check-label" for="my-schedule-form-service-${item.code}"><c:out value="${item.name}"/></label>
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                </div>

                <%-- Mobile Work: 일하는 장소 --%>
                <div class="sched-row" data-show="location">
                    <div class="sched-label"><label for="my-schedule-form-location">Location</label></div>
                    <div class="sched-field">
                        <input type="text" class="form-control" id="my-schedule-form-location" name="location" maxlength="200" placeholder="일하는 장소를 입력해 주세요." value="<c:out value='${schedule.location}'/>" required>
                    </div>
                </div>

                <%-- Standby / 통화연결: CSE 팀은 모든 스케쥴에서 묻는다. 그 밖의 팀은 Standby 는 Mobile Work, 통화연결은 Service 가 아닐 때만 --%>
                <div class="sched-row" data-show="standBy">
                    <div class="sched-label">Standby</div>
                    <div class="sched-field">
                        <div class="siemens-radio">
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="standBy" id="my-schedule-form-stand-by-1" value="1" ${schedule.standBy eq 1 ? 'checked' : ''}>
                                <label class="form-check-label" for="my-schedule-form-stand-by-1">Standby</label>
                            </div>
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="standBy" id="my-schedule-form-stand-by-2" value="2" ${schedule.standBy eq 2 ? 'checked' : ''}>
                                <label class="form-check-label" for="my-schedule-form-stand-by-2">Non-Standby</label>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="sched-row" data-show="callAvailable">
                    <div class="sched-label">통화연결</div>
                    <div class="sched-field">
                        <div class="siemens-radio">
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="callAvailable" id="my-schedule-form-call-1" value="1" ${schedule.callAvailable eq 1 ? 'checked' : ''}>
                                <label class="form-check-label" for="my-schedule-form-call-1">가능</label>
                            </div>
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="callAvailable" id="my-schedule-form-call-2" value="2" ${schedule.callAvailable eq 2 ? 'checked' : ''}>
                                <label class="form-check-label" for="my-schedule-form-call-2">불가</label>
                            </div>
                        </div>
                    </div>
                </div>

                <%-- Time Selection: 시(00~23) / 분(5분 단위). 저장할 때 data-time 별로 HHmm 으로 합쳐 travelTo / arrivalTo / startTime / endTime 에 넣는다.
                     Travel to / Arrival 은 CSE 팀이 Service 를 골랐을 때 (724 Standby 제외) --%>
                <div class="sched-row">
                    <div class="sched-label">Time Selection</div>
                    <div class="sched-field">
                        <%-- Travel to Time --%>
                        <div class="sched-time" data-show="travel">
                            <span class="sched-time-label">Travel to Time</span>
                            <select class="form-select" data-time="travelTo" data-part="hour" aria-label="Travel to Time 시">
                                <option value="">HH</option>
                                <c:forEach var="hour" begin="0" end="23">
                                    <option><fmt:formatNumber value="${hour}" minIntegerDigits="2"/></option>
                                </c:forEach>
                            </select>
                            <span>:</span>
                            <select class="form-select" data-time="travelTo" data-part="minute" aria-label="Travel to Time 분">
                                <option value="">MM</option>
                                <c:forEach var="min" begin="0" end="55" step="5">
                                    <option><fmt:formatNumber value="${min}" minIntegerDigits="2"/></option>
                                </c:forEach>
                            </select>
                        </div>

                        <%-- Arrival Time --%>
                        <div class="sched-time" data-show="travel">
                            <span class="sched-time-label">Arrival Time</span>
                            <select class="form-select" data-time="arrivalTo" data-part="hour" aria-label="Arrival Time 시">
                                <option value="">HH</option>
                                <c:forEach var="hour" begin="0" end="23">
                                    <option><fmt:formatNumber value="${hour}" minIntegerDigits="2"/></option>
                                </c:forEach>
                            </select>
                            <span>:</span>
                            <select class="form-select" data-time="arrivalTo" data-part="minute" aria-label="Arrival Time 분">
                                <option value="">MM</option>
                                <c:forEach var="min" begin="0" end="55" step="5">
                                    <option><fmt:formatNumber value="${min}" minIntegerDigits="2"/></option>
                                </c:forEach>
                            </select>
                        </div>

                        <%-- Start Time --%>
                        <div class="sched-time">
                            <span class="sched-time-label">Start Time</span>
                            <select class="form-select" data-time="startTime" data-part="hour" aria-label="Start Time 시">
                                <option value="">HH</option>
                                <c:forEach var="hour" begin="0" end="23">
                                    <option><fmt:formatNumber value="${hour}" minIntegerDigits="2"/></option>
                                </c:forEach>
                            </select>
                            <span>:</span>
                            <select class="form-select" data-time="startTime" data-part="minute" aria-label="Start Time 분">
                                <option value="">MM</option>
                                <c:forEach var="min" begin="0" end="55" step="5">
                                    <option><fmt:formatNumber value="${min}" minIntegerDigits="2"/></option>
                                </c:forEach>
                            </select>
                        </div>

                        <%-- End Time --%>
                        <div class="sched-time">
                            <span class="sched-time-label">End Time</span>
                            <select class="form-select" data-time="endTime" data-part="hour" aria-label="End Time 시">
                                <option value="">HH</option>
                                <c:forEach var="hour" begin="0" end="23">
                                    <option><fmt:formatNumber value="${hour}" minIntegerDigits="2"/></option>
                                </c:forEach>
                            </select>
                            <span>:</span>
                            <select class="form-select" data-time="endTime" data-part="minute" aria-label="End Time 분">
                                <option value="">MM</option>
                                <c:forEach var="min" begin="0" end="55" step="5">
                                    <option><fmt:formatNumber value="${min}" minIntegerDigits="2"/></option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>
                </div>

                <%-- System Information: 장비가 있는 Service 만. Functional Location / Serial No 로 검색해 장비를 고르고,
                     Dummy 를 허용하는 Service(Installation, Relocation, CDV/Uplift, Initial Training)는 병원명 / 장비명을 직접 입력할 수 있다 --%>
                <div class="sched-row" id="my-schedule-form-equip" data-show="equip">
                    <div class="sched-label">System Information</div>
                    <div class="sched-field">
                        <div class="siemens-radio sched-radio-compact mb-2">
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="searchType" id="my-schedule-form-search-type-func-loc" value="FUNC_LOC" ${empty schedule.searchType or schedule.searchType eq 'FUNC_LOC' ? 'checked' : ''}>
                                <label class="form-check-label" for="my-schedule-form-search-type-func-loc">Functional Location</label>
                            </div>
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="searchType" id="my-schedule-form-search-type-serial-no" value="SERIAL_NO" ${schedule.searchType eq 'SERIAL_NO' ? 'checked' : ''}>
                                <label class="form-check-label" for="my-schedule-form-search-type-serial-no">Serial No</label>
                            </div>
                            <div class="form-check form-check-inline" data-show="dummyToggle">
                                <input class="form-check-input" type="radio" name="searchType" id="my-schedule-form-search-type-dummy" value="DUMMY" ${schedule.searchType eq 'DUMMY' ? 'checked' : ''}>
                                <label class="form-check-label" for="my-schedule-form-search-type-dummy">Dummy (직접 입력)</label>
                            </div>
                        </div>

                        <%-- 장비 검색 (Dummy 가 아닐 때) --%>
                        <div data-show="equipSearch">
                            <div class="sched-inline mb-3">
                                <%-- Functional Location 은 앞에 728- 을 붙여 보여 준다 (화면 표시만, 값에는 넣지 않는다) --%>
                                <div class="input-group sched-search-key">
                                    <span class="input-group-text equip-prefix">728-</span>
                                    <input type="text" class="form-control" id="my-schedule-form-search-key" name="searchKey" maxlength="20" autocomplete="off" placeholder="6자리 숫자" aria-label="검색어" value="<c:out value='${schedule.searchKey}'/>">
                                </div>
                                <button type="button" class="btn btn-success equip-search">Search</button>
                            </div>
                            <%-- 검색 결과: 검색하면 siemens-equipment.js 가 줄을 그린다. 없으면 안내 문구 --%>
                            <div class="scroll-box sched-equip-result mb-2">
                                <table class="table jambo_table">
                                    <thead>
                                    <tr><th>End User FLOC KR</th><th>Equipment Name</th><th>Serial No</th><th>Contract Status</th><th>Application Type</th><th>Check</th></tr>
                                    </thead>
                                    <tbody class="equip-list"><tr><td colspan="6">검색된 장비가 없습니다.</td></tr></tbody>
                                </table>
                            </div>
                        </div>

                        <%-- Dummy 직접 입력 --%>
                        <div class="sched-dummy" data-show="dummy">
                            <input type="text" class="form-control" name="hospitalName" maxlength="200" placeholder="Hospital Name" aria-label="Hospital Name" value="<c:out value='${schedule.hospitalName}'/>" required>
                            <input type="text" class="form-control" name="equipmentName" maxlength="200" placeholder="Equipment Name" aria-label="Equipment Name" value="<c:out value='${schedule.equipmentName}'/>" required>
                        </div>

                        <%-- CS Sales 승인: 승인을 받는 Service 에서 On Call 장비를 고르면 보인다.
                             이름을 고르면 승인(csSalesApprovalYn 1), 미승인을 고르면 2. 다른 장비를 고르면 값을 비운다 --%>
                        <div class="sched-sub sched-cs-sales" id="my-schedule-form-cs-sales" data-show="csSales">
                            <p class="guide-text mb-1">해당 장비의 계약 상태는 "On Call"입니다.<br>CS Sales 승인을 받았다면 담당자를 선택해 주세요.</p>
                            <input type="hidden" name="csSalesApprovalYn" value="<c:out value='${schedule.csSalesApprovalYn}'/>">
                            <div class="sched-inline">
                                <%-- 담당자 목록은 Main DB 전체 장비의 SSM (csSalesList). 저장된 이름이 목록에 없으면 맨 앞에 넣는다 --%>
                                <select class="form-select" id="my-schedule-form-cs-sales-name" name="csSalesName" aria-label="CS Sales 담당자">
                                    <option value="">CS Sales 선택</option>
                                    <c:if test="${not empty schedule.csSalesName and not csSalesList.contains(schedule.csSalesName)}">
                                        <option selected><c:out value="${schedule.csSalesName}"/></option>
                                    </c:if>
                                    <c:forEach var="name" items="${csSalesList}">
                                        <option ${name eq schedule.csSalesName ? 'selected' : ''}><c:out value="${name}"/></option>
                                    </c:forEach>
                                </select>
                                <div class="form-check">
                                    <input class="form-check-input" type="radio" id="my-schedule-form-cs-sales-none" ${schedule.csSalesApprovalYn eq 2 ? 'checked' : ''}>
                                    <label class="form-check-label" for="my-schedule-form-cs-sales-none">미승인</label>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <%-- Mail Check: Sales Support 만. 문구의 승인 대상은 Service 규칙의 mail (CSE: BLM, APP: Sales Support) --%>
                <div class="sched-row" data-show="mail">
                    <div class="sched-label">Mail Check</div>
                    <div class="sched-field">
                        <p class="guide-text mb-1" id="my-schedule-form-mail-text"></p>
                        <div class="siemens-radio">
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="emailSentYn" id="my-schedule-form-mail-1" value="1" ${schedule.emailSentYn eq 1 ? 'checked' : ''}>
                                <label class="form-check-label" for="my-schedule-form-mail-1">네(메일전달완료)</label>
                            </div>
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="emailSentYn" id="my-schedule-form-mail-0" value="0" ${schedule.emailSentYn eq 0 ? 'checked' : ''}>
                                <label class="form-check-label" for="my-schedule-form-mail-0">아니요(메일미전달)</label>
                            </div>
                        </div>
                    </div>
                </div>

                <%-- Notification Request: 노티 규칙이 있는 Service, 또는 Escalation (노티 제목 / Priority 만)
                     네(노티있음): 노티 번호
                     아니요(노티요청): 신규노티(Repair 는 노티 제목 + Priority, Sales Support 는 BL) / 기존노티(노티 목록, 노티 없음 → 번호 입력. UI 와 APP 은 목록 없이 번호 입력 또는 확인불가)
                     724 Standby 는 노티요청을 고르면 바로 노티 목록 --%>
                <div class="sched-row border-bottom-0" data-show="notiRow">
                    <div class="sched-label">Notification Request</div>
                    <div class="sched-field">
                        <div data-show="noti">
                            <p class="guide-text mb-1">PACE에 노티 보유 여부를 선택해 주세요.</p>
                            <div class="siemens-radio">
                                <div class="form-check form-check-inline">
                                    <input class="form-check-input" type="radio" name="notiRelease" id="my-schedule-form-noti-release-1" value="1" ${schedule.notiRelease eq 1 ? 'checked' : ''}>
                                    <label class="form-check-label" for="my-schedule-form-noti-release-1">네(노티있음)</label>
                                </div>
                                <div class="form-check form-check-inline">
                                    <input class="form-check-input" type="radio" name="notiRelease" id="my-schedule-form-noti-release-2" value="2" ${schedule.notiRelease eq 2 ? 'checked' : ''}>
                                    <label class="form-check-label" for="my-schedule-form-noti-release-2">아니요(노티요청)</label>
                                </div>
                            </div>

                            <%-- 노티있음: 노티 번호 (저장할 때 확인) --%>
                            <div class="sched-sub" id="my-schedule-form-noti-has-box" data-show="notiHas">
                                <p class="guide-text mb-1">노티 번호를 적어주세요.</p>
                                <input type="text" class="form-control sched-noti-input" id="my-schedule-form-noti-has-input" maxlength="12" inputmode="numeric" autocomplete="off"
                                       data-noti-no aria-label="노티 번호">
                            </div>

                            <%-- 노티요청: 신규노티 / 기존노티 (724 Standby 는 없음) --%>
                            <div data-show="notiReq">
                                <p class="guide-text mt-2 mb-1">새로 발행이 필요하면 "신규노티", 기존 사용하던 노티가 필요하다면 "기존노티"를 선택해 주세요.</p>
                                <div class="siemens-radio">
                                    <div class="form-check form-check-inline">
                                        <input class="form-check-input" type="radio" name="notiCheckType" id="my-schedule-form-noti-check-1" value="1" ${schedule.notiCheckType eq 1 ? 'checked' : ''}>
                                        <label class="form-check-label" for="my-schedule-form-noti-check-1">신규노티</label>
                                    </div>
                                    <div class="form-check form-check-inline">
                                        <input class="form-check-input" type="radio" name="notiCheckType" id="my-schedule-form-noti-check-2" value="2" ${schedule.notiCheckType eq 2 or schedule.notiCheckType eq 3 ? 'checked' : ''}>
                                        <label class="form-check-label" for="my-schedule-form-noti-check-2">기존노티</label>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <%-- 노티 제목 / Priority: 신규노티의 Repair, 그리고 Escalation (ESCA_ 로 시작). 둘 다 저장할 때 확인 --%>
                        <div class="sched-sub" id="my-schedule-form-noti-title-box" data-show="notiTitle">
                            <p class="guide-text mb-1">노티 제목과 Priority 입력해 주세요.</p>
                            <div class="sched-inline">
                                <input type="text" class="form-control sched-noti-title" id="my-schedule-form-noti-title-input" name="notiTitle" maxlength="200" autocomplete="off"
                                       placeholder="예) Table Problem" aria-label="노티 제목" value="<c:out value='${schedule.notiTitle}'/>">
                                <select class="form-select sched-priority" id="my-schedule-form-noti-priority-input" name="notiPriority" aria-label="Priority">
                                    <option value="">Priority</option>
                                    <c:forEach var="v" items="P1,P2,P3"><option ${v eq schedule.notiPriority ? 'selected' : ''}>${v}</option></c:forEach>
                                </select>
                            </div>
                        </div>

                        <%-- BL 선택: 신규노티의 Sales Support --%>
                        <div class="sched-sub" data-show="notiBl">
                            <p class="guide-text mb-1"><label for="my-schedule-form-bl">BL 선택</label></p>
                            <select class="form-select sched-w-md" id="my-schedule-form-bl" aria-label="BL">
                                <option value="">선택</option>
                                <c:forEach var="v" items="AX,CT,MR,MI SPECT,MI PET,XP"><option>${v}</option></c:forEach>
                                <option>D&amp;A</option>
                            </select>
                        </div>

                        <%-- 기존노티 (724 Standby 는 노티요청): 고른 장비의 노티 목록 + 노티 없음. 목록은 siemens-notification.js 가 그린다 --%>
                        <div id="my-schedule-form-noti-old" data-show="notiOld">
                            <div class="scroll-box mt-2">
                                <table class="table jambo_table">
                                    <thead>
                                    <tr><th>Notification No</th><th>Description</th><th>Creation Date</th><th>Check</th></tr>
                                    </thead>
                                    <tbody class="noti-list"><tr><td colspan="4">조회된 노티가 없습니다.</td></tr></tbody>
                                    <tbody>
                                    <tr><td>노티 없음</td><td></td><td></td><td><input class="form-check-input" type="radio" name="notiPick" id="my-schedule-form-noti-pick-none" value="NONE" aria-label="노티 없음 선택" ${schedule.notiCheckType eq 3 ? 'checked' : ''}></td></tr>
                                    </tbody>
                                </table>
                            </div>

                        </div>

                        <%-- 노티 번호 직접 입력 (저장할 때 확인): 목록에서 "노티 없음"을 골랐을 때, 목록을 받지 않는 Service 는 신규노티 / 기존노티를 고르면 바로.
                             CSE 의 Installation, CDV/Uplift 는 신규노티를 골라도 보이고, 이때는 비워 두어도 된다.
                             확인불가는 UI 와 APP 의 Service 만 --%>
                        <div class="sched-sub" id="my-schedule-form-noti-no-box" data-show="notiManual">
                            <p class="guide-text mb-1">노티 번호를 적어주세요.<span data-show="notiUnknown"> (번호를 모른다면 "확인불가" 선택해 주세요.)</span><span data-show="notiOptional"> (번호가 없으면 비워 두셔도 됩니다.)</span></p>
                            <div class="sched-inline column-gap-4">
                                <input type="text" class="form-control sched-noti-input" id="my-schedule-form-noti-no-input" maxlength="12" inputmode="numeric" autocomplete="off"
                                       data-noti-no aria-label="노티 번호">
                                <div class="form-check" data-show="notiUnknown">
                                    <input class="form-check-input" type="radio" id="my-schedule-form-noti-unknown" ${schedule.notiCheckType eq 3 ? 'checked' : ''}>
                                    <label class="form-check-label" for="my-schedule-form-noti-unknown">확인불가</label>
                                </div>
                            </div>
                        </div>

                        <%-- 저장할 노티 번호: 노티있음의 번호, 목록에서 고른 노티, "노티 없음"이면 직접 입력한 번호 (스크립트가 채운다) --%>
                        <input type="hidden" name="notiNo" value="<c:out value='${schedule.notiNo}'/>">

                        <%-- UI Number: UI 만. Modality + Project Number(숫자 3자리) / Update Year(숫자 2자리) / Update Type 을 골라
                             "AX002 / 26 / P" 형식으로 uiNumber 에 넣는다 (스크립트가 채운다). 비워 두면 저장하지 않고, 일부만 넣으면 저장할 때 알린다 --%>
                        <div class="sched-sub" data-show="uiNumber">
                            <p class="guide-text mb-1">UI Number 입력해 주세요. (예: AX002 / 26 / P)</p>
                            <input type="hidden" name="uiNumber" value="<c:out value='${schedule.uiNumber}'/>">
                            <div class="sched-ui-number">
                                <label class="sched-ui-part">
                                    <span>Modality</span>
                                    <select class="form-select" id="my-schedule-form-ui-modality">
                                        <option value="">선택</option>
                                        <c:forEach var="v" items="AX,CT,MI,MR,RO,SY,XP"><option>${v}</option></c:forEach>
                                    </select>
                                </label>
                                <label class="sched-ui-part">
                                    <span>Project Number</span>
                                    <input type="text" class="form-control" id="my-schedule-form-ui-project" maxlength="3" inputmode="numeric" autocomplete="off" placeholder="002">
                                </label>
                                <label class="sched-ui-part">
                                    <span>Update Year</span>
                                    <input type="text" class="form-control" id="my-schedule-form-ui-year" maxlength="2" inputmode="numeric" autocomplete="off" placeholder="26">
                                </label>
                                <label class="sched-ui-part">
                                    <span>Update Type</span>
                                    <select class="form-select" id="my-schedule-form-ui-type">
                                        <option value="">선택</option>
                                        <c:forEach var="v" items="S,P,R,E"><option>${v}</option></c:forEach>
                                    </select>
                                </label>
                            </div>
                        </div>

                        <%-- Project No: Installation / Relocation / CDV/Uplift / Initial Training 에서 신규노티이거나 노티 번호를 직접 입력할 때. 비워 두어도 저장 진행 --%>
                        <div class="sched-sub" data-show="projectNo">
                            <p class="guide-text mb-1">Project No 를 입력해 주세요.</p>
                            <input type="text" class="form-control sched-noti-input" id="my-schedule-form-project-no-input" name="projectNo" maxlength="50" autocomplete="off"
                                   placeholder="KR998897" aria-label="Project No" value="<c:out value='${schedule.projectNo}'/>">
                        </div>
                    </div>
                </div>

                <%-- Customer Information: APP 의 Support / Training / RM --%>
                <div class="sched-row" data-show="customer">
                    <div class="sched-label">Customer Information</div>
                    <div class="sched-field">
                        <p class="guide-text mb-1">고객 정보를 등록하시겠습니까?</p>
                        <div class="siemens-radio">
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="customerYn" id="my-schedule-form-customer-y" value="Y" ${not empty schedule.customerName ? 'checked' : ''}>
                                <label class="form-check-label" for="my-schedule-form-customer-y">네</label>
                            </div>
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="customerYn" id="my-schedule-form-customer-n" value="N" ${isModify and empty schedule.customerName ? 'checked' : ''}>
                                <label class="form-check-label" for="my-schedule-form-customer-n">아니요</label>
                            </div>
                        </div>
                        <div class="sched-sub sched-dummy" data-show="customerInfo">
                            <input type="text" class="form-control" name="customerName" maxlength="50" placeholder="Customer Name" aria-label="Customer Name" value="<c:out value='${schedule.customerName}'/>" required>
                            <input type="email" class="form-control" name="customerEmail" maxlength="100" placeholder="Email" aria-label="Email" value="<c:out value='${schedule.customerEmail}'/>" required>
                        </div>
                    </div>
                </div>

                <%-- Real-time Monitor: 등록(표시) / 숨김 중 하나. 처음은 등록 (이미 취소된 스케쥴은 고른 것 없이 열리고 저장할 때 확인). Escalation 은 묻지 않고 숨김 --%>
                <input type="hidden" name="status" value="${schedule.status eq 2 ? 2 : 1}" data-show="monitorHidden" disabled>
                <div class="sched-row" data-show="monitor">
                    <div class="sched-label">Real-time Monitor</div>
                    <div class="sched-field">
                        <p class="guide-text mb-1">Real-time Monitor에 스케줄을 표시하시겠습니까?</p>
                        <div class="btn-group sched-monitor" role="group" aria-label="Real-time Monitor 표시">
                            <input type="radio" class="btn-check" name="status" id="my-schedule-form-status-display" value="0" autocomplete="off" ${schedule.status ne 1 and schedule.status ne 2 ? 'checked' : ''}>
                            <label class="btn btn-default" for="my-schedule-form-status-display">등록</label>
                            <input type="radio" class="btn-check" name="status" id="my-schedule-form-status-hidden" value="1" autocomplete="off" ${schedule.status eq 1 ? 'checked' : ''}>
                            <label class="btn btn-default" for="my-schedule-form-status-hidden">숨김</label>
                        </div>
                    </div>
                </div>
            </div>

            <div class="modal-footer">
                <button type="submit" class="btn btn-success" id="my-schedule-form-save">저장</button>
                <c:if test="${isModify}"><button type="button" class="btn btn-danger" id="my-schedule-form-delete">삭제</button></c:if>
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
            </div>
        </form>
    </div>
</div>

<%-- 저장 확인 팝업: [저장]을 누르면 입력한 내용을 표로 보여 주고 저장할지 묻는다 (등록 팝업 위, siemens.modal.stack).
     표는 스크립트가 폼 값으로 채우고 (값이 없는 항목은 "-"), 표 영역만 스크롤된다 --%>
<div class="modal" id="my-schedule-form-confirm-modal" tabindex="-1" aria-labelledby="my-schedule-form-confirm-title" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-dialog-scrollable modal-sm sched-confirm-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title" id="my-schedule-form-confirm-title">저장 확인</h5>
            </div>
            <div class="modal-body">
                <div class="scroll-box sched-confirm-scroll">
                    <table class="table sched-confirm-table">
                        <tbody id="my-schedule-form-confirm-list"></tbody>
                    </table>
                </div>
                <p class="sched-confirm-question">저장하시겠습니까?</p>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-success" id="my-schedule-form-confirm-ok">저장</button>
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">취소</button>
            </div>
        </div>
    </div>
</div>

<script>
    (function () {
        'use strict';

        // 동적 폼 구성
        const scheduleForm = document.getElementById('my-schedule-form');
        // 01. WorkType, ServiceType 선택값에 따라 폼을 동적으로 변경
        const rules  = JSON.parse(scheduleForm.dataset.rules);
        const dummyRadio = document.getElementById('my-schedule-form-search-type-dummy');
        const salesNoneRadio = document.getElementById('my-schedule-form-cs-sales-none');
        const notiHasInput = document.getElementById('my-schedule-form-noti-has-input');
        const notiNoInput = document.getElementById('my-schedule-form-noti-no-input');
        const notiPickNoneRadio = document.getElementById('my-schedule-form-noti-pick-none');
        const notiUnknownRadio = document.getElementById('my-schedule-form-noti-unknown');
        const statusDisplayRadio = document.getElementById('my-schedule-form-status-display');
        const mailNotSentRadio = document.getElementById('my-schedule-form-mail-0');
        const uiModality = document.getElementById('my-schedule-form-ui-modality');
        const uiProject = document.getElementById('my-schedule-form-ui-project');
        const uiYear = document.getElementById('my-schedule-form-ui-year');
        const uiType = document.getElementById('my-schedule-form-ui-type');
        // 저장된 스케쥴 (등록이면 idx 가 없다). 시간, 장비, 노티는 이 값으로 채운다 (fillSaved)
        const saved = JSON.parse(scheduleForm.dataset.schedule);
        const isModify = !!saved.idx;

        const vipBlockText = 'Installation 또는 On Call 상태의 장비는 VIP Visit 노티를 발행할 수 없습니다.\n계약 상태 확인해 주세요.';
        const notInstallText = '해당 장비의 계약 상태는 "Installation" 아닙니다.';
        const contractRules = {
            SERVICE: { block: { 'Installation': '아직 설치 중인 장비입니다.\nInstallation 노티로 요청해 주세요.' } },
            INSTALL: { block: {}, notInstall: 'BLOCK', notInstallText: notInstallText },
            INSTALL_WARN: { block: {}, notInstall: 'WARN', notInstallText: notInstallText },
            VIP: { block: { 'Installation': vipBlockText, 'On-Call': vipBlockText } },
            SUPPORT: { block: { 'Installation': '해당 장비의 계약 상태는 "Installation" 이라 Support 노티를 요청할 수 없습니다.' } },
            ANY: { block: {} }
        };

        // 기존노티 목록 (공통: siemens-notification.js)
        const notification = siemens.notification.init('#my-schedule-form-noti-old', {
            onLoad: function () { fieldApplyShow(); }
        });

        // 장비 검색 (공통: siemens-equipment.js). 장비가 바뀌면 CS Sales 승인을 비우고, 그 장비의 노티를 조회한다
        const equip = siemens.equipment.init('#my-schedule-form-equip', {
            // Repair(C01)는 설치 중(Installation)인 장비를 고를 수 없고, Installation(C02)은 설치 중인 장비만 고를 수 있다
            blockText: function (equipment) {
                const service = checked('service');
                const isInstallation = equipment.contractStatus === 'Installation';

                if (service === 'C01' && isInstallation) return contractRules.SERVICE.block['Installation'];
                if (service === 'C02' && !isInstallation) return contractRules.INSTALL.notInstallText;
                return '';
            },
            onSelect: function (equipment) {
                scheduleForm.elements.csSalesName.value = '';
                scheduleForm.elements.csSalesApprovalYn.value = '';
                salesNoneRadio.checked = false;
                fieldApplyShow();
                notification.load(equipment ? equipment.equipmentNo : '');
            }
        });

        // 필드별 노출 조건
        const ruleItems = {
            // one-day, long-term 체크
            long: function () { return checked('dateType') == '1' },
            // 하단 service 노출 여부
            service: function () { return checked('workType') === rules.workService; },
            // 하단 location 위치 입력 여부
            location: function () { return checked('workType') === rules.workMobileWork; },
            // 하단 Stand by 입력 여부 (CSE 팀은 항상, 그 밖의 팀은 Mobile Work 만)
            standBy: function () { return rules.team === 'CSE' || checked('workType') === rules.workMobileWork; },
            // 하단 통화연결 입력 여부 (CSE 팀은 항상, 그 밖의 팀은 Service 가 아닐 때만)
            callAvailable: function () { return rules.team === 'CSE' || checked('workType') !== rules.workService; },
            // 하단 Travel to, Arrival to 입력 여부
            travel: function () { return rules.team === 'CSE' && !!rules.services[checked('service')]?.travel; },
            // System Information (장비 검색): 계약 상태 규칙이 있는 Service
            equip: function () { return !!contractRules[rule().contractRule]; },
            // Dummy (직접 입력) 선택지
            dummyToggle: function () { return !!rule().dummy; },
            // 장비 검색 / Dummy 직접 입력 중 하나
            equipSearch: function () { return !isDummy(); },
            dummy: function () { return isDummy(); },
            // 장비 목록의 Application Type 열: Support / Training / RM
            applicationType: function () { return rule().contractRule === 'SUPPORT'; },
            // CS Sales 승인: On Call 장비를 골랐을 때
            csSales: function () {
                if (!rule().csSales || isDummy()) return false;
                const equipment = equip.value();
                return !!equipment && equipment.contractStatus === 'On-Call';
            },
            // Mail Check
            mail: function () { return !!rule().mail; },
            // Notification Request 줄: 그 안의 항목을 하나라도 받는 Service
            notiRow: function () { return !!(rule().noti || rule().escalation || rule().uiNumber || rule().projectNo); },
            // 노티있음 / 노티요청 선택
            noti: function () { return !!rule().noti; },
            // 노티있음: 노티 번호
            notiHas: function () { return checked('notiRelease') === '1'; },
            // 노티요청: 신규노티 / 기존노티 선택
            notiReq: function () { return !!rule().notiReq && checked('notiRelease') === '2'; },
            // 노티 제목 / Priority: Escalation 은 바로, 그 밖에는 신규노티를 골랐을 때
            notiTitle: function () {
                if (rule().escalation) return true;
                return !!rule().notiTitle && ruleItems.notiReq() && checked('notiCheckType') === '1';
            },
            // 신규노티: BL
            notiBl: function () { return !!rule().notiBl && ruleItems.notiReq() && checked('notiCheckType') === '1'; },
            // 노티 목록: 기존노티를 골랐을 때. 신규 / 기존을 고르지 않는 724 Standby 는 노티요청이면 바로
            notiOld: function () {
                if (!rule().notiList || checked('notiRelease') !== '2') return false;
                return !rule().notiReq || checked('notiCheckType') === '2';
            },
            // 노티 번호 직접 입력: 목록에서 "노티 없음"을 골랐을 때. 목록이 없는 Service 는 신규노티 / 기존노티를 고르면 바로
            notiManual: function () {
                if (ruleItems.notiOptional()) return true;
                if (rule().notiList) return ruleItems.notiOld() && checked('notiPick') === 'NONE';
                return ruleItems.notiReq() && checked('notiCheckType') !== '';
            },
            // 신규노티의 노티 번호 (CSE 의 Installation, CDV/Uplift): 비워 두어도 된다
            notiOptional: function () { return !!rule().notiNewNo && ruleItems.notiReq() && checked('notiCheckType') === '1'; },
            // 노티 번호를 모를 때의 확인불가
            notiUnknown: function () { return !!rule().notiUnknown; },
            // UI Number
            uiNumber: function () { return !!rule().uiNumber; },
            // Project No: 신규노티이거나 노티 번호를 직접 입력할 때
            projectNo: function () {
                if (!rule().projectNo) return false;
                return (ruleItems.notiReq() && checked('notiCheckType') === '1') || ruleItems.notiManual();
            },
            // Customer Information
            customer: function () { return !!rule().customer; },
            customerInfo: function () { return checked('customerYn') === 'Y'; },
            // Real-time Monitor: Escalation 은 묻지 않고 숨김으로 보낸다
            monitor: function () { return !rule().escalation; },
            monitorHidden: function () { return !!rule().escalation; }
        };

        // 필드별 노출
        function fieldApplyShow() {
            scheduleForm.querySelectorAll('[data-show]').forEach(function (el) {
                const showRule = ruleItems[el.dataset.show];
                if (!showRule) return;   // 조건이 없는 항목은 그대로 둔다

                const on = ruleItems[el.dataset.show]() && !el.parentElement.closest('[data-show][hidden]');
                el.hidden = !on;

                const fields = el.matches('input, select, textarea') ? [el] : el.querySelectorAll('input, select, textarea');
                fields.forEach(function (f) { f.disabled = !on; });
            });
        }

        // 표시된 항목의 문구를 선택에 맞춘다
        function fieldApplyText() {
            const mail = rule().mail;
            document.getElementById('my-schedule-form-mail-text').textContent = mail ? 'CCC로 ' + mail + ' 승인 메일을 전달했습니까?' : '';

            // 노티 번호의 첫 자리는 Service 규칙의 notiPrefix (UI 는 9, 그 밖에는 6)
            const prefixText = rule().notiPrefix === '9' ? '9로' : '6으로';
            scheduleForm.querySelectorAll('[data-noti-no]').forEach(function (input) {
                input.placeholder = prefixText + ' 시작하는 12자리 숫자';
            });
        }

        // 입력을 비우고 기본값(Functional Location, Real-time Monitor 표시)으로 되돌린다. 날짜와 시간은 어느 Service 에서나 쓰므로 그대로 둔다
        function resetFields(keepNames) {
            const keep = ['idx', 'dateType', 'startDate', 'endDate'].concat(keepNames);

            scheduleForm.querySelectorAll('input, select, textarea').forEach(function (field) {
                if (keep.includes(field.name) || field.dataset.time) return;
                if (field.type === 'radio' || field.type === 'checkbox') {
                    field.checked = false;
                } else if (field.name !== 'status') {   // Escalation 의 숨김 값(hidden)은 고정이라 비우지 않는다
                    field.value = '';
                }
            });

            equip.reset();
            statusDisplayRadio.checked = true;
        }

        // 체크값 체크
        function checked(name) {
            const radio = scheduleForm.querySelector('input[name="' + name + '"]:checked:not(:disabled)');
            return radio ? radio.value : '';
        }

        // 고른 Service 의 규칙 (ScheduleType 의 formOption). 고르지 않았으면 빈 객체
        function rule() {
            return rules.services[checked('service')] || {};
        }

        // Dummy 를 받는 Service 에서 Dummy 를 골랐는지
        function isDummy() {
            return !!rule().dummy && dummyRadio.checked;
        }

        // UI Number: 네 칸을 모두 넣었을 때만 "AX002 / 26 / P" 형식으로 uiNumber 에 넣는다. 하나라도 비었거나 자릿수가 모자라면 빈 값
        function fillUiNumber() {
            const isFilled = uiModality.value && uiProject.value.length === 3 && uiYear.value.length === 2 && uiType.value;
            const uiNumber = uiModality.value + uiProject.value + ' / ' + uiYear.value + ' / ' + uiType.value;
            scheduleForm.elements.uiNumber.value = isFilled ? uiNumber : '';
        }

        // 수정 화면: 저장된 UI Number 를 네 칸으로 나눠 보여 준다
        function splitUiNumber() {
            const parts = scheduleForm.elements.uiNumber.value.match(/^([A-Z]{2})(\d{3}) \/ (\d{2}) \/ ([A-Z])$/);
            if (!parts) return;
            uiModality.value = parts[1];
            uiProject.value = parts[2];
            uiYear.value = parts[3];
            uiType.value = parts[4];
        }

        // 수정 화면: 시 / 분 선택을 저장된 시간(HHmm)으로. 시간이 없으면 그대로 둔다
        function setTime(name) {
            if (!saved[name]) return;
            scheduleForm.querySelector('[data-time="' + name + '"][data-part="hour"]').value = saved[name].substring(0, 2);
            scheduleForm.querySelector('[data-time="' + name + '"][data-part="minute"]').value = saved[name].substring(2, 4);
        }

        // 수정 화면: 저장된 장비를 고른 상태로 보여 준다. Dummy 는 병원명 / 장비명 칸에 이미 들어 있다
        function setEquipment() {
            if (!saved.equipmentNo) return;
            const isSerialNo = saved.searchType === 'SERIAL_NO';
            equip.set({
                equipmentNo: saved.equipmentNo,
                equipmentName: saved.equipmentName,
                endUserFlocKr: saved.hospitalName,
                serialNo: isSerialNo ? saved.searchKey : saved.serialNo,
                funcLoc: isSerialNo ? '' : saved.searchKey,
                contractStatus: saved.contractStatus,
                applicationType: saved.applicationType,
                ssm: saved.ssm
            });
        }

        // 수정 화면: 저장된 노티. 그 장비의 노티 목록을 조회해서 목록에 있으면 고르고, 없으면 "노티 없음"의 직접 입력으로 보여 준다
        async function setNoti() {
            if (saved.notiRelease === 1) notiHasInput.value = siemens.util.nvl(saved.notiNo, '');
            if (saved.equipmentNo) {
                await notification.load(saved.equipmentNo, saved);
                // 조회하는 동안 장비를 바꿨으면 저장된 노티를 넣지 않는다
                if (!equip.value() || equip.value().equipmentNo !== saved.equipmentNo) return;
            }

            // 기존노티 목록에서 고른 것이 아니면 (목록에 없거나, 신규노티에 적은 번호) 직접 입력 칸에 넣는다
            const isPicked = saved.notiCheckType !== 1 && notification.value();
            if (saved.notiRelease === 2 && saved.notiNo && !isPicked) {
                notiPickNoneRadio.checked = saved.notiCheckType !== 1;
                notiNoInput.value = saved.notiNo;
            }
            fieldApplyShow();
        }

        // 수정 화면: 화면이 바로 넣을 수 없는 값(시간, UI Number, 장비, 노티)을 저장된 값으로 채운다
        async function fillSaved() {
            ['travelTo', 'arrivalTo', 'startTime', 'endTime'].forEach(setTime);
            splitUiNumber();
            setEquipment();
            fieldApplyShow();
            fieldApplyText();
            await setNoti();
        }

        // Project Number, Update Year 는 숫자만 입력
        [uiProject, uiYear].forEach(function (input) {
            input.addEventListener('input', function () {
                input.value = input.value.replace(/\D/g, '');
                fillUiNumber();
            });
        });
        [uiModality, uiType].forEach(function (select) {
            select.addEventListener('change', fillUiNumber);
        });

        // 노티 번호를 입력하면 확인불가를 푼다
        notiNoInput.addEventListener('input', function () {
            notiUnknownRadio.checked = false;
        });

        // RADIO CHANGE EVENT
        scheduleForm.addEventListener('change', function (e) {
            // Schedule Type / Service 를 다른 것으로 고르면 그 아래 항목을 초기화한다 (시간은 남긴다)
            if (e.target.name === 'workType') resetFields(['workType']);
            if (e.target.name === 'service') resetFields(['workType', 'service']);

            // CS Sales: 담당자를 고르면 승인(1), 미승인을 고르면 담당자를 비우고 미승인(2)
            if (e.target.name === 'csSalesName') {
                salesNoneRadio.checked = false;
                scheduleForm.elements.csSalesApprovalYn.value = e.target.value ? '1' : '';
            }
            if (e.target === salesNoneRadio) {
                scheduleForm.elements.csSalesName.value = '';
                scheduleForm.elements.csSalesApprovalYn.value = '2';
            }

            // 확인불가를 고르면 직접 입력한 노티 번호를 비운다
            if (e.target === notiUnknownRadio) notiNoInput.value = '';

            // 체크 후 필드 갱신
            fieldApplyShow();
            fieldApplyText();

            // Mail Check (Sales Support): 메일미전달을 고르면 바로 안내한다
            if (e.target === mailNotSentRadio) {
                siemens.alert('CCC로 승인 메일을 보내지 않으면 노티를 받을 수 없습니다. 즉시 승인 메일 전달해 주세요.');
            }
        });

        // 검색어 칸의 Enter 는 저장이 아니라 장비 검색
        siemens.form.onEnter('#my-schedule-form-search-key', function () {
            scheduleForm.querySelector('.equip-search').click();
        });

        // ----- 저장: 입력 확인 → 저장 확인 팝업 → 폼 전체를 JSON 으로 전송 -----
        const confirmModal = document.getElementById('my-schedule-form-confirm-modal');
        let isConfirmed = false;

        // 그 항목(data-show 이름)이 지금 화면에 보이는지
        function isShown(name) {
            return !scheduleForm.querySelector('[data-show="' + name + '"]').hidden;
        }

        // 시 / 분 선택 → HHmm. 숨긴 시간이거나 하나라도 고르지 않았으면 빈 값
        function getTime(name) {
            const hour = scheduleForm.querySelector('[data-time="' + name + '"][data-part="hour"]');
            const minute = scheduleForm.querySelector('[data-time="' + name + '"][data-part="minute"]');
            if (hour.disabled || !hour.value || !minute.value) return '';
            return hour.value + minute.value;
        }

        // 노티 번호: 노티있음의 번호, 목록에서 고른 노티, 직접 입력한 번호 중 하나. 신규노티와 확인불가는 번호가 없다
        function fillNoti(data) {
            data.notiNo = '';

            if (isShown('notiHas')) {
                data.notiNo = notiHasInput.value.trim();
                return;
            }
            // 신규 / 기존을 고르지 않는 724 Standby 는 기존노티(2)
            if (isShown('notiOld')) data.notiCheckType = '2';

            const picked = isShown('notiOld') ? notification.value() : null;
            if (picked) {
                data.notiNo = picked.notificationNo;
                data.description = siemens.util.nvl(picked.description, '').substring(0, 200);
                data.notiCreationDate = picked.creationDate;
                return;
            }
            if (!isShown('notiManual')) return;

            if (isShown('notiUnknown') && notiUnknownRadio.checked) {
                data.notiCheckType = '3';
            } else {
                data.notiNo = notiNoInput.value.trim();
            }
        }

        // 폼 → 서버로 보낼 값. 숨긴 항목은 꺼져(disabled) 있어 들어가지 않는다
        function toData() {
            const data = siemens.converter.toJson(scheduleForm);

            // One Day 는 날짜를 고르지 않는다: 수정은 저장된 시작일, 등록은 달력에서 누른 날짜 (없으면 오늘). 종료일은 서버가 시작일로 채운다
            if (data.dateType === '0') {
                data.startDate = siemens.util.nvl(saved.startDate, siemens.util.today('yyyyMMdd'));
            } else {
                data.startDate = data.startDate.replace(/-/g, '');
                data.endDate = data.endDate.replace(/-/g, '');
            }
            ['travelTo', 'arrivalTo', 'startTime', 'endTime'].forEach(function (name) { data[name] = getTime(name); });

            // 고른 장비의 정보. 검색어는 일부만 넣고 찾을 수 있으므로 고른 장비의 전체 번호로 저장한다
            const equipment = isShown('equipSearch') ? equip.value() : null;
            if (equipment) {
                data.searchKey = data.searchType === 'SERIAL_NO' ? equipment.serialNo : equipment.funcLoc;
                data.equipmentNo = equipment.equipmentNo;
                data.equipmentName = equipment.equipmentName;
                data.hospitalName = equipment.endUserFlocKr;
                data.contractStatus = equipment.contractStatus;
                data.ssm = equipment.ssm;
            }
            fillNoti(data);

            // 화면에서만 쓰는 값은 빼고, 비어 있는 값은 null 로 보낸다
            delete data.customerYn;
            delete data.notiPick;
            Object.keys(data).forEach(function (key) {
                if (data[key] === '') data[key] = null;
            });
            return data;
        }

        // 노티 번호: Service 규칙의 첫 자리(6 또는 9)로 시작하는 12자리 숫자
        function isNotiNo(value) {
            return new RegExp('^' + rule().notiPrefix + '\\d{11}$').test(value || '');
        }

        // 저장할 수 없는 이유 (화면 순서대로 처음 것). 없으면 빈 문자열
        function findError(data) {
            if (data.dateType === '1' && data.endDate < data.startDate) return 'End Date 는 Start Date 보다 빠를 수 없습니다.';
            if (isShown('standBy') && !data.standBy) return 'Standby 를 선택하세요.';
            if (isShown('callAvailable') && !data.callAvailable) return '통화연결을 선택하세요.';

            if (isShown('travel') && !data.travelTo) return 'Travel to Time 을 선택하세요.';
            if (isShown('travel') && !data.arrivalTo) return 'Arrival Time 을 선택하세요.';
            if (!data.startTime) return 'Start Time 을 선택하세요.';
            if (!data.endTime) return 'End Time 을 선택하세요.';
            if (data.dateType === '0') {
                if (isShown('travel') && data.arrivalTo < data.travelTo) return 'Arrival Time 은 Travel to Time 보다 빠를 수 없습니다.';
                if (data.endTime <= data.startTime) return 'End Time 은 Start Time 보다 늦어야 합니다.';
            }

            if (isShown('equipSearch') && !equip.value()) return '장비를 검색해서 선택하세요.';
            if (isShown('csSales') && !['1', '2'].includes(data.csSalesApprovalYn)) return 'CS Sales 담당자 또는 미승인을 선택하세요.';
            if (isShown('mail') && !data.emailSentYn) return '승인 메일 전달 여부를 선택하세요.';

            if (isShown('noti') && !data.notiRelease) return '노티 보유 여부를 선택하세요.';
            if (isShown('notiReq') && !data.notiCheckType) return '신규노티 또는 기존노티를 선택하세요.';
            if (isShown('notiOld') && !checked('notiPick')) return '노티를 선택하세요. 목록에 없으면 "노티 없음"을 선택하세요.';
            const needsNotiNo = isShown('notiHas') || (isShown('notiManual') && data.notiCheckType !== '3');
            const isEmptyAllowed = isShown('notiOptional') && !data.notiNo;
            if (needsNotiNo && !isEmptyAllowed && !isNotiNo(data.notiNo)) {
                return (rule().notiPrefix === '9' ? '9로' : '6으로') + ' 시작하지 않거나 12자리 숫자가 아닌 경우 진행할 수 없습니다.';
            }
            if (isShown('notiTitle')) {
                if (!data.notiTitle) return '노티 제목을 입력하세요.';
                if (rule().escalation && !/^ESCA_.+/.test(data.notiTitle)) return '노티 제목은 "ESCA_" 로 시작해야 합니다. (예: ESCA_Table Problem)';
                if (!data.notiPriority) return 'Priority 를 선택하세요.';
            }

            const hasUiPart = uiModality.value || uiProject.value || uiYear.value || uiType.value;
            if (isShown('uiNumber') && hasUiPart && !data.uiNumber) return 'UI Number 를 모두 입력하세요. (예: AX002 / 26 / P)';
            if (isShown('customer') && !checked('customerYn')) return '고객 정보 등록 여부를 선택하세요.';
            if (isShown('monitor') && !data.status) return 'Real-time Monitor 표시 여부를 선택하세요.';
            return '';
        }

        // 고른 라디오의 이름 (라벨 글자)
        function checkedLabel(name) {
            const radio = scheduleForm.querySelector('input[type="radio"][name="' + name + '"]:checked:not(:disabled)');
            return radio ? scheduleForm.querySelector('label[for="' + radio.id + '"]').textContent.trim() : '';
        }

        // 저장 확인 팝업의 표 [제목, 값]: 모든 항목을 항상 표시하고 값이 없으면 "-". End Date 만 Long-term 일 때 넣는다
        function renderConfirm(data) {
            const esc = siemens.util.escapeHtml;
            const toDateText = function (value) { return value ? value.replace(/(\d{4})(\d{2})(\d{2})/, '$1-$2-$3') : ''; };
            const isLong = data.dateType === '1';
            const salesText = data.csSalesApprovalYn === '2' ? '미승인' : data.csSalesName;
            // Noti No.: 번호가 없으면 신규노티 / 확인불가
            const notiText = data.notiNo || { 1: '신규노티', 3: '확인불가' }[data.notiCheckType];

            const rows = [
                [isLong ? 'Start Date' : 'Date', toDateText(data.startDate)],
                ...(isLong ? [['End Date', toDateText(data.endDate)]] : []),
                ['Work Type', checkedLabel('workType')],
                ['Service', checkedLabel('service')],
                ['Location', data.location],
                ['Standby', checkedLabel('standBy')],
                ['통화연결', checkedLabel('callAvailable')],
                ['Travel to', siemens.util.formatTime(data.travelTo)],
                ['Arrival', siemens.util.formatTime(data.arrivalTo)],
                ['Start Time', siemens.util.formatTime(data.startTime)],
                ['End Time', siemens.util.formatTime(data.endTime)],
                ['Hospital Name', data.hospitalName],
                ['Equipment Name', data.equipmentName],
                [data.searchType === 'SERIAL_NO' ? 'Serial No' : 'Functional Location', data.searchKey],
                ['Contract Status', data.contractStatus],
                ['Sales Approval', salesText],
                ['Mail Check', { 1: '메일전달완료', 0: '메일미전달' }[data.emailSentYn]],
                ['Noti Release', { 1: '노티있음', 2: '노티요청' }[data.notiRelease]],
                ['Noti No.', notiText],
                // 기존노티는 노티의 Description, 신규노티는 입력한 노티 제목
                ['Description', data.description || data.notiTitle],
                ['Priority', data.notiPriority],
                ['UI Number', data.uiNumber],
                ['Project No', data.projectNo],
                ['Customer Name', data.customerName],
                ['Email', data.customerEmail],
                ['Real-time Monitor', { 0: '등록', 1: '숨김', 2: '취소' }[data.status]]
            ];
            document.getElementById('my-schedule-form-confirm-list').innerHTML = rows
                .map(function (row) { return `<tr><th>\${esc(row[0])}</th><td>\${esc(row[1] || '-')}</td></tr>`; })
                .join('');
        }

        document.getElementById('my-schedule-form-confirm-ok').addEventListener('click', function () {
            isConfirmed = true;
            siemens.modal.close(confirmModal);
        });

        scheduleForm.addEventListener('submit', async function (e) {
            e.preventDefault();
            if (!siemens.form.validate(scheduleForm)) {
                await siemens.alert('입력하지 않은 항목이 있습니다.');
                scheduleForm.querySelector(':invalid').focus();
                return;
            }

            const data = toData();
            const errorText = findError(data);
            if (errorText) {
                await siemens.alert(errorText);
                return;
            }

            isConfirmed = false;
            renderConfirm(data);
            await siemens.modal.stack(confirmModal);
            if (!isConfirmed) return;

            // 실패하면 siemens.fetch 가 알림을 띄우고 아래 줄은 실행되지 않는다 (등록 팝업은 그대로 남는다)
            await siemens.fetch.postJson(isModify ? '/schedule/my/update' : '/schedule/my/insert', data);
            await siemens.alert(isModify ? '스케쥴이 수정되었습니다.' : '스케쥴이 저장되었습니다.');
            siemens.modal.close('#my-schedule-form-modal', true);
        });

        // 삭제 버튼은 수정 화면에만 있다
        const btnDelete = document.getElementById('my-schedule-form-delete');
        if (btnDelete) {
            btnDelete.addEventListener('click', async function () {
                if (!await siemens.confirm('스케쥴을 삭제하시겠습니까?')) return;

                await siemens.fetch.postJson('/schedule/my/delete', { idx: saved.idx });
                await siemens.alert('스케쥴이 삭제되었습니다.');
                siemens.modal.close('#my-schedule-form-modal', true);
            });
        }

        fieldApplyShow();
        fieldApplyText();
        if (isModify) fillSaved();
    })();
</script>
