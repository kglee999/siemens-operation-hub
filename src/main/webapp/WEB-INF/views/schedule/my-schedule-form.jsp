<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c"      uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%-- 스케쥴 등록 / 수정 팝업 (My Schedule).
     항목마다 data-show 에 표시 조건의 이름을 적고, 스크립트의 SHOW 가 그 조건을 정한다. 조건은 Work Type, 팀, 고른 Service 의 규칙
     (ScheduleType 의 formOption, 컨트롤러가 폼의 data-rules 에 JSON 으로 넣는다)과 앞 항목의 선택으로 정해진다.
     숨긴 항목의 입력은 꺼(disabled) 두므로 확인 표와 저장 값에서 빠진다. --%>
<c:set var="isModify" value="${not empty schedule}"/>
<div class="modal fade" id="my-schedule-form-modal" tabindex="-1" aria-labelledby="my-schedule-form-title" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-dialog-scrollable modal-lg">
        <form class="modal-content sched-form" id="my-schedule-form" data-rules="<c:out value='${rulesJson}'/>" novalidate>
            <input type="hidden" name="idx" value="<c:out value='${schedule.idx}'/>">
            <div class="modal-header">
                <h5 class="modal-title" id="my-schedule-form-title">${isModify ? 'Edit Schedule' : 'New Schedule'}</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>

            <div class="modal-body">
                <%-- 1) Schedule Period: One Day 는 Date 하나, Long-term 은 Start Date / End Date --%>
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
                            <div class="sched-period-item">
                                <label for="my-schedule-form-start-date" id="my-schedule-form-start-date-label">Date</label>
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

                <%-- Standby / 통화연결: CSE 팀만 --%>
                <div class="sched-row" data-show="cse">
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
                <div class="sched-row" data-show="cse">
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
                        <c:forEach var="t" items="travelTo:Travel to Time,arrivalTo:Arrival Time,startTime:Start Time,endTime:End Time">
                            <c:set var="timeKey" value="${t.split(':')[0]}"/>
                            <c:set var="timeTitle" value="${t.split(':')[1]}"/>
                            <div class="sched-time" ${timeKey eq 'travelTo' or timeKey eq 'arrivalTo' ? 'data-show="travel"' : ''}>
                                <span class="sched-time-label">${timeTitle}</span>
                                <select class="form-select" data-time="${timeKey}" data-part="hour" aria-label="${timeTitle} 시">
                                    <option value="">HH</option>
                                    <c:forEach var="hour" begin="0" end="23">
                                        <option><fmt:formatNumber value="${hour}" minIntegerDigits="2"/></option>
                                    </c:forEach>
                                </select>
                                <span>:</span>
                                <select class="form-select" data-time="${timeKey}" data-part="minute" aria-label="${timeTitle} 분">
                                    <option value="">MM</option>
                                    <c:forEach var="min" begin="0" end="55" step="5">
                                        <option><fmt:formatNumber value="${min}" minIntegerDigits="2"/></option>
                                    </c:forEach>
                                </select>
                            </div>
                        </c:forEach>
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
                                    <tr><th>End User FLOC KR</th><th>Equipment Name</th><th>Location</th><th>Contract Status</th><th>Check</th></tr>
                                    </thead>
                                    <tbody id="my-schedule-form-equip-list">
                                    <%-- 퍼블 확인용 샘플 7줄 (Search 조회를 붙이면 스크립트가 그린 결과로 바뀐다). On Call 장비는 data-ssm 에 CS Sales 이름 목록 --%>
                                    <tr><td>서울샘플병원</td><td>SOMATOM Force</td><td>본관 B1 CT실</td><td>Full Service</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000001" data-func-loc="728-106381" data-contract-status="Full Service" aria-label="선택"></td></tr>
                                    <tr><td>서울샘플병원</td><td>MAGNETOM Vida</td><td>본관 B1 MR실</td><td>On Call</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000002" data-func-loc="728-106382" data-contract-status="On Call" data-ssm='["김영업","이영업"]' aria-label="선택"></td></tr>
                                    <tr><td>부산샘플의료원</td><td>SOMATOM go.Top</td><td>응급센터 1층</td><td>Installation</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000003" data-func-loc="728-106383" data-contract-status="Installation" aria-label="선택"></td></tr>
                                    <tr><td>부산샘플의료원</td><td>Biograph Vision</td><td>핵의학과 2층</td><td>On Call</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000004" data-func-loc="728-106384" data-contract-status="On Call" data-ssm='["박영업"]' aria-label="선택"></td></tr>
                                    <tr><td>대구샘플대학교병원</td><td>ARTIS icono</td><td>심혈관센터 3층</td><td>Full Service</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000005" data-func-loc="728-106385" data-contract-status="Full Service" aria-label="선택"></td></tr>
                                    <tr><td>광주샘플병원</td><td>MAGNETOM Sola</td><td>영상의학과 1층</td><td>Warranty</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000006" data-func-loc="728-106386" data-contract-status="Warranty" aria-label="선택"></td></tr>
                                    <tr><td>대전샘플병원</td><td>YSIO X.pree</td><td>외래동 2층</td><td>On Call</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000007" data-func-loc="728-106387" data-contract-status="On Call" data-ssm='["최영업","정영업","한영업"]' aria-label="선택"></td></tr>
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
                        <div class="sched-sub sched-cs-sales" id="my-schedule-form-cs-sales" data-show="sales">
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
                     아니요(노티요청): 신규노티(Repair / PM / QM 은 노티 제목 + Priority, Sales Support 는 BL) / 기존노티(노티 목록, 노티 없음 → 번호 입력 또는 확인불가)
                     724 Standby 는 노티있음 / 노티요청만 고른다 --%>
                <div class="sched-row" data-show="noti">
                    <div class="sched-label">Notification Request</div>
                    <div class="sched-field">
                        <div data-show="notiAsk">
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

                        <%-- 노티 제목 / Priority: 신규노티의 Repair / PM / QM, 그리고 Escalation (ESCA_ 로 시작). 둘 다 저장할 때 확인 --%>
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

                        <%-- 기존노티: 장비의 최근 노티 목록 + 노티 없음. 퍼블 확인용 샘플 2줄 --%>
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

                            <%-- 노티 없음: 노티 번호 직접 입력 (저장할 때 확인) 또는 확인불가 --%>
                            <div class="sched-sub" id="my-schedule-form-noti-no-box" data-show="notiManual">
                                <p class="guide-text mb-1">노티 번호를 적어주세요.</p>
                                <div class="sched-inline">
                                    <input type="text" class="form-control sched-noti-input" id="my-schedule-form-noti-no-input" maxlength="12" inputmode="numeric" autocomplete="off"
                                           data-noti-no aria-label="노티 번호">
                                    <div class="form-check">
                                        <input class="form-check-input" type="checkbox" id="my-schedule-form-noti-unknown" ${schedule.notiCheckType eq 3 ? 'checked' : ''}>
                                        <label class="form-check-label" for="my-schedule-form-noti-unknown">확인불가</label>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <%-- 저장할 노티 번호: 노티있음의 번호, 목록에서 고른 노티, "노티 없음"이면 직접 입력한 번호 (스크립트가 채운다) --%>
                        <input type="hidden" name="notiNo" value="<c:out value='${schedule.notiNo}'/>">

                        <%-- UI Number: UI 만. Modality + Project Number(숫자 3자리) / Update Year(숫자 2자리) / Update Type 을 골라
                             "AX002 / 26 / P" 형식으로 uiNumber 에 넣는다 (스크립트가 채운다). 비워 두면 저장하지 않고, 일부만 넣으면 저장할 때 알린다 --%>
                        <div class="sched-sub" data-show="descUi">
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

                        <%-- Project No: Installation / Relocation / CDV/Uplift / Initial Training. 비워 두어도 저장 진행 --%>
                        <div class="sched-sub" data-show="descProject">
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

                <%-- Real-time Monitor: 등록(표시) / 숨김 둘 중 하나. 처음은 등록 --%>
                <div class="sched-row">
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
<div class="modal fade" id="my-schedule-form-confirm-modal" tabindex="-1" aria-labelledby="my-schedule-form-confirm-title" aria-hidden="true">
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

        // Service 별 규칙 (ScheduleType 의 formOption). 컨트롤러가 data-rules 에 JSON 으로 넣는다
        //   team: 담당자 팀, workService / workMobileWork: Work Type 코드, services: Service 코드 → 규칙
        //   규칙: equip(장비 / Contract Status 규칙 { block, notInstall, notInstallText, sales }), dummy, noti(FULL / SIMPLE), notiPrefix,
        //         newNoti(TITLE / BL), desc(PROJECT / UI / ESCALATION), mail, customer, travel
        const RULES = JSON.parse(scheduleForm.dataset.rules);

        function field(name) {
            return scheduleForm.elements[name];
        }

        // 고른 라디오의 값 (꺼진 항목은 고르지 않은 것으로 본다)
        function checked(name) {
            const radio = scheduleForm.querySelector('input[name="' + name + '"]:checked:not(:disabled)');
            return radio ? radio.value : '';
        }

        // 고른 Service 의 규칙. Work Type 이 Service 가 아니거나 Service 를 고르지 않았으면 빈 규칙
        function rule() {
            if (checked('workType') !== RULES.workService) return {};
            return RULES.services[checked('service')] || {};
        }

        const searchPrefix = document.getElementById('my-schedule-form-search-prefix');
        const funcLocRadio = document.getElementById('my-schedule-form-search-type-func-loc');
        const dummyRadio = document.getElementById('my-schedule-form-search-type-dummy');
        const equipList = document.getElementById('my-schedule-form-equip-list');

        const csSales = document.getElementById('my-schedule-form-cs-sales');
        const csSalesName = document.getElementById('my-schedule-form-cs-sales-name');
        const csSalesSsm = document.getElementById('my-schedule-form-cs-sales-ssm');
        const csSalesNone = document.getElementById('my-schedule-form-cs-sales-none');
        // 수정 화면에서 저장된 CS Sales 승인이 있는지 (장비를 다시 고르기 전까지 승인 칸을 보인다)
        let savedSales = field('csSalesApprovalYn').value === '1' || field('csSalesApprovalYn').value === '2';

        const notiHasBox = document.getElementById('my-schedule-form-noti-has-box');
        const notiHasInput = document.getElementById('my-schedule-form-noti-has-input');
        const notiList = document.getElementById('my-schedule-form-noti-list');
        const notiNoBox = document.getElementById('my-schedule-form-noti-no-box');
        const notiNoInput = document.getElementById('my-schedule-form-noti-no-input');
        const notiUnknown = document.getElementById('my-schedule-form-noti-unknown');
        const notiTitleBox = document.getElementById('my-schedule-form-noti-title-box');
        const notiTitleInput = document.getElementById('my-schedule-form-noti-title-input');
        const notiPriorityInput = document.getElementById('my-schedule-form-noti-priority-input');
        const blSelect = document.getElementById('my-schedule-form-bl');
        let lastEscalation = false;

        function pickedEquip() {
            return equipList.querySelector('input[name="equipPick"]:checked');
        }

        function isDummy() {
            return !!rule().dummy && dummyRadio.checked;
        }

        // 노티 번호 안내: "6으로 시작하는 12자리 숫자" (UI 는 9로)
        function notiNoGuide() {
            const prefix = rule().notiPrefix || '6';
            return prefix + (prefix === '9' ? '로' : '으로') + ' 시작하는 12자리 숫자';
        }

        // ----- 항목별 표시 조건 (data-show 의 이름). 숨긴 항목의 입력은 꺼서 확인 표와 저장 값에서 빠진다 -----
        const SHOW = {
            long: function () { return checked('dateType') === '1'; },
            service: function () { return checked('workType') === RULES.workService; },
            location: function () { return checked('workType') === RULES.workMobileWork; },
            cse: function () { return RULES.team === 'CSE'; },
            travel: function () { return RULES.team === 'CSE' && !!rule().travel; },
            equip: function () { return !!rule().equip; },
            dummyToggle: function () { return !!rule().dummy; },
            equipSearch: function () { return !isDummy(); },
            dummy: function () { return isDummy(); },
            sales: function () {
                const contract = rule().equip;
                if (!contract || !contract.sales || isDummy()) return false;
                const pick = pickedEquip();
                return pick ? pick.dataset.contractStatus === 'On Call' : savedSales;
            },
            mail: function () { return !!rule().mail; },
            noti: function () { return !!rule().noti || rule().desc === 'ESCALATION'; },
            notiAsk: function () { return !!rule().noti; },
            notiHas: function () { return checked('notiRelease') === '1'; },
            notiReq: function () { return checked('notiRelease') === '2' && rule().noti === 'FULL'; },
            notiTitle: function () {
                return rule().desc === 'ESCALATION' || (rule().newNoti === 'TITLE' && SHOW.notiReq() && checked('notiCheckType') === '1');
            },
            notiBl: function () { return rule().newNoti === 'BL' && SHOW.notiReq() && checked('notiCheckType') === '1'; },
            notiOld: function () { return SHOW.notiReq() && checked('notiCheckType') === '2'; },
            notiManual: function () { return checked('notiPick') === 'NONE'; },
            descUi: function () { return rule().desc === 'UI'; },
            descProject: function () { return rule().desc === 'PROJECT'; },
            customer: function () { return !!rule().customer; },
            customerInfo: function () { return checked('customerYn') === 'Y'; }
        };

        // 위에서부터 항목을 보이고 숨긴다 (앞 항목의 선택이 뒤 항목의 표시를 정하고, 숨은 영역 안의 항목도 숨긴다)
        function applyShow() {
            scheduleForm.querySelectorAll('[data-show]').forEach(function (el) {
                const on = SHOW[el.dataset.show]() && !el.parentElement.closest('[data-show][hidden]');
                el.hidden = !on;
                const fields = el.matches('input, select, textarea') ? [el] : el.querySelectorAll('input, select, textarea');
                fields.forEach(function (f) { f.disabled = !on; });
            });
        }

        // 선택이 바뀔 때마다 표시와 화면 문구, 노티 번호를 다시 맞춘다
        function sync() {
            applyShow();
            // Dummy 가 없는 Service 인데 Dummy 가 골라져 있으면 검색 구분을 Functional Location 으로 바꾸고 표시를 한 번 더 맞춘다
            if (!rule().dummy && dummyRadio.checked) {
                funcLocRadio.checked = true;
                applyShow();
            }
            // 확인불가면 노티 번호 칸은 끈다
            if (notiUnknown.checked) notiNoInput.disabled = true;

            const r = rule();
            document.getElementById('my-schedule-form-start-date-label').textContent = SHOW.long() ? 'Start Date' : 'Date';
            searchPrefix.hidden = checked('searchType') !== 'FUNC_LOC';
            document.getElementById('my-schedule-form-mail-text').textContent = r.mail ? 'CCC로 ' + r.mail + ' 승인 메일을 전달했습니까?' : '';
            scheduleForm.querySelectorAll('[data-noti-no]').forEach(function (input) { input.placeholder = notiNoGuide(); });

            // Escalation 의 노티 제목은 ESCA_ 로 시작한다 (Escalation 을 벗어나면 손대지 않은 ESCA_ 는 지운다)
            const escalation = r.desc === 'ESCALATION';
            notiTitleInput.placeholder = escalation ? 'ESCA_' : '예) Table Problem';
            if (escalation !== lastEscalation) {
                if (escalation && !notiTitleInput.value) notiTitleInput.value = 'ESCA_';
                if (!escalation && notiTitleInput.value === 'ESCA_') notiTitleInput.value = '';
                lastEscalation = escalation;
            }

            syncNotiNo();
        }

        // ----- 노티 번호: 노티있음이면 그 칸, 기존노티면 목록에서 고른 노티, "노티 없음"이면 직접 입력한 번호 (확인불가는 빈 값) -----
        function syncNotiNo() {
            let no = '';
            if (!notiHasBox.hidden) {
                no = notiHasInput.value.trim();
            } else {
                const pick = checked('notiPick');
                if (pick === 'NONE') no = notiNoBox.hidden || notiUnknown.checked ? '' : notiNoInput.value.trim();
                else no = pick;
            }
            field('notiNo').value = no;
        }

        // 저장 전 확인: 노티 번호를 적는 칸이 보이면 Service 의 첫 자리로 시작하는 12자리 숫자. 맞으면 true
        async function checkNotiNo() {
            let input = null;
            if (!notiHasBox.hidden) input = notiHasInput;
            else if (!notiNoBox.hidden && !notiUnknown.checked) input = notiNoInput;
            if (!input) return true;

            const prefix = rule().notiPrefix || '6';
            if (new RegExp('^' + prefix + '\\d{11}$').test(input.value.trim())) return true;
            input.classList.add('is-invalid');
            await siemens.alert('노티 번호는 ' + notiNoGuide() + '로 입력해 주세요.');
            input.focus();
            return false;
        }

        // 저장 전 확인: 노티 제목 칸이 보이면 제목과 Priority 둘 다 필요. 맞으면 true
        async function checkNotiTitle() {
            if (notiTitleBox.hidden) return true;
            if (!notiTitleInput.value.trim()) {
                await siemens.alert('노티 제목을 입력해 주세요.');
                notiTitleInput.focus();
                return false;
            }
            if (!notiPriorityInput.value) {
                await siemens.alert('Priority 를 선택해 주세요.');
                notiPriorityInput.focus();
                return false;
            }
            return true;
        }

        // ----- UI Number: 네 칸을 "AX002 / 26 / P" 로 합쳐 uiNumber 에 넣는다 -----
        const uiModality = document.getElementById('my-schedule-form-ui-modality');
        const uiProject = document.getElementById('my-schedule-form-ui-project');
        const uiYear = document.getElementById('my-schedule-form-ui-year');
        const uiType = document.getElementById('my-schedule-form-ui-type');
        const uiParts = [uiModality, uiProject, uiYear, uiType];

        // 네 칸이 모두 비면 빈 값, 아니면 합친 값
        function syncUiNumber() {
            const empty = uiParts.every(function (el) { return !el.value.trim(); });
            field('uiNumber').value = empty ? ''
                : uiModality.value + uiProject.value.trim() + ' / ' + uiYear.value.trim() + ' / ' + uiType.value;
        }

        // 숫자 칸은 숫자만 남긴다
        [uiProject, uiYear].forEach(function (input) {
            input.addEventListener('input', function () {
                input.value = input.value.replace(/\D/g, '');
            });
        });
        uiParts.forEach(function (el) {
            el.addEventListener('input', syncUiNumber);
            el.addEventListener('change', syncUiNumber);
        });

        // 수정 화면: 저장된 "AX002 / 26 / P" 를 네 칸으로 나눈다
        const savedUi = /^([A-Z]{2})(\d{3}) \/ (\d{2}) \/ ([A-Z])$/.exec(field('uiNumber').value);
        if (savedUi) {
            uiModality.value = savedUi[1];
            uiProject.value = savedUi[2];
            uiYear.value = savedUi[3];
            uiType.value = savedUi[4];
        }

        // 저장 전 확인: UI Number 칸이 보이면 비워 두거나, 넣으려면 네 칸 모두 (Project Number 숫자 3자리, Update Year 숫자 2자리). 맞으면 true
        async function checkUiNumber() {
            if (field('uiNumber').disabled || !field('uiNumber').value) return true;
            const checks = [
                [uiModality, !!uiModality.value, 'UI Number 의 Modality 를 선택해 주세요.'],
                [uiProject, /^\d{3}$/.test(uiProject.value), 'UI Number 의 Project Number 는 숫자 3자리로 입력해 주세요.'],
                [uiYear, /^\d{2}$/.test(uiYear.value), 'UI Number 의 Update Year 는 숫자 2자리로 입력해 주세요.'],
                [uiType, !!uiType.value, 'UI Number 의 Update Type 을 선택해 주세요.']
            ];
            const wrong = checks.find(function (check) { return !check[1]; });
            if (!wrong) return true;
            await siemens.alert(wrong[2]);
            wrong[0].focus();
            return false;
        }

        // ----- CS Sales 승인 (On Call 장비) -----
        // 승인 구분(csSalesApprovalYn): 이름이 있으면 1(승인), 미승인이면 2, 둘 다 없으면 빈 값
        function syncCsSalesApproval() {
            field('csSalesApprovalYn').value = csSalesNone.checked ? '2' : (csSalesName.value.trim() ? '1' : '');
        }

        // 이름과 미승인은 둘 중 하나: 이름을 입력하면 미승인 해제, 미승인을 고르면 이름 비움
        csSalesName.addEventListener('input', function () {
            if (csSalesName.value.trim()) csSalesNone.checked = false;
            syncCsSalesApproval();
        });
        csSalesNone.addEventListener('change', function () {
            if (csSalesNone.checked) csSalesName.value = '';
            syncCsSalesApproval();
        });

        // 승인 값을 비운다 (장비를 바꾸거나 Service 가 바뀔 때)
        function clearCsSales(ssmList) {
            csSalesName.value = '';
            csSalesNone.checked = false;
            savedSales = false;
            syncCsSalesApproval();
            csSalesSsm.innerHTML = siemens.util.options(ssmList || []);
        }

        // ----- 장비 선택: 결과 줄(Check 라디오 또는 줄의 아무 곳)을 누르면 그 장비를 고른다 -----
        // 고른 Service 의 Contract Status 규칙으로 검사한다: block 의 상태면 고르지 않고 알린다, notInstall 이 BLOCK / WARN 이고 Installation 이 아니면 막거나 알린다.
        // 결과 줄의 Check 라디오는 <input type="radio" name="equipPick" data-contract-status="..." data-ssm='["이름", ...]'> 로 그린다
        equipList.addEventListener('click', async function (e) {
            const row = e.target.closest('tr');
            const pick = row && row.querySelector('input[name="equipPick"]');
            if (!pick || pick.dataset.picked === 'true') return;

            const previous = equipList.querySelector('input[name="equipPick"][data-picked="true"]');
            const contract = rule().equip || {};
            const status = pick.dataset.contractStatus;
            let block = (contract.block || {})[status];
            if (!block && contract.notInstall === 'BLOCK' && status !== 'Installation') block = contract.notInstallText;
            if (block) {
                // 고르기 전 상태로 돌린다
                pick.checked = false;
                if (previous) previous.checked = true;
                sync();
                await siemens.alert(block);
                return;
            }

            if (previous) delete previous.dataset.picked;
            pick.checked = true;
            pick.dataset.picked = 'true';
            clearCsSales(JSON.parse(pick.dataset.ssm || '[]'));
            sync();
            if (contract.notInstall === 'WARN' && status !== 'Installation') await siemens.alert(contract.notInstallText);
        });

        // 고른 장비를 지운다 (Service 가 바뀌면 Contract Status 규칙도 바뀌므로 다시 고른다)
        function resetEquip() {
            equipList.querySelectorAll('input[name="equipPick"]').forEach(function (radio) {
                radio.checked = false;
                delete radio.dataset.picked;
            });
            clearCsSales();
        }

        // ----- 선택이 바뀌면 표시를 다시 맞춘다 -----
        scheduleForm.addEventListener('change', function (e) {
            const target = e.target;
            if (target.name === 'workType' || target.name === 'service') resetEquip();
            if (target === notiUnknown && notiUnknown.checked) {
                notiNoInput.value = '';
                notiNoInput.classList.remove('is-invalid');
            }
            sync();

            // 새로 보인 입력 칸으로 옮겨 간다
            if (target.name === 'notiCheckType' && !notiTitleBox.hidden && !notiTitleInput.value) notiTitleInput.focus();
            if (target.name === 'notiRelease' && !notiHasBox.hidden) notiHasInput.focus();
            if (target.name === 'notiPick' && !notiNoBox.hidden && !notiNoInput.disabled) notiNoInput.focus();
        });

        // 노티 번호 칸: 숫자만 남기고 notiNo 를 맞춘다
        scheduleForm.addEventListener('input', function (e) {
            if (!e.target.matches('[data-noti-no]')) return;
            e.target.value = e.target.value.replace(/\D/g, '');
            e.target.classList.remove('is-invalid');
            syncNotiNo();
        });

        // 수정 화면: 저장된 노티 번호를 그 칸에 넣는다 (기존노티의 번호가 목록에 없으면 "노티 없음" + 직접 입력)
        const savedNotiNo = field('notiNo').value;
        if (savedNotiNo && checked('notiRelease') === '1') {
            notiHasInput.value = savedNotiNo;
        } else if (savedNotiNo && checked('notiCheckType') === '2') {
            const listed = notiList.querySelector('input[name="notiPick"][value="' + CSS.escape(savedNotiNo) + '"]');
            if (listed) {
                listed.checked = true;
            } else {
                document.getElementById('my-schedule-form-noti-pick-none').checked = true;
                notiNoInput.value = savedNotiNo;
            }
        }
        sync();

        // ----- [저장]: 입력한 내용을 저장 확인 팝업(등록 팝업 위)에 표로 보이고 저장할지 묻는다 -----
        const confirmModal = document.getElementById('my-schedule-form-confirm-modal');
        const confirmList = document.getElementById('my-schedule-form-confirm-list');
        let confirmSaved = false;

        // 켜져 있는 입력의 값 (숨긴 항목이나 화면에 없는 칸은 빈 값)
        function val(name) {
            const el = field(name);
            return el && !el.disabled && typeof el.value === 'string' ? el.value.trim() : '';
        }

        // 고른 라디오의 라벨 글자 (없거나 꺼져 있으면 빈 값)
        function checkedLabel(name) {
            const radio = scheduleForm.querySelector('input[name="' + name + '"]:checked:not(:disabled)');
            const label = radio && scheduleForm.querySelector('label[for="' + radio.id + '"]');
            return label ? label.textContent.trim() : '';
        }

        // 시 : 분 (둘 다 골라야 값, 숨긴 시간은 빈 값)
        function timeText(key) {
            const hour = scheduleForm.querySelector('[data-time="' + key + '"][data-part="hour"]');
            const minute = scheduleForm.querySelector('[data-time="' + key + '"][data-part="minute"]');
            return !hour.disabled && hour.value && minute.value ? hour.value + ':' + minute.value : '';
        }

        // 확인 표의 [제목, 값] 목록. 값이 없는 항목은 뺀다
        function confirmRows() {
            const rows = [];

            if (SHOW.long()) {
                rows.push(['Start Date', val('startDate')]);
                rows.push(['End Date', val('endDate')]);
            } else {
                rows.push(['Date', val('startDate')]);
            }
            rows.push(['Work Type', checkedLabel('workType')]);
            rows.push(['Service', checkedLabel('service')]);
            rows.push(['Location', val('location')]);
            rows.push(['Standby', checkedLabel('standBy')]);
            rows.push(['통화연결', checkedLabel('callAvailable')]);
            [['travelTo', 'Travel to'], ['arrivalTo', 'Arrival'], ['startTime', 'Start Time'], ['endTime', 'End Time']].forEach(function (time) {
                rows.push([time[1], timeText(time[0])]);
            });

            // 장비: Dummy 면 직접 입력한 값, 아니면 검색 결과에서 고른 줄
            if (SHOW.equip() && isDummy()) {
                rows.push(['Hospital Name', val('hospitalName')]);
                rows.push(['Equipment Name', val('equipmentName')]);
                rows.push(['Functional Location', 'Dummy']);
            } else if (SHOW.equip() && pickedEquip()) {
                const equip = pickedEquip();
                const cells = equip.closest('tr').cells;
                rows.push(['Hospital Name', cells[0].textContent.trim()]);
                rows.push(['Equipment Name', cells[1].textContent.trim()]);
                rows.push(['Functional Location', siemens.util.nvl(equip.dataset.funcLoc, '')]);
                rows.push(['Contract Status', siemens.util.nvl(equip.dataset.contractStatus, '')]);
            }
            if (!csSales.hidden) rows.push(['Sales Approval', val('csSalesApprovalYn') === '2' ? '미승인' : val('csSalesName')]);
            rows.push(['CCC 승인 메일', checkedLabel('emailSentYn')]);

            // 노티
            const release = checked('notiRelease');
            rows.push(['Noti Release', siemens.util.nvl({ '1': '노티있음', '2': '노티요청' }[release], '')]);
            const notiNo = !notiNoBox.hidden && notiUnknown.checked ? '확인불가' : val('notiNo');
            rows.push(['Noti No.', [checkedLabel('notiCheckType'), notiNo].filter(Boolean).join(' / ')]);
            rows.push(['BL', blSelect.disabled ? '' : blSelect.value]);
            rows.push(['Noti Title', val('notiTitle')]);
            rows.push(['Priority', val('notiPriority')]);
            rows.push(['UI Number', val('uiNumber')]);
            rows.push(['Project No', val('projectNo')]);
            rows.push(['Customer Name', val('customerName')]);
            rows.push(['Email', val('customerEmail')]);
            rows.push(['Real-time Monitor', checkedLabel('status')]);

            return rows.filter(function (row) { return row[1]; });
        }

        scheduleForm.addEventListener('submit', async function (e) {
            e.preventDefault();
            sync();
            if (!await checkNotiNo() || !await checkNotiTitle() || !await checkUiNumber()) return;

            // 표는 글자로만 채운다 (입력 값에 HTML 이 있어도 실행되지 않게)
            confirmList.replaceChildren();
            confirmRows().forEach(function (row) {
                const tr = confirmList.insertRow();
                const th = document.createElement('th');
                th.textContent = row[0];
                tr.appendChild(th);
                tr.insertCell().textContent = row[1];
            });

            confirmSaved = false;
            confirmModal.addEventListener('shown.bs.modal', () => document.getElementById('my-schedule-form-confirm-ok').focus(), { once: true });
            await siemens.modal.stack(confirmModal);
            if (!confirmSaved) return;

            // 저장 호출: 컨트롤러의 insert / update 를 살리면 여기서 siemens.fetch.postJson 으로 보낸다 (아래 주석의 collect / 저장 처리)
        });

        document.getElementById('my-schedule-form-confirm-ok').addEventListener('click', function () {
            confirmSaved = true;
            bootstrap.Modal.getInstance(confirmModal).hide();
        });

        /*
        const modal = document.getElementById('my-schedule-form-modal');
        const form = document.getElementById('my-schedule-form');

        // 시 / 분 선택 → HHmm (둘 중 하나라도 비거나 꺼져 있으면 빈 값)
        function time(key) {
            const hour = form.querySelector('[data-time="' + key + '"][data-part="hour"]');
            const minute = form.querySelector('[data-time="' + key + '"][data-part="minute"]');
            return !hour.disabled && hour.value && minute.value ? hour.value + minute.value : '';
        }

        // 저장할 값: 폼 값(숨긴 항목은 꺼져 있어 빠진다) + 날짜는 yyyyMMdd, 시간은 HHmm.
        // 노티 없음의 확인불가는 notiCheckType 3. 화면에서만 쓰는 값(customerYn, notiPick)은 뺀다
        function collect() {
            const data = siemens.converter.toJson(form);
            data.startDate = (data.startDate || '').replace(/-/g, '');
            data.endDate = (data.endDate || '').replace(/-/g, '');
            ['travelTo', 'arrivalTo', 'startTime', 'endTime'].forEach(function (key) { data[key] = time(key); });
            if (!notiNoBox.hidden && notiUnknown.checked) data.notiCheckType = '3';
            delete data.customerYn;
            delete data.notiPick;
            return data;
        }

        // [저장]: 입력 확인 → 저장 전 확인 팝업 → 등록 / 수정 → 완료 알림 후 닫기 (화면은 onClose 의 결과 true 로 목록을 다시 조회한다)
        form.addEventListener('submit', async function (e) {
            e.preventDefault();

            if (!siemens.form.validate(form)) {
                await siemens.alert('입력하지 않은 항목이 있습니다.');
                return;
            }
            if (!await siemens.confirm('저장하시겠습니까?')) return;

            const data = collect();
            await siemens.fetch.postJson(data.idx ? '/schedule/my/update' : '/schedule/my/insert', data);
            await siemens.alert('저장되었습니다.');
            siemens.modal.close(modal, true);
        });
        */
    })();
</script>
