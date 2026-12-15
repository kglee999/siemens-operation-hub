<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c"      uri="jakarta.tags.core"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags"%>
<sec:authentication var="principal" property="principal" />

<c:set var="isModify" value="${not empty schedule}"/>
<div class="modal fade" id="my-schedule-form-modal" tabindex="-1" aria-labelledby="my-schedule-form-title" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-dialog-scrollable modal-lg">
        <form class="modal-content sched-form" id="my-schedule-form" novalidate>
            <input type="hidden" name="idx" value="<c:out value='${schedule.idx}'/>">
            <div class="modal-header">
                <h5 class="modal-title" id="my-schedule-form-title">${isModify ? 'Edit Schedule' : 'New Schedule'}</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>

            <div class="modal-body">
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
                        <%--<div class="sched-period mt-2">
                            <div class="sched-period-item">
                                <label for="my-schedule-form-start-date">Start Date</label>
                                <input type="date" class="form-control" id="my-schedule-form-start-date" name="startDate" value="<c:out value='${schedule.startDateInput}'/>" required>
                            </div>
                            <div class="sched-period-item">
                                <label for="my-schedule-form-end-date">End Date</label>
                                <input type="date" class="form-control" id="my-schedule-form-end-date" name="endDate" value="<c:out value='${schedule.endDateInput}'/>">
                            </div>
                        </div>--%>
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

                <%-- 3) Service: 팀(CSE / APP)에 맞는 목록. 고른 Service 의 Noti Type / Code 가 정해진다 --%>
                <div class="sched-row">
                    <div class="sched-label">Service</div>
                    <div class="sched-field">
                        <c:set var="serviceItemList" value="${principal.team == 'CSE' ? cseServiceList : appServiceList}" />
                        <div class="siemens-radio">
                            <c:forEach var="item" items="${cseServiceList}">
                                <div class="form-check form-check-inline">
                                    <input class="form-check-input" type="radio" name="service" id="my-schedule-form-service-${item.code}" value="${item.code}" ${item.code eq schedule.service ? 'checked' : ''}>
                                    <label class="form-check-label" for="my-schedule-form-service-${item.code}"><c:out value="${item.name}"/></label>
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                </div>

                <%-- Mobile Work: 일하는 장소 --%>
                <div class="sched-row">
                    <div class="sched-label"><label for="my-schedule-form-location">Location</label></div>
                    <div class="sched-field">
                        <input type="text" class="form-control" id="my-schedule-form-location" name="location" maxlength="200" placeholder="일하는 장소를 입력해 주세요." value="<c:out value='${schedule.location}'/>">
                    </div>
                </div>

                <%-- Standby --%>
                <div class="sched-row">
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

                <%-- 통화연결 --%>
                <div class="sched-row">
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

                <%-- Time Selection: 시(00~23) / 분(5분 단위). 저장할 때 HHmm 으로 합쳐 travelTo / arrivalTo / startTime / endTime 에 넣는다 --%>
                <div class="sched-row">
                    <div class="sched-label">Time Selection</div>
                    <div class="sched-field">
                        <div class="sched-time">
                            <span class="sched-time-label">Travel to Time</span>
                            <select class="form-select">
                                <option value="">HH</option>
                                <c:forEach var="hour" begin="0" end="23">
                                    <option><fmt:formatNumber value="${hour}" minIntegerDigits="2"/></option>
                                </c:forEach>
                            </select>
                            <span>:</span>
                            <select class="form-select">
                                <option value="">MM</option>
                                <c:forEach var="min" begin="0" end="55" step="5">
                                    <option><fmt:formatNumber value="${min}" minIntegerDigits="2"/></option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="sched-time">
                            <span class="sched-time-label">Arrival Time</span>
                            <select class="form-select">
                                <option value="">HH</option>
                                <c:forEach var="hour" begin="0" end="23">
                                    <option><fmt:formatNumber value="${hour}" minIntegerDigits="2"/></option>
                                </c:forEach>
                            </select>
                            <span>:</span>
                            <select class="form-select">
                                <option value="">MM</option>
                                <c:forEach var="min" begin="0" end="55" step="5">
                                    <option><fmt:formatNumber value="${min}" minIntegerDigits="2"/></option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="sched-time">
                            <span class="sched-time-label">Start Time</span>
                            <select class="form-select">
                                <option value="">HH</option>
                                <c:forEach var="hour" begin="0" end="23">
                                    <option><fmt:formatNumber value="${hour}" minIntegerDigits="2"/></option>
                                </c:forEach>
                            </select>
                            <span>:</span>
                            <select class="form-select">
                                <option value="">MM</option>
                                <c:forEach var="min" begin="0" end="55" step="5">
                                    <option><fmt:formatNumber value="${min}" minIntegerDigits="2"/></option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="sched-time">
                            <span class="sched-time-label">End Time</span>
                            <select class="form-select">
                                <option value="">HH</option>
                                <c:forEach var="hour" begin="0" end="23">
                                    <option><fmt:formatNumber value="${hour}" minIntegerDigits="2"/></option>
                                </c:forEach>
                            </select>
                            <span>:</span>
                            <select class="form-select">
                                <option value="">MM</option>
                                <c:forEach var="min" begin="0" end="55" step="5">
                                    <option><fmt:formatNumber value="${min}" minIntegerDigits="2"/></option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>
                </div>

                <%-- System Information: Functional Location / Serial No 로 검색해 장비를 고르거나, Dummy 로 직접 입력한다 (셋 중 하나, 처음은 Functional Location) --%>
                <div class="sched-row">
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
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="searchType" id="my-schedule-form-search-type-dummy" value="DUMMY" ${schedule.searchType eq 'DUMMY' ? 'checked' : ''}>
                                <label class="form-check-label" for="my-schedule-form-search-type-dummy">Dummy (직접 입력)</label>
                            </div>
                        </div>

                        <%-- 장비 검색 --%>
                        <div class="sched-inline mb-3">
                            <%-- Functional Location 은 앞에 728- 을 붙여 보여 준다 (화면 표시만, 값에는 넣지 않는다) --%>
                            <div class="input-group sched-search-key">
                                <span class="input-group-text" id="my-schedule-form-search-prefix" ${empty schedule.searchType or schedule.searchType eq 'FUNC_LOC' ? '' : 'hidden'}>728-</span>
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
                                <tr><td>부산샘플의료원</td><td>SOMATOM go.Top</td><td>응급센터 1층</td><td>Warranty</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000003" data-func-loc="728-106383" data-contract-status="Warranty" aria-label="선택"></td></tr>
                                <tr><td>부산샘플의료원</td><td>Biograph Vision</td><td>핵의학과 2층</td><td>On Call</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000004" data-func-loc="728-106384" data-contract-status="On Call" data-ssm='["박영업"]' aria-label="선택"></td></tr>
                                <tr><td>대구샘플대학교병원</td><td>ARTIS icono</td><td>심혈관센터 3층</td><td>Full Service</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000005" data-func-loc="728-106385" data-contract-status="Full Service" aria-label="선택"></td></tr>
                                <tr><td>광주샘플병원</td><td>MAGNETOM Sola</td><td>영상의학과 1층</td><td>Basic Service</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000006" data-func-loc="728-106386" data-contract-status="Basic Service" aria-label="선택"></td></tr>
                                <tr><td>대전샘플병원</td><td>YSIO X.pree</td><td>외래동 2층</td><td>On Call</td><td><input class="form-check-input" type="radio" name="equipPick" value="400000000007" data-func-loc="728-106387" data-contract-status="On Call" data-ssm='["최영업","정영업","한영업"]' aria-label="선택"></td></tr>
                                </tbody>
                            </table>
                        </div>

                        <%-- On Call 장비의 CS Sales 승인: 검색 결과에서 On Call 장비를 고르면 보인다.
                             이름을 입력하면 승인(csSalesApprovalYn 1), 미승인을 고르면 2. 다른 장비를 고르면 숨기고 값을 비운다 --%>
                        <div class="sched-sub sched-cs-sales" id="my-schedule-form-cs-sales" ${schedule.csSalesApprovalYn eq 1 or schedule.csSalesApprovalYn eq 2 ? '' : 'hidden'}>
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
                        <%-- Dummy 직접 입력 --%>
                        <%--<div class="sched-dummy">
                            <input type="text" class="form-control" name="hospitalName" maxlength="200" placeholder="Hospital Name" aria-label="Hospital Name" value="<c:out value='${schedule.hospitalName}'/>">
                            <input type="text" class="form-control" name="equipmentName" maxlength="200" placeholder="Equipment Name" aria-label="Equipment Name" value="<c:out value='${schedule.equipmentName}'/>">
                        </div>--%>
                    </div>
                </div>

                <%-- Sales Support: CCC 승인 메일 전달 여부 --%>
                <div class="sched-row">
                    <div class="sched-label">Mail Check</div>
                    <div class="sched-field">
                        <p class="guide-text mb-1">CCC로 승인 메일을 전달했습니까?</p>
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

                <%-- Notification Request --%>
                <div class="sched-row">
                    <div class="sched-label">Notification Request</div>
                    <div class="sched-field">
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

                        <%-- 신규노티 / 기존노티: 네 / 아니요 바로 밑에 같은 형식으로 --%>
                        <p class="guide-text mt-2 mb-1">새로 발행이 필요하면 "신규노티", 기존 사용하던 노티가 필요하다면 "기존노티"를 선택해 주세요.</p>
                        <div class="siemens-radio">
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="notiCheckType" id="my-schedule-form-noti-check-1" value="1" ${schedule.notiCheckType eq 1 ? 'checked' : ''}>
                                <label class="form-check-label" for="my-schedule-form-noti-check-1">신규노티</label>
                            </div>
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="notiCheckType" id="my-schedule-form-noti-check-2" value="2" ${schedule.notiCheckType eq 2 ? 'checked' : ''}>
                                <label class="form-check-label" for="my-schedule-form-noti-check-2">기존노티</label>
                            </div>
                        </div>
                        <%-- 신규노티의 노티 제목 / Priority: "신규노티"를 고를 때만 노티 목록 위에 보인다 (둘 다 저장할 때 확인).
                             기존노티를 고르면 숨기고 값을 비운다 --%>
                        <div class="sched-sub" id="my-schedule-form-noti-title-box" ${schedule.notiCheckType eq 1 ? '' : 'hidden'}>
                            <p class="guide-text mb-1">노티 제목과 Priority 입력해 주세요.</p>
                            <div class="sched-inline">
                                <input type="text" class="form-control sched-noti-title" id="my-schedule-form-noti-title-input" name="notiTitle" maxlength="200" autocomplete="off"
                                       placeholder="예) Table Problem / ESCA_" aria-label="노티 제목" value="<c:out value='${schedule.notiTitle}'/>">
                                <select class="form-select sched-priority" id="my-schedule-form-noti-priority-input" name="notiPriority" aria-label="Priority">
                                    <option value="">Priority</option>
                                    <c:forEach var="v" items="P1,P2,P3"><option ${v eq schedule.notiPriority ? 'selected' : ''}>${v}</option></c:forEach>
                                </select>
                            </div>
                        </div>

                        <%-- BL 선택: 노티 목록 위. 제목 아래에 선택 목록 (노티 목록을 BL 로 거를 때 쓴다) --%>
                        <div class="sched-sub">
                            <p class="guide-text mb-1"><label for="my-schedule-form-bl">BL 선택</label></p>
                            <select class="form-select sched-w-md" id="my-schedule-form-bl" aria-label="BL">
                                <option value="">선택</option>
                                <c:forEach var="v" items="AX,CT,MR,MI SPECT,MI PET,XP"><option>${v}</option></c:forEach>
                                <option>D&amp;A</option>
                            </select>
                        </div>

                        <%-- 노티 목록: BL 선택 바로 밑. 퍼블 확인용 샘플 2줄 + 노티 없음 --%>
                        <div class="scroll-box mt-2">
                            <table class="table jambo_table">
                                <thead>
                                <tr><th>Notification No</th><th>Description</th><th>Creation Date</th><th>Check</th></tr>
                                </thead>
                                <tbody id="my-schedule-form-noti-list">
                                <tr><td>600005817551</td><td>SVA_accessory replacement</td><td>2026-04-15</td><td><input class="form-check-input" type="radio" name="notiPick" value="600005817551" aria-label="600005817551 선택" checked></td></tr>
                                <tr><td>600005813990</td><td>Noise_Gantry speaker</td><td>2026-04-09</td><td><input class="form-check-input" type="radio" name="notiPick" value="600005813990" aria-label="600005813990 선택"></td></tr>
                                <tr><td>노티 없음</td><td></td><td></td><td><input class="form-check-input" type="radio" name="notiPick" value="NONE" aria-label="노티 없음 선택"></td></tr>
                                </tbody>
                            </table>
                        </div>

                        <%-- 저장할 노티 번호: 목록에서 고른 노티, "노티 없음"이면 아래 칸에 입력한 번호 (스크립트가 채운다) --%>
                        <input type="hidden" name="notiNo" value="<c:out value='${schedule.notiNo}'/>">

                        <%-- 노티 번호 직접 입력: 노티 목록에서 "노티 없음"을 고를 때만 보인다 (6으로 시작하는 12자리 숫자, 저장할 때 확인) --%>
                        <div class="sched-sub" id="my-schedule-form-noti-no-box" hidden>
                            <p class="guide-text mb-1">노티 번호를 적어주세요.</p>
                            <input type="text" class="form-control sched-noti-input" id="my-schedule-form-noti-no-input" maxlength="12" inputmode="numeric" autocomplete="off"
                                   placeholder="6으로 시작하는 12자리 숫자" aria-label="노티 번호">
                        </div>

                        <%-- UI Number: Modality + Project Number(숫자 3자리) / Update Year(숫자 2자리) / Update Type 을 골라
                             "AX002 / 26 / P" 형식으로 uiNumber 에 넣는다 (스크립트가 채운다). 비워 두면 저장하지 않고, 일부만 넣으면 저장할 때 알린다 --%>
                        <div class="sched-sub">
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

                        <%-- Project No: 필요하면 적는 칸 (비워 두어도 저장 진행) --%>
                        <div class="sched-sub">
                            <p class="guide-text mb-1">Project No 를 입력해 주세요.</p>
                            <input type="text" class="form-control sched-noti-input" id="my-schedule-form-project-no-input" name="projectNo" maxlength="50" autocomplete="off"
                                   placeholder="KR998897" aria-label="Project No" value="<c:out value='${schedule.projectNo}'/>">
                        </div>
                    </div>
                </div>

                <%-- APP Support / Training / RM: 고객 정보 --%>
                <div class="sched-row">
                    <div class="sched-label">Customer Information</div>
                    <div class="sched-field">
                        <p class="guide-text mb-1">고객 정보를 등록하시겠습니까?</p>
                        <div class="siemens-radio">
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="customerYn" id="my-schedule-form-customer-y" value="Y" ${not empty schedule.customerName ? 'checked' : ''}>
                                <label class="form-check-label" for="my-schedule-form-customer-y">네</label>
                            </div>
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="customerYn" id="my-schedule-form-customer-n" value="N">
                                <label class="form-check-label" for="my-schedule-form-customer-n">아니요</label>
                            </div>
                        </div>
                        <div class="sched-sub sched-dummy">
                            <input type="text" class="form-control" name="customerName" maxlength="50" placeholder="Customer Name" aria-label="Customer Name" value="<c:out value='${schedule.customerName}'/>">
                            <input type="email" class="form-control" name="customerEmail" maxlength="100" placeholder="Email" aria-label="Email" value="<c:out value='${schedule.customerEmail}'/>">
                        </div>
                    </div>
                </div>

                <div class="ln_solid"></div>

                <%-- Description: 상황에 따라 제목과 의미가 바뀐다. 퍼블 확인용으로 경우마다 한 칸씩 펼쳐 둔다 --%>
                <%--<div class="sched-row">
                    <div class="sched-label"><label for="my-schedule-form-description">Description</label></div>
                    <div class="sched-field">
                        <input type="text" class="form-control" id="my-schedule-form-description" name="description" maxlength="200" value="<c:out value='${schedule.description}'/>">
                    </div>
                </div>
                <div class="sched-row">
                    <div class="sched-label"><label for="my-schedule-form-project-no">Project No</label></div>
                    <div class="sched-field">
                        <p class="guide-text mb-1">Project No 를 입력해 주세요. (선택)</p>
                        <input type="text" class="form-control" id="my-schedule-form-project-no" name="projectNo" maxlength="50" placeholder="Project No" value="<c:out value='${schedule.projectNo}'/>">
                    </div>
                </div>
                <div class="sched-row">
                    <div class="sched-label"><label for="my-schedule-form-ui-number">UI Number</label></div>
                    <div class="sched-field">
                        <p class="guide-text mb-1">UI Number 입력해 주세요.</p>
                        <input type="text" class="form-control" id="my-schedule-form-ui-number" name="uiNumber" maxlength="50" placeholder="AX002 / 26 / P" value="<c:out value='${schedule.uiNumber}'/>">
                    </div>
                </div>--%>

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
     표는 스크립트가 폼 값으로 채운다 (값이 없는 항목은 뺀다) --%>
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

        // ----- 장비 검색 구분: Functional Location 일 때만 검색어 앞에 728- 을 보인다 (Serial No / Dummy 는 숨김) -----
        const searchPrefix = document.getElementById('my-schedule-form-search-prefix');
        scheduleForm.querySelectorAll('input[name="searchType"]').forEach(function (radio) {
            radio.addEventListener('change', function () {
                searchPrefix.hidden = radio.value !== 'FUNC_LOC';
            });
        });

        // ----- 노티 목록: 노티를 고르면 그 번호가 notiNo. "노티 없음"을 고르면 목록 아래 노티 번호 칸에 직접 입력한다 -----
        const notiList = document.getElementById('my-schedule-form-noti-list');
        const notiNoBox = document.getElementById('my-schedule-form-noti-no-box');
        const notiNoInput = document.getElementById('my-schedule-form-noti-no-input');

        // 고른 줄에 맞춰 노티 번호 칸을 보이거나 숨기고 notiNo 를 채운다
        function applyNotiPick(focus) {
            const picked = notiList.querySelector('input[name="notiPick"]:checked');
            const none = !!picked && picked.value === 'NONE';
            notiNoBox.hidden = !none;
            if (none) {
                scheduleForm.elements.notiNo.value = notiNoInput.value.trim();
                if (focus) notiNoInput.focus();
            } else {
                notiNoInput.value = '';
                notiNoInput.classList.remove('is-invalid');
                if (picked) scheduleForm.elements.notiNo.value = picked.value;
            }
        }
        notiList.addEventListener('change', function (e) {
            if (e.target.name === 'notiPick') applyNotiPick(true);
        });
        notiNoInput.addEventListener('input', function () {
            notiNoInput.classList.remove('is-invalid');
            scheduleForm.elements.notiNo.value = notiNoInput.value.trim();
        });
        // 처음 열 때: 저장된 번호가 없으면 목록에서 골라져 있는 줄로
        if (!scheduleForm.elements.notiNo.value) applyNotiPick(false);

        // 저장 전 확인: "노티 없음"이면 6으로 시작하는 12자리 숫자를 입력해야 한다. 맞으면 true
        async function checkNotiNo() {
            if (notiNoBox.hidden || /^6\d{11}$/.test(notiNoInput.value.trim())) return true;
            notiNoInput.classList.add('is-invalid');
            await siemens.alert('노티 번호는 6으로 시작하는 12자리 숫자로 입력해 주세요.');
            notiNoInput.focus();
            return false;
        }

        // ----- 신규노티: 노티 목록 위의 노티 제목 / Priority 칸. 기존노티를 고르면 숨기고 값을 비운다 -----
        const notiTitleBox = document.getElementById('my-schedule-form-noti-title-box');
        const notiTitleInput = document.getElementById('my-schedule-form-noti-title-input');
        const notiPriorityInput = document.getElementById('my-schedule-form-noti-priority-input');

        scheduleForm.querySelectorAll('input[name="notiCheckType"]').forEach(function (radio) {
            radio.addEventListener('change', function () {
                const isNew = radio.value === '1';
                notiTitleBox.hidden = !isNew;
                if (isNew) {
                    notiTitleInput.focus();
                } else {
                    notiTitleInput.value = '';
                    notiPriorityInput.value = '';
                }
            });
        });

        // 저장 전 확인: 신규노티면 제목과 Priority 둘 다 필요. 맞으면 true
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
            scheduleForm.elements.uiNumber.value = empty ? ''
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
        const savedUi = /^([A-Z]{2})(\d{3}) \/ (\d{2}) \/ ([A-Z])$/.exec(scheduleForm.elements.uiNumber.value);
        if (savedUi) {
            uiModality.value = savedUi[1];
            uiProject.value = savedUi[2];
            uiYear.value = savedUi[3];
            uiType.value = savedUi[4];
        }

        // 저장 전 확인: 비워 두거나, 넣으려면 네 칸 모두 (Project Number 숫자 3자리, Update Year 숫자 2자리). 맞으면 true
        async function checkUiNumber() {
            if (!scheduleForm.elements.uiNumber.value) return true;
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

        // ----- [저장]: 입력한 내용을 저장 확인 팝업(등록 팝업 위)에 표로 보이고 저장할지 묻는다 -----
        const confirmModal = document.getElementById('my-schedule-form-confirm-modal');
        const confirmList = document.getElementById('my-schedule-form-confirm-list');
        let confirmSaved = false;

        // 고른 라디오의 라벨 글자 (없으면 빈 값)
        function checkedLabel(name) {
            const radio = scheduleForm.querySelector('input[name="' + name + '"]:checked');
            const label = radio && scheduleForm.querySelector('label[for="' + radio.id + '"]');
            return label ? label.textContent.trim() : '';
        }

        // 확인 표의 [제목, 값] 목록. 값이 없는 항목은 뺀다
        function confirmRows() {
            // 폼 값 (그 칸이 화면에 없으면 빈 값: 주석으로 막아 둔 칸이 있어도 멈추지 않게)
            const val = function (name) {
                const el = scheduleForm.elements[name];
                return el && typeof el.value === 'string' ? el.value.trim() : '';
            };
            const rows = [];

            const start = val('startDate');
            const end = val('endDate');
            rows.push(['Date', checkedLabel('dateType') === 'Long-term' && end ? start + ' ~ ' + end : start]);
            rows.push(['Work Type', checkedLabel('workType')]);
            rows.push(['Service', checkedLabel('service')]);
            rows.push(['Standby', checkedLabel('standBy')]);
            rows.push(['통화연결', checkedLabel('callAvailable')]);

            // 시간 선택: 화면 순서대로 Travel to / Arrival / Start Time / End Time (시, 분 둘 다 골라야 보인다)
            ['Travel to', 'Arrival', 'Start Time', 'End Time'].forEach(function (title, i) {
                const box = scheduleForm.querySelectorAll('.sched-time')[i];
                const selects = box ? box.querySelectorAll('select') : [];
                rows.push([title, selects.length === 2 && selects[0].value && selects[1].value ? selects[0].value + ':' + selects[1].value : '']);
            });

            // 장비: 검색 결과에서 고른 줄
            const equip = scheduleForm.querySelector('input[name="equipPick"]:checked');
            const cells = equip ? equip.closest('tr').cells : [];
            rows.push(['Hospital Name', equip ? cells[0].textContent.trim() : '']);
            rows.push(['Equipment Name', equip ? cells[1].textContent.trim() : '']);
            rows.push(['Functional Location', equip ? siemens.util.nvl(equip.dataset.funcLoc, '') : '']);
            rows.push(['Contract Status', equip ? siemens.util.nvl(equip.dataset.contractStatus, '') : '']);
            rows.push(['Sales Approval', val('csSalesApprovalYn') === '2' ? '미승인' : val('csSalesName')]);

            // 노티
            const release = scheduleForm.querySelector('input[name="notiRelease"]:checked');
            rows.push(['Noti Release', release ? siemens.util.nvl({ '1': '노티있음', '2': '노티요청' }[release.value], '') : '']);
            rows.push(['Noti No.', [checkedLabel('notiCheckType'), val('notiNo')].filter(Boolean).join(' / ')]);
            rows.push(['UI Number', val('uiNumber')]);
            rows.push(['Project No', val('projectNo')]);
            rows.push(['Description', siemens.util.nvl(val('notiTitle'), val('description'))]);
            rows.push(['Priority', val('notiPriority')]);
            rows.push(['Real-time Monitor', checkedLabel('status')]);

            return rows.filter(function (row) { return row[1]; });
        }

        scheduleForm.addEventListener('submit', async function (e) {
            e.preventDefault();
            if (!await checkNotiTitle() || !await checkNotiNo() || !await checkUiNumber()) return;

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

        // ----- CS Sales 승인 (On Call 장비, 장비 검색 결과 아래) -----
        const csSales = document.getElementById('my-schedule-form-cs-sales');
        const csSalesName = document.getElementById('my-schedule-form-cs-sales-name');
        const csSalesSsm = document.getElementById('my-schedule-form-cs-sales-ssm');
        const csSalesNone = document.getElementById('my-schedule-form-cs-sales-none');

        // 승인 구분(csSalesApprovalYn): 이름이 있으면 1(승인), 미승인이면 2, 둘 다 없으면 빈 값
        function syncCsSalesApproval() {
            scheduleForm.elements.csSalesApprovalYn.value = csSalesNone.checked ? '2' : (csSalesName.value.trim() ? '1' : '');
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

        // 장비 검색 결과의 줄(Check 라디오 또는 줄의 아무 곳)을 누르면 그 장비를 고른다.
        // On Call 장비면 아래 CS Sales 승인 칸을 보이고 그 장비의 SSM 이름을 추천 목록에 넣는다. 다른 장비로 바꾸면 입력한 승인 값은 비운다.
        // 결과 줄의 Check 라디오는 <input type="radio" name="equipPick" data-contract-status="..." data-ssm='["이름", ...]'> 로 그린다
        document.getElementById('my-schedule-form-equip-list').addEventListener('click', function (e) {
            const row = e.target.closest('tr');
            const pick = row && row.querySelector('input[name="equipPick"]');
            if (!pick || pick.dataset.picked === 'true') return;

            scheduleForm.querySelectorAll('input[name="equipPick"]').forEach(function (radio) { delete radio.dataset.picked; });
            pick.checked = true;
            pick.dataset.picked = 'true';

            csSalesName.value = '';
            csSalesNone.checked = false;
            syncCsSalesApproval();
            csSalesSsm.innerHTML = siemens.util.options(JSON.parse(pick.dataset.ssm || '[]'));
            csSales.hidden = pick.dataset.contractStatus !== 'On Call';
        });

        /*
        const modal = document.getElementById('my-schedule-form-modal');
        const form = document.getElementById('my-schedule-form');

        // 시 / 분 선택 → HHmm (둘 중 하나라도 비면 빈 값)
        function time(key) {
            const hour = form.querySelector('[data-time="' + key + '"][data-part="hour"]').value;
            const minute = form.querySelector('[data-time="' + key + '"][data-part="minute"]').value;
            return hour && minute ? hour + minute : '';
        }

        // 저장할 값: 폼 값 + 날짜는 yyyyMMdd, 시간은 HHmm. 화면에서만 쓰는 값(customerYn, notiPick)은 뺀다
        function collect() {
            const data = siemens.converter.toJson(form);
            data.startDate = (data.startDate || '').replace(/-/g, '');
            data.endDate = (data.endDate || '').replace(/-/g, '');
            ['travelTo', 'arrivalTo', 'startTime', 'endTime'].forEach(function (key) { data[key] = time(key); });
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
