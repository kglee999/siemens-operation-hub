<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c"      uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%-- 스케쥴 등록 / 수정 팝업 (My Schedule).
     항목마다 data-show 에 표시 조건의 이름을 적고, 스크립트의 SHOW 가 그 조건을 정한다. 조건은 Work Type, 팀, 고른 Service 의 규칙
     (ScheduleType 의 formOption, 컨트롤러가 폼의 data-rules 에 JSON 으로 넣는다)과 앞 항목의 선택으로 정해진다.
     숨긴 항목의 입력은 꺼(disabled) 두므로 확인 표와 저장 값에서 빠진다. --%>
<c:set var="isModify" value="${not empty schedule}"/>
<div class="modal" id="my-schedule-form-modal" tabindex="-1" aria-labelledby="my-schedule-form-title" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-dialog-scrollable modal-lg">
        <form class="modal-content sched-form" id="my-schedule-form" data-rules="<c:out value='${rulesJson}'/>" novalidate>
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

                <%-- Standby: Mobile Work 는 모든 팀, Service 는 CSE 팀의 Repair / Installation / UI / Escalation. 통화연결: Service 가 아니면 모든 팀, Service 는 CSE 팀만 --%>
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
                <div class="sched-row" data-show="equip">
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
                                    <span class="input-group-text" id="my-schedule-form-search-prefix">728-</span>
                                    <input type="text" class="form-control" id="my-schedule-form-search-key" name="searchKey" maxlength="20" aria-label="검색어" value="<c:out value='${schedule.searchKey}'/>">
                                </div>
                                <button type="button" class="btn btn-success" id="my-schedule-form-search-btn">Search</button>
                            </div>
                            <div class="scroll-box sched-equip-result mb-2">
                                <table class="table jambo_table">
                                    <thead>
                                    <tr><th>End User FLOC KR</th><th>Equipment Name</th><th>Location</th><th>Contract Status</th><th data-show="applicationType">Application Type</th><th>Check</th></tr>
                                    </thead>
                                    <tbody id="my-schedule-form-equip-list">
                                    <%-- 퍼블 확인용 샘플 7줄 (Search 조회를 붙이면 스크립트가 그린 결과로 바뀐다). On Call 장비는 data-ssm 에 CS Sales 이름 목록 --%>
                                    <tr><td>서울샘플병원</td><td>SOMATOM Force</td><td>본관 B1 CT실</td><td>Full Service</td><td data-show="applicationType">Apps Support</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000001" data-func-loc="728-106381" data-contract-status="Full Service" aria-label="선택"></td></tr>
                                    <tr><td>서울샘플병원</td><td>MAGNETOM Vida</td><td>본관 B1 MR실</td><td>On Call</td><td data-show="applicationType">Apps Training</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000002" data-func-loc="728-106382" data-contract-status="On Call" data-ssm='["김영업","이영업"]' aria-label="선택"></td></tr>
                                    <tr><td>부산샘플의료원</td><td>SOMATOM go.Top</td><td>응급센터 1층</td><td>Installation</td><td data-show="applicationType">Apps Support</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000003" data-func-loc="728-106383" data-contract-status="Installation" aria-label="선택"></td></tr>
                                    <tr><td>부산샘플의료원</td><td>Biograph Vision</td><td>핵의학과 2층</td><td>On Call</td><td data-show="applicationType">Apps Training</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000004" data-func-loc="728-106384" data-contract-status="On Call" data-ssm='["박영업"]' aria-label="선택"></td></tr>
                                    <tr><td>대구샘플대학교병원</td><td>ARTIS icono</td><td>심혈관센터 3층</td><td>Full Service</td><td data-show="applicationType">Apps Support</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000005" data-func-loc="728-106385" data-contract-status="Full Service" aria-label="선택"></td></tr>
                                    <tr><td>광주샘플병원</td><td>MAGNETOM Sola</td><td>영상의학과 1층</td><td>Warranty</td><td data-show="applicationType">Apps Training</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000006" data-func-loc="728-106386" data-contract-status="Warranty" aria-label="선택"></td></tr>
                                    <tr><td>대전샘플병원</td><td>YSIO X.pree</td><td>외래동 2층</td><td>On Call</td><td data-show="applicationType">Apps Support</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000007" data-func-loc="728-106387" data-contract-status="On Call" data-ssm='["최영업","정영업","한영업"]' aria-label="선택"></td></tr>
                                    </tbody>
                                </table>
                            </div>
                        </div>

                        <%-- Dummy 직접 입력 --%>
                        <div class="sched-dummy" data-show="dummy">
                            <input type="text" class="form-control" name="hospitalName" maxlength="200" placeholder="Hospital Name" aria-label="Hospital Name" value="<c:out value='${schedule.hospitalName}'/>" required>
                            <input type="text" class="form-control" name="equipmentName" maxlength="200" placeholder="Equipment Name" aria-label="Equipment Name" value="<c:out value='${schedule.equipmentName}'/>" required>
                        </div>

                        <%-- CS Sales 승인: 승인을 받는 Service 에서 On Call 장비를 고르면 보인다.
                             이름을 입력하면 승인(csSalesApprovalYn 1), 미승인을 고르면 2. 다른 장비를 고르면 값을 비운다 --%>
                        <div class="sched-sub sched-cs-sales" id="my-schedule-form-cs-sales" data-show="csSales">
                            <p class="guide-text mb-1">해당 장비의 계약 상태는 "On Call"입니다.<br>CS Sales 승인을 받았다면 이름을 입력해 주세요.</p>
                            <input type="hidden" name="csSalesApprovalYn" value="<c:out value='${schedule.csSalesApprovalYn}'/>">
                            <div class="sched-inline">
                                <%-- 이름은 직접 입력. 고른 장비의 Main DB(Snowflake) "SSM" 이름은 입력 칸의 추천 목록(datalist)으로 나온다 --%>
                                <input type="text" class="form-control" id="my-schedule-form-cs-sales-name" name="csSalesName" list="my-schedule-form-cs-sales-ssm" maxlength="50"
                                       placeholder="CS Sales 이름" aria-label="CS Sales 이름" autocomplete="off" value="<c:out value='${schedule.csSalesName}'/>">
                                <datalist id="my-schedule-form-cs-sales-ssm"></datalist>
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
                <div class="sched-row" data-show="notiRow">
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

                        <%-- 기존노티 (724 Standby 는 노티요청): 최근 노티 목록 + 노티 없음. 퍼블 확인용 샘플 2줄 --%>
                        <div data-show="notiOld">
                            <div class="scroll-box mt-2">
                                <table class="table jambo_table">
                                    <thead>
                                    <tr><th>Notification No</th><th>Description</th><th>Creation Date</th><th>Check</th></tr>
                                    </thead>
                                    <tbody id="my-schedule-form-noti-list">
                                    <tr><td>600005817551</td><td>SVA_accessory replacement</td><td>2026-04-15</td><td><input class="form-check-input" type="radio" name="notiPick" value="600005817551" aria-label="600005817551 선택"></td></tr>
                                    <tr><td>600005813990</td><td>Noise_Gantry speaker</td><td>2026-04-09</td><td><input class="form-check-input" type="radio" name="notiPick" value="600005813990" aria-label="600005813990 선택"></td></tr>
                                    <tr><td>노티 없음</td><td></td><td></td><td><input class="form-check-input" type="radio" name="notiPick" id="my-schedule-form-noti-pick-none" value="NONE" aria-label="노티 없음 선택" ${schedule.notiCheckType eq 3 ? 'checked' : ''}></td></tr>
                                    </tbody>
                                </table>
                            </div>

                        </div>

                        <%-- 노티 번호 직접 입력 (저장할 때 확인): 목록에서 "노티 없음"을 골랐을 때, 목록을 받지 않는 Service 는 기존노티를 고르면 바로.
                             확인불가는 UI 와 APP 의 Service 만 --%>
                        <div class="sched-sub" id="my-schedule-form-noti-no-box" data-show="notiManual">
                            <p class="guide-text mb-1">노티 번호를 적어주세요.<span data-show="notiUnknown"> (번호를 모른다면 "확인불가" 선택해 주세요.)</span></p>
                            <div class="sched-inline">
                                <input type="text" class="form-control sched-noti-input" id="my-schedule-form-noti-no-input" maxlength="12" inputmode="numeric" autocomplete="off"
                                       data-noti-no aria-label="노티 번호">
                                <div class="form-check" data-show="notiUnknown">
                                    <input class="form-check-input" type="checkbox" id="my-schedule-form-noti-unknown" ${schedule.notiCheckType eq 3 ? 'checked' : ''}>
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

                <div class="ln_solid"></div>

                <%-- Real-time Monitor: 등록(표시) / 숨김 둘 중 하나. 처음은 등록. Escalation 은 묻지 않고 숨김 --%>
                <input type="hidden" name="status" value="숨김" data-show="monitorHidden" disabled>
                <div class="sched-row" data-show="monitor">
                    <div class="sched-label">Real-time Monitor</div>
                    <div class="sched-field">
                        <p class="guide-text mb-1">Real-time Monitor에 스케줄을 표시하시겠습니까?</p>
                        <div class="btn-group sched-monitor" role="group" aria-label="Real-time Monitor 표시">
                            <input type="radio" class="btn-check" name="status" id="my-schedule-form-status-display" value="등록" autocomplete="off" ${schedule.status ne '숨김' ? 'checked' : ''}>
                            <label class="btn btn-default" for="my-schedule-form-status-display">네(Display)</label>
                            <input type="radio" class="btn-check" name="status" id="my-schedule-form-status-hidden" value="숨김" autocomplete="off" ${schedule.status eq '숨김' ? 'checked' : ''}>
                            <label class="btn btn-default" for="my-schedule-form-status-hidden">아니요(Hidden)</label>
                        </div>
                    </div>
                </div>
            </div>

            <div class="modal-footer">
                <button type="submit" class="btn btn-success" id="my-schedule-form-save">저장</button>
                <button type="button" class="btn btn-dark" data-bs-dismiss="modal">닫기</button>
            </div>
        </form>
    </div>
</div>

<%-- 저장 확인 팝업: [저장]을 누르면 입력한 내용을 표로 보여 주고 저장할지 묻는다 (등록 팝업 위, siemens.modal.stack).
     표는 스크립트가 폼 값으로 채운다 (값이 없는 항목과 숨긴 항목은 뺀다) --%>
<div class="modal" id="my-schedule-form-confirm-modal" tabindex="-1" aria-labelledby="my-schedule-form-confirm-title" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-dialog-scrollable modal-sm sched-confirm-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title" id="my-schedule-form-confirm-title">저장 확인</h5>
            </div>
            <div class="modal-body">
                <table class="table sched-confirm-table">
                    <tbody id="my-schedule-form-confirm-list"></tbody>
                </table>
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

        const scheduleForm = document.getElementById('my-schedule-form');

        // 01. WorkType, ServiceType 선택값에 따라 폼을 동적으로 변경
        const rules  = JSON.parse(scheduleForm.dataset.rules);
        const funcLocRadio = document.getElementById('my-schedule-form-search-type-func-loc');
        const dummyRadio = document.getElementById('my-schedule-form-search-type-dummy');
        const equipList = document.getElementById('my-schedule-form-equip-list');
        // 수정 화면에서 저장된 CS Sales 승인이 있는지 (1: 승인, 2: 미승인)
        const savedSales = ['1', '2'].includes(scheduleForm.elements.csSalesApprovalYn.value);

        // 고른 장비의 계약 상태(Contract Status) 규칙. 이름은 ScheduleType.ContractRule 과 같다
        //   block: 진행할 수 없는 계약 상태 → 안내 문구
        //   notInstall: 계약 상태가 Installation 이 아닐 때 BLOCK(진행 불가) / WARN(알리고 진행), notInstallText: 그때의 안내 문구
        const vipBlockText = 'Installation 또는 On Call 상태의 장비는 VIP Visit 노티를 발행할 수 없습니다.\n계약 상태 확인해 주세요.';
        const notInstallText = '해당 장비의 계약 상태는 "Installation" 이 아닙니다.';
        const contractRules = {
            SERVICE: { block: { 'Installation': '아직 설치 중인 장비입니다.\nInstallation 노티로 요청해 주세요.' } },
            INSTALL: { block: {}, notInstall: 'BLOCK', notInstallText: notInstallText },
            INSTALL_WARN: { block: {}, notInstall: 'WARN', notInstallText: notInstallText },
            VIP: { block: { 'Installation': vipBlockText, 'On Call': vipBlockText } },
            SUPPORT: { block: { 'Installation': '해당 장비의 계약 상태는 "Installation" 이라 Support 노티를 요청할 수 없습니다.' } },
            ANY: { block: {} }
        };

        // 필드별 노출 조건
        const ruleItems = {
            // one-day, long-term 체크
            long: function () { return checked('dateType') == '1' },
            // 하단 service 노출 여부
            service: function () { return checked('workType') === rules.workService; },
            // 하단 location 위치 입력 여부
            location: function () { return checked('workType') === rules.workMobileWork; },
            // 하단 Stand by 입력 여부 (Mobile Work 는 모든 팀, Service 는 CSE 팀의 규칙에 있을 때)
            standBy: function () {
                if (checked('workType') === rules.workMobileWork) return true;
                return rules.team === 'CSE' && !!rule().standBy;
            },
            // 하단 통화연결 입력 여부 (Service 가 아니면 모든 팀, Service 는 CSE 팀만)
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
            // CS Sales 승인: On Call 장비를 골랐을 때 (수정 화면은 다시 고르기 전까지 저장된 승인이 있으면)
            csSales: function () {
                if (!rule().csSales || isDummy()) return false;
                const pick = pickedEquip();
                return pick ? pick.dataset.contractStatus === 'On Call' : savedSales;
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
            // 노티 번호 직접 입력: 목록에서 "노티 없음"을 골랐을 때. 목록이 없는 Service 는 기존노티를 고르면 바로
            notiManual: function () {
                if (rule().notiList) return ruleItems.notiOld() && checked('notiPick') === 'NONE';
                return ruleItems.notiReq() && checked('notiCheckType') === '2';
            },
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
            // 728- 은 Functional Location 으로 찾을 때만
            document.getElementById('my-schedule-form-search-prefix').hidden = checked('searchType') !== 'FUNC_LOC';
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

        // 검색 결과에서 고른 장비
        function pickedEquip() {
            return equipList.querySelector('input[name="equipPick"]:checked');
        }

        // RADIO CHANGE EVENT
        scheduleForm.addEventListener('change', function (e) {
            // if (e.target.name === 'workType' || e.target.name === 'service') resetEquip();

            // Dummy 를 받지 않는 Service 로 바꾸면 검색 구분을 Functional Location 으로 되돌린다
            if (e.target.name === 'service' && !rule().dummy && dummyRadio.checked) funcLocRadio.checked = true;

            // 체크 후 필드 갱신
            fieldApplyShow();
            fieldApplyText();
        });

        fieldApplyShow();
        fieldApplyText();

    })();
</script>
