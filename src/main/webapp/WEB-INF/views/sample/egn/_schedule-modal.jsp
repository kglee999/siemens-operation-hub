<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 스케쥴 등록/수정 모달 (My Schedule, Team Schedule 공용. 정적 퍼블: 저장하면 화면의 목록만 바뀐다).
     요구사항: "3. My Schedule.xlsx" (Common Logic, CSE_* / APP_* / Escalation 시트), "Mobile Work.xlsx".
     설계서는 단계마다 팝업을 띄우지만, 여기서는 한 폼에서 앞 단계의 선택에 따라 다음 항목이 나타나고
     [다음] → 최종 확인("저장하시겠습니까?") → [저장] 순서로 진행한다. 확인 화면의 항목을 누르면 그 항목으로 돌아가 고친다.
     Team Schedule 은 <jsp:param name="team" value="Y"/> 로 포함하면 대상자(Name) 선택과 관리자용 "잠금" 이 나온다.
     My Schedule 은 로그인 사용자의 팀을 쓴다 (샘플은 myTeam 파라미터 CSE / APP, 기본 CSE).
     화면에서 쓰는 함수: scheduleModal.open(row 또는 { date }), scheduleModal.onSave = function (row, isNew) {}
     Long-term 으로 등록하면 Start Date ~ End Date 의 날짜마다 onSave 가 한 번씩 불린다 --%>
<c:set var="myTeam" value="${param.myTeam eq 'APP' ? 'APP' : 'CSE'}"/>
<div class="modal fade" tabindex="-1" aria-labelledby="sched-modal-title" aria-hidden="true" id="sched-modal">
    <div class="modal-dialog modal-dialog-centered modal-dialog-scrollable modal-lg">
        <form class="modal-content sched-form" id="sched-form" data-my-team="<c:out value='${myTeam}'/>"
              data-admin="${param.team eq 'Y' ? 'Y' : 'N'}" novalidate>
            <div class="modal-header">
                <h5 class="modal-title" id="sched-modal-title">New Schedule</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
            </div>

            <%-- ===== 입력 ===== --%>
            <div class="modal-body" id="sched-edit">
                <c:if test="${param.team eq 'Y'}">
                <div class="sched-row">
                    <div class="sched-label"><label for="sched-name">Name</label></div>
                    <div class="sched-field">
                        <select class="form-select sched-w-md" id="sched-name" name="name" required>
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
                </c:if>

                <%-- 1) Schedule Period: One Day(기본) / Long-term(기간의 날짜마다 한 건씩 만든다) --%>
                <div class="sched-row">
                    <div class="sched-label">Schedule Period</div>
                    <div class="sched-field">
                        <div class="siemens-radio">
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="period" id="sched-period-one" value="ONE" checked>
                                <label class="form-check-label" for="sched-period-one">One Day</label>
                            </div>
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="period" id="sched-period-long" value="LONG">
                                <label class="form-check-label" for="sched-period-long">Long-term</label>
                            </div>
                        </div>
                        <div class="sched-period mt-2">
                            <div class="sched-period-item">
                                <label for="sched-date" id="sched-date-label">Date</label>
                                <input type="date" class="form-control" id="sched-date" name="date" required>
                            </div>
                            <div class="sched-period-item" data-show="long">
                                <label for="sched-date-to">End Date</label>
                                <input type="date" class="form-control" id="sched-date-to" name="dateTo" required>
                            </div>
                        </div>
                    </div>
                </div>

                <%-- 2) Schedule Type --%>
                <div class="sched-row">
                    <div class="sched-label">Schedule Type</div>
                    <div class="sched-field">
                        <div class="siemens-radio">
                            <c:forEach var="v" items="Service,Leave,Compen,Office,Mobile Work,Training,OJT" varStatus="st">
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="work" id="sched-work-${st.index}" value="${v}" required>
                                <label class="form-check-label" for="sched-work-${st.index}">${v}</label>
                            </div>
                            </c:forEach>
                        </div>
                    </div>
                </div>

                <%-- 3) Service: 팀(CSE / APP)에 맞는 목록. 고른 Service 의 Noti Type / Code 는 자동으로 정해진다 --%>
                <div class="sched-row" data-show="service">
                    <div class="sched-label">Service</div>
                    <div class="sched-field">
                        <div class="siemens-radio" data-show="serviceCse">
                            <c:forEach var="v" items="Repair,Installation,UI,PM,QM,VIP Visit,Sales Support,724 Standby,Relocation,CDV/Uplift,Escalation" varStatus="st">
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="service" id="sched-service-cse-${st.index}" value="${v}" required>
                                <label class="form-check-label" for="sched-service-cse-${st.index}">${v}</label>
                            </div>
                            </c:forEach>
                        </div>
                        <div class="siemens-radio" data-show="serviceApp">
                            <c:forEach var="v" items="Support,Training,RM,Initial Training,Sales Support,UI,Escalation,CDV/Uplift" varStatus="st">
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="service" id="sched-service-app-${st.index}" value="${v}" required>
                                <label class="form-check-label" for="sched-service-app-${st.index}">${v}</label>
                            </div>
                            </c:forEach>
                        </div>
                        <p class="sched-code mb-0" id="sched-code" hidden></p>
                    </div>
                </div>

                <%-- Mobile Work: 일하는 장소 (Description 에 저장) --%>
                <div class="sched-row" data-show="location">
                    <div class="sched-label"><label for="sched-location">Location</label></div>
                    <div class="sched-field">
                        <input type="text" class="form-control" id="sched-location" name="location" maxlength="100" placeholder="일하는 장소를 입력해 주세요." required>
                        <div class="invalid-feedback">일하는 장소를 입력해 주세요.</div>
                    </div>
                </div>

                <%-- Standby / 통화연결: CSE 만 --%>
                <div class="sched-row" data-show="cse">
                    <div class="sched-label">Standby</div>
                    <div class="sched-field">
                        <div class="siemens-radio">
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="standby" id="sched-standby-y" value="Standby" required>
                                <label class="form-check-label" for="sched-standby-y">Standby</label>
                            </div>
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="standby" id="sched-standby-n" value="Non-Standby" required>
                                <label class="form-check-label" for="sched-standby-n">Non-Standby</label>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="sched-row" data-show="cse">
                    <div class="sched-label">통화연결</div>
                    <div class="sched-field">
                        <div class="siemens-radio">
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="call" id="sched-call-y" value="가능" required>
                                <label class="form-check-label" for="sched-call-y">가능</label>
                            </div>
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="call" id="sched-call-n" value="불가" required>
                                <label class="form-check-label" for="sched-call-n">불가</label>
                            </div>
                        </div>
                    </div>
                </div>

                <%-- Time Selection: 시(00~23) / 분(5분 단위). Travel to / Arrival 은 CSE 의 Service (724 Standby 제외).
                     Start Time 은 Arrival 을 고르면 같은 값으로 채우고, 직접 바꾼 뒤로는 따로 간다 --%>
                <div class="sched-row">
                    <div class="sched-label">Time Selection</div>
                    <div class="sched-field">
                        <c:forEach var="t" items="travelTo:Travel to,arrival:Arrival,start:Start Time,end:End Time">
                        <c:set var="key" value="${t.split(':')[0]}"/>
                        <div class="sched-time" ${key eq 'travelTo' or key eq 'arrival' ? 'data-show="travel"' : ''}>
                            <span class="sched-time-label">${t.split(':')[1]}</span>
                            <select class="form-select" name="${key}H" data-time="${key}" aria-label="${t.split(':')[1]} 시" required>
                                <option value="">HH</option>
                                <c:forEach var="h" begin="0" end="23"><option>${h lt 10 ? '0' : ''}${h}</option></c:forEach>
                            </select>
                            <span>:</span>
                            <select class="form-select" name="${key}M" data-time="${key}" aria-label="${t.split(':')[1]} 분" required>
                                <option value="">MM</option>
                                <c:forEach var="m" begin="0" end="55" step="5"><option>${m lt 10 ? '0' : ''}${m}</option></c:forEach>
                            </select>
                        </div>
                        </c:forEach>
                    </div>
                </div>

                <%-- System Information: Functional Location / Serial No 로 검색해 장비를 고른다.
                     Installation / Relocation / CDV 는 장비를 못 찾으면 Dummy 로 병원명·장비명을 직접 적는다.
                     고른 장비의 Contract Status 를 Service 별 규칙으로 검사하고, On Call 이면 CS Sales 승인을 묻는다 --%>
                <div class="sched-row" data-show="equip">
                    <div class="sched-label">System Information</div>
                    <div class="sched-field">
                        <p class="form-static mb-2" id="sched-equip-current" hidden></p>
                        <div class="form-check mb-2" data-show="dummyToggle">
                            <input class="form-check-input" type="checkbox" id="sched-dummy" name="dummy" value="Y">
                            <label class="form-check-label" for="sched-dummy">Dummy (장비를 찾을 수 없어 직접 입력)</label>
                        </div>
                        <div data-show="equipSearch">
                            <jsp:include page="/WEB-INF/views/sample/com/_equip-search.jsp">
                                <jsp:param name="id" value="sched-equip"/>
                                <jsp:param name="extra" value="Contract Status"/>
                                <jsp:param name="extraKey" value="contract"/>
                            </jsp:include>
                        </div>
                        <div class="sched-dummy" data-show="dummy">
                            <input type="text" class="form-control" name="dummyHospital" maxlength="100" placeholder="Hospital Name" aria-label="Hospital Name" required>
                            <input type="text" class="form-control" name="dummyEquip" maxlength="100" placeholder="Equipment Name" aria-label="Equipment Name" required>
                        </div>

                        <div class="sched-sub" data-show="sales">
                            <p class="guide-text mb-1">해당 장비의 계약 상태는 "On Call"입니다.<br>CS Sales 승인을 받았다면 이름을 선택해 주세요.</p>
                            <select class="form-select sched-w-md" id="sched-sales" name="salesApproval" aria-label="Sales Approval" required>
                                <option value="">선택</option>
                                <%-- 실제로는 Main DB 에서 같은 Functional Location 의 SSM 을 가져온다 --%>
                                <option>김승하</option>
                                <option>최승하</option>
                                <option>박정우</option>
                                <option value="미승인">미승인</option>
                            </select>
                        </div>
                    </div>
                </div>

                <%-- Sales Support: CCC 승인 메일 전달 여부 --%>
                <div class="sched-row" data-show="mail">
                    <div class="sched-label">Mail Check</div>
                    <div class="sched-field">
                        <p class="guide-text mb-1" id="sched-mail-text"></p>
                        <div class="siemens-radio">
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="mailSent" id="sched-mail-y" value="Y" required>
                                <label class="form-check-label" for="sched-mail-y">네(메일전달완료)</label>
                            </div>
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="mailSent" id="sched-mail-n" value="N" required>
                                <label class="form-check-label" for="sched-mail-n">아니요(메일미전달)</label>
                            </div>
                        </div>
                    </div>
                </div>

                <%-- Notification Request
                     네(노티있음): 노티 번호
                     아니요(노티요청): 신규노티(Sales Support 는 BL 선택) / 기존노티(장비의 최근 노티 5개 + 노티없음 → 번호 입력 또는 확인불가)
                     724 Standby 는 노티있음 / 노티요청만 고른다 --%>
                <div class="sched-row" data-show="noti">
                    <div class="sched-label">Notification Request</div>
                    <div class="sched-field">
                        <p class="guide-text mb-1">PACE에 노티 보유 여부를 선택해 주세요.</p>
                        <div class="siemens-radio">
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="notiRel" id="sched-noti-y" value="노티있음" required>
                                <label class="form-check-label" for="sched-noti-y">네(노티있음)</label>
                            </div>
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="notiRel" id="sched-noti-n" value="노티요청" required>
                                <label class="form-check-label" for="sched-noti-n">아니요(노티요청)</label>
                            </div>
                        </div>

                        <div class="sched-sub" data-show="notiHas">
                            <p class="guide-text mb-1">노티 번호를 적어주세요.</p>
                            <input type="text" class="form-control sched-noti-input" name="notiNo" maxlength="12" inputmode="numeric" data-noti-no aria-label="노티 번호" required>
                        </div>

                        <div class="sched-sub" data-show="notiReq">
                            <p class="guide-text mb-1">새로 발행이 필요하면 "신규노티", 기존 사용하던 노티가 필요하다면 "기존노티"를 선택해 주세요.</p>
                            <div class="siemens-radio">
                                <div class="form-check form-check-inline">
                                    <input class="form-check-input" type="radio" name="notiReq" id="sched-noti-new" value="신규노티" required>
                                    <label class="form-check-label" for="sched-noti-new">신규노티</label>
                                </div>
                                <div class="form-check form-check-inline">
                                    <input class="form-check-input" type="radio" name="notiReq" id="sched-noti-old" value="기존노티" required>
                                    <label class="form-check-label" for="sched-noti-old">기존노티</label>
                                </div>
                            </div>

                            <div class="mt-2" data-show="notiBl">
                                <select class="form-select sched-w-md" name="bl" aria-label="BL" required>
                                    <option value="">BL 선택</option>
                                    <c:forEach var="v" items="AX,CT,MR,MI SPECT,MI PET,XP"><option>${v}</option></c:forEach>
                                    <option>D&amp;A</option>
                                </select>
                            </div>

                            <div data-show="notiOld">
                                <div class="scroll-box mt-2">
                                    <table class="table jambo_table">
                                        <thead>
                                        <tr><th>Notification No</th><th>Description</th><th>Creation Date</th><th>Check</th></tr>
                                        </thead>
                                        <tbody id="sched-noti-list"></tbody>
                                    </table>
                                </div>
                                <div class="mt-2" data-show="notiManual">
                                    <p class="guide-text mb-1">노티 번호를 적어주세요.</p>
                                    <div class="sched-inline">
                                        <input type="text" class="form-control sched-noti-input" name="notiNoManual" maxlength="12" inputmode="numeric" data-noti-no aria-label="노티 번호" required>
                                        <div class="form-check">
                                            <input class="form-check-input" type="checkbox" id="sched-noti-unknown" name="notiUnknown" value="Y">
                                            <label class="form-check-label" for="sched-noti-unknown">확인불가</label>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <%-- APP Support / Training / RM: 고객 정보 --%>
                <div class="sched-row" data-show="customer">
                    <div class="sched-label">Customer Information</div>
                    <div class="sched-field">
                        <p class="guide-text mb-1">고객 정보를 등록하시겠습니까?</p>
                        <div class="siemens-radio">
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="customerYn" id="sched-customer-y" value="Y" required>
                                <label class="form-check-label" for="sched-customer-y">네</label>
                            </div>
                            <div class="form-check form-check-inline">
                                <input class="form-check-input" type="radio" name="customerYn" id="sched-customer-n" value="N" required>
                                <label class="form-check-label" for="sched-customer-n">아니요</label>
                            </div>
                        </div>
                        <div class="sched-sub sched-dummy" data-show="customerInfo">
                            <input type="text" class="form-control" name="customer" maxlength="50" placeholder="Customer Name" aria-label="Customer Name" required>
                            <input type="email" class="form-control" name="customerEmail" maxlength="100" placeholder="Email" aria-label="Email" required>
                        </div>
                    </div>
                </div>

                <div class="ln_solid"></div>

                <%-- Description: 상황에 따라 제목과 의미가 바뀐다 (노티 제목, Project No, UI Number, Escalation 제목, 자유 입력) --%>
                <div class="sched-row" data-show="desc">
                    <div class="sched-label"><label for="sched-desc" id="sched-desc-label">Description</label></div>
                    <div class="sched-field">
                        <p class="guide-text mb-1" id="sched-desc-guide" hidden></p>
                        <div class="sched-inline">
                            <input type="text" class="form-control" id="sched-desc" name="desc" maxlength="200">
                            <select class="form-select sched-priority" name="priority" aria-label="Priority" data-show="priority" required>
                                <option value="">Priority</option>
                                <option>P1</option>
                                <option>P2</option>
                                <option>P3</option>
                            </select>
                        </div>
                    </div>
                </div>

                <%-- Real-time Monitor: 등록(Display) / 숨김(Hidden). 수정할 때는 취소도, 관리자(Team Schedule)는 잠금도 고를 수 있다 --%>
                <div class="sched-row">
                    <div class="sched-label">Real-time Monitor</div>
                    <div class="sched-field">
                        <p class="guide-text mb-1">Real-time Monitor에 스케줄을 표시하시겠습니까?</p>
                        <div class="btn-group sched-monitor" role="group" aria-label="Real-time Monitor 표시">
                            <input type="radio" class="btn-check" name="monitor" id="sched-monitor-y" value="등록" autocomplete="off" required>
                            <label class="btn btn-outline-success" for="sched-monitor-y">Display</label>
                            <input type="radio" class="btn-check" name="monitor" id="sched-monitor-n" value="숨김" autocomplete="off" required>
                            <label class="btn btn-outline-secondary" for="sched-monitor-n">Hidden</label>
                            <input type="radio" class="btn-check" name="monitor" id="sched-monitor-c" value="취소" autocomplete="off" required data-show="edit">
                            <label class="btn btn-outline-danger" for="sched-monitor-c" data-show="edit">취소</label>
                            <input type="radio" class="btn-check" name="monitor" id="sched-monitor-l" value="잠금" autocomplete="off" required data-show="admin">
                            <label class="btn btn-outline-dark" for="sched-monitor-l" data-show="admin">잠금</label>
                        </div>
                    </div>
                </div>
            </div>

            <%-- ===== 최종 확인 ===== --%>
            <div class="modal-body" id="sched-confirm" hidden>
                <p class="sched-confirm-guide">입력한 내용을 확인해 주세요. 고칠 항목을 누르면 그 항목으로 돌아갑니다.</p>
                <table class="table sched-summary">
                    <tbody id="sched-summary"></tbody>
                </table>
                <p class="sched-confirm-ask mb-0">저장하시겠습니까?</p>
            </div>

            <div class="modal-footer">
                <button type="submit" class="btn btn-success" data-step="edit">다음</button>
                <button type="button" class="btn btn-dark" data-step="edit" data-bs-dismiss="modal">닫기</button>
                <button type="button" class="btn btn-success" data-step="confirm" id="sched-save" hidden>저장</button>
                <button type="button" class="btn btn-default" data-step="confirm" id="sched-back" hidden>취소</button>
            </div>
        </form>
    </div>
</div>
<script>
    (function () {
        'use strict';

        const el = document.getElementById('sched-modal');
        const form = document.getElementById('sched-form');
        const title = document.getElementById('sched-modal-title');
        const editBody = document.getElementById('sched-edit');
        const confirmBody = document.getElementById('sched-confirm');
        const equipRoot = document.getElementById('sched-equip');
        const equipCurrent = document.getElementById('sched-equip-current');
        const notiList = document.getElementById('sched-noti-list');
        const equip = equipSearch('sched-equip');
        const esc = siemens.util.escapeHtml;
        const ADMIN = form.dataset.admin === 'Y';
        const TIMES = ['travelTo', 'arrival', 'start', 'end'];

        // Service 별 흐름 (설계서 시트별).
        //   code: [Noti Type, Code]
        //   equip: 장비 검색과 Contract Status 규칙 (CONTRACT 참고), dummy: Dummy 직접 입력 허용
        //   noti: 노티 요청 단계 (true | 'simple' = 노티있음 / 노티요청만), notiPrefix: 노티 번호 첫 자리 (UI 는 9)
        //   newNoti: 신규노티일 때 더 받는 값 ('title' = 노티 제목 + Priority, 'bl' = BL)
        //   desc: Description 의 의미 ('project' = Project No, 'ui' = UI Number, 'escalation' = 노티 제목(ESCA_) + Priority)
        //   mail: CCC 승인 메일 확인 문구, customer: 고객 정보, noTravel: Travel to / Arrival 없음
        const RULES = {
            CSE: {
                'Repair':        { code: ['MS', 'RESR'], equip: 'service', noti: true, newNoti: 'title' },
                'Installation':  { code: ['MI', 'SINT'], equip: 'install', dummy: true, noti: true, desc: 'project' },
                'UI':            { code: ['MU', ''], equip: 'onCall', noti: true, notiPrefix: '9', desc: 'ui' },
                'PM':            { code: ['MM', ''], equip: 'service', noti: true, newNoti: 'title' },
                'QM':            { code: ['MT', 'MPED'], equip: 'service', noti: true, newNoti: 'title' },
                'VIP Visit':     { code: ['MT', 'PAVI'], equip: 'vip', noti: true },
                'Sales Support': { code: ['MT', 'SLSU'], mail: 'BLM', noti: true, newNoti: 'bl' },
                '724 Standby':   { code: ['MT', 'MENT'], noti: 'simple', noTravel: true },
                'Relocation':    { code: ['MI', ''], equip: 'onCall', dummy: true, noti: true, desc: 'project' },
                'CDV/Uplift':    { code: ['MI', 'SINT'], equip: 'onCall', dummy: true, noti: true, desc: 'project' },
                'Escalation':    { code: ['MS', 'RESR'], equip: 'any', desc: 'escalation' }
            },
            APP: {
                'Support':          { code: ['MA', ''], equip: 'support', customer: true },
                'Training':         { code: ['MA', ''], equip: 'support', customer: true },
                'RM':               { code: ['MA', ''], equip: 'support', customer: true },
                'Initial Training': { code: ['MI', 'IHOT'], equip: 'installWarn', dummy: true, noti: true, desc: 'project' },
                'Sales Support':    { code: ['MT', 'SLSU'], mail: 'Sales Support', noti: true, newNoti: 'bl' },
                'UI':               { code: ['MU', ''], equip: 'onCall', noti: true, notiPrefix: '9', desc: 'ui' },
                'Escalation':       { code: ['MS', 'RESR'], equip: 'any', desc: 'escalation' },
                'CDV/Uplift':       { code: ['MI', 'IHOT'], equip: 'installWarn', dummy: true, noti: true, desc: 'project' }
            }
        };

        // 고른 장비의 Contract Status 규칙: block = 진행할 수 없는 상태와 메시지, warn = 알리고 진행, sales = On Call 이면 CS Sales 승인
        const CONTRACT = {
            service: { block: { 'Installation': '아직 설치 중인 장비입니다.\nInstallation 노티로 요청해 주세요.' }, sales: true },
            install: { notInstall: 'block' },
            installWarn: { notInstall: 'warn', sales: true },
            onCall: { sales: true },
            vip: { block: { 'Installation': 'VIP', 'On Call': 'VIP' } },
            support: { block: { 'Installation': '해당 장비의 계약 상태는 "Installation" 이라 Support 노티를 요청할 수 없습니다.' }, sales: true },
            any: {}
        };
        const VIP_BLOCK = 'Installation 또는 On Call 상태의 장비는 VIP Visit 노티를 발행할 수 없습니다.\n계약 상태 확인해 주세요.';
        const NOT_INSTALL = '해당 장비의 계약 상태는 "Installation" 이 아닙니다.';

        // Description 의 제목 / 안내 / 필수 여부
        const DESC = {
            location: null,   // Mobile Work 는 Location 칸을 쓴다
            title: { label: '노티 제목', guide: '노티 제목과 Priority 입력해 주세요.', placeholder: '예) Table Problem', required: true },
            escalation: { label: '노티 제목', guide: '노티 제목과 Priority 입력해 주세요.', placeholder: 'ESCA_', required: true },
            project: { label: 'Project No', guide: 'Project No 를 입력해 주세요. (선택)', placeholder: 'Project No', required: false },
            ui: { label: 'UI Number', guide: 'UI Number 입력해 주세요.', placeholder: 'AX002 / 26 / P', required: true },
            free: { label: 'Description', guide: '', placeholder: '', required: false }
        };

        let current = null;         // 수정 중인 행 (새 스케쥴이면 null)
        let startTouched = false;   // Start Time 을 직접 바꿨는지 (바꾸기 전까지는 Arrival 을 따라간다)
        let picked = null;          // 검색해서 고른 장비 (Contract Status 검사를 통과한 것)
        let pending = null;         // 확인 화면에 띄운 저장할 값
        let lastDescMode = '';      // 직전의 Description 의미 (Escalation 기본값 처리)

        // 장비의 최근 노티 (샘플). 실제로는 고른 장비의 Type / Code 로 최근 생성된 노티 5개를 조회한다
        function findNotis() {
            return [
                { no: '600005817551', desc: 'SVA_accessory replacement', date: '2026-04-15' },
                { no: '600005813990', desc: 'Noise_Gantry speaker', date: '2026-04-09' }
            ];
        }

        function checked(name) {
            const r = form.querySelector('input[name="' + name + '"]:checked:not(:disabled)');
            return r ? r.value : '';
        }
        // 라디오 선택 (켜져 있는 것 중에서. Service 는 팀별 목록이 같은 이름을 쓴다)
        function check(name, value) {
            form.querySelectorAll('input[name="' + name + '"]').forEach(function (r) {
                r.checked = !!value && r.value === value && !r.disabled;
            });
        }
        function field(name) { return form.elements[name]; }

        // 대상자의 팀: Team Schedule 은 Name 에서 고른 사람, My Schedule 은 로그인 사용자 (샘플은 data-my-team)
        function team() {
            const name = field('name');
            if (name) return name.value ? name.selectedOptions[0].dataset.team : '';
            return form.dataset.myTeam;
        }
        function work() { return checked('work'); }
        function rule() {
            if (work() !== 'Service') return {};
            return (RULES[team()] || {})[checked('service')] || {};
        }
        function dummy() { return !!rule().dummy && field('dummy').checked; }
        // 이 스케쥴의 장비: Dummy 면 직접 적은 것, 아니면 새로 고른 것, 없으면 수정 중인 행의 장비
        function equipment() {
            if (!rule().equip) return null;
            if (dummy()) return { hospital: field('dummyHospital').value.trim(), equip: field('dummyEquip').value.trim(), fl: 'Dummy', contract: '' };
            return picked || (current && current.hospital && current.fl !== 'Dummy' ? current : null);
        }
        function descMode() {
            const r = rule();
            if (work() === 'Mobile Work') return 'location';
            if (r.desc) return r.desc;
            if (r.newNoti === 'title' && checked('notiRel') === '노티요청' && checked('notiReq') === '신규노티') return 'title';
            return 'free';
        }

        // 항목별 표시 조건. 숨긴 항목의 입력은 꺼서 검사와 저장에서 빠진다
        const SHOW = {
            long: function () { return checked('period') === 'LONG'; },
            service: function () { return work() === 'Service'; },
            serviceCse: function () { return work() === 'Service' && team() === 'CSE'; },
            serviceApp: function () { return work() === 'Service' && team() === 'APP'; },
            location: function () { return work() === 'Mobile Work'; },
            cse: function () { return team() === 'CSE'; },
            travel: function () { return team() === 'CSE' && !!checked('service') && !rule().noTravel; },
            equip: function () { return !!rule().equip; },
            dummyToggle: function () { return !!rule().dummy; },
            equipSearch: function () { return !dummy(); },
            dummy: function () { return dummy(); },
            sales: function () {
                const e = equipment();
                return !dummy() && !!e && e.contract === 'On Call' && !!CONTRACT[rule().equip].sales;
            },
            mail: function () { return !!rule().mail; },
            noti: function () { return !!rule().noti; },
            notiHas: function () { return checked('notiRel') === '노티있음'; },
            notiReq: function () { return checked('notiRel') === '노티요청' && rule().noti !== 'simple'; },
            notiBl: function () { return checked('notiReq') === '신규노티' && rule().newNoti === 'bl'; },
            notiOld: function () { return checked('notiReq') === '기존노티'; },
            notiManual: function () { return checked('notiPick') === 'NONE'; },
            customer: function () { return !!rule().customer; },
            customerInfo: function () { return checked('customerYn') === 'Y'; },
            desc: function () { return descMode() !== 'location'; },
            priority: function () { return descMode() === 'title' || descMode() === 'escalation'; },
            edit: function () { return !!current; },
            admin: function () { return ADMIN; }
        };

        // 선택이 바뀔 때마다 위에서부터 표시를 다시 맞춘다 (숨은 영역 안의 항목도 숨긴다)
        function sync() {
            form.querySelectorAll('[data-show]').forEach(function (e) {
                const on = SHOW[e.dataset.show]() && !e.parentElement.closest('[data-show][hidden]');
                e.hidden = !on;
                const fields = e.matches('input, select, textarea') ? [e] : e.querySelectorAll('input, select, textarea');
                fields.forEach(function (f) { f.disabled = !on; });
            });
            form.elements.notiNoManual.disabled = form.elements.notiNoManual.disabled || field('notiUnknown').checked;

            document.getElementById('sched-date-label').textContent = SHOW.long() ? 'Start Date' : 'Date';

            // Service 의 Noti Type / Code
            const r = rule();
            const code = document.getElementById('sched-code');
            code.hidden = !r.code;
            code.textContent = r.code ? 'Noti Type ' + r.code[0] + (r.code[1] ? ' · Code ' + r.code[1] : '') : '';

            document.getElementById('sched-mail-text').textContent = r.mail ? 'CCC로 ' + r.mail + ' 승인 메일을 전달했습니까?' : '';
            const placeholder = '6으로 시작하는 12자리 숫자'.replace('6', r.notiPrefix || '6');
            form.querySelectorAll('[data-noti-no]').forEach(function (i) { i.placeholder = placeholder; });

            // Description 의 의미. Escalation 은 'ESCA_' 로 시작한다 (벗어나면 손대지 않은 기본값은 지운다)
            const mode = descMode();
            const d = DESC[mode];
            const desc = field('desc');
            if (d) {
                const guide = document.getElementById('sched-desc-guide');
                document.getElementById('sched-desc-label').textContent = d.label;
                guide.textContent = d.guide;
                guide.hidden = !d.guide;
                desc.placeholder = d.placeholder;
                desc.required = d.required;
            }
            if (mode !== lastDescMode) {
                if (mode === 'escalation' && !desc.value) desc.value = 'ESCA_';
                if (lastDescMode === 'escalation' && desc.value === 'ESCA_') desc.value = '';
                lastDescMode = mode;
            }
        }

        // 고른 장비의 Contract Status 검사. 진행할 수 없으면 선택을 지운다
        async function checkContract() {
            const e = equip.value();
            if (e === picked) return;
            picked = null;
            if (e) {
                const c = CONTRACT[rule().equip] || {};
                let block = c.block && c.block[e.contract];
                if (block === 'VIP') block = VIP_BLOCK;
                if (!block && c.notInstall === 'block' && e.contract !== 'Installation') block = NOT_INSTALL;
                if (block) {
                    equipRoot.querySelectorAll('input[name="sched-equipPick"]').forEach(function (r) { r.checked = false; });
                    sync();
                    await siemens.alert(block);
                    return;
                }
                picked = e;
                field('salesApproval').value = '';
                if (c.notInstall === 'warn' && e.contract !== 'Installation') await siemens.alert(NOT_INSTALL);
            }
            sync();
            if (checked('notiReq') === '기존노티') renderNotis();
        }

        // 기존노티: 장비의 최근 노티 (최대 5개) + 노티없음. selected: 처음부터 골라 둘 번호 ('NONE' 은 노티없음)
        function renderNotis(selected) {
            const rows = findNotis(equipment()).slice(0, 5).map(function (n) {
                return `
                    <tr>
                        <td>\${esc(n.no)}</td>
                        <td>\${esc(n.desc)}</td>
                        <td>\${esc(n.date)}</td>
                        <td><input class="form-check-input" type="radio" name="notiPick" value="\${esc(n.no)}" aria-label="선택" required></td>
                    </tr>`;
            });
            rows.push(`
                <tr>
                    <td>노티없음</td>
                    <td></td>
                    <td></td>
                    <td><input class="form-check-input" type="radio" name="notiPick" value="NONE" aria-label="노티없음 선택" required></td>
                </tr>`);
            notiList.innerHTML = rows.join('');
            if (selected) check('notiPick', notiList.querySelector('input[value="' + CSS.escape(selected) + '"]') ? selected : 'NONE');
        }

        // 시간 'HH:MM' <-> 시 / 분 선택
        function getTime(key) {
            const h = field(key + 'H');
            const m = field(key + 'M');
            return !h.disabled && h.value && m.value ? h.value + ':' + m.value : '';
        }
        function setTime(key, value) {
            const parts = (value || '').split(':');
            field(key + 'H').value = parts[0] ? parts[0].padStart(2, '0') : '';
            // 5분 단위가 아닌 기존 값은 아래로 맞춘다
            field(key + 'M').value = parts[1] ? String(Math.floor(Number(parts[1]) / 5) * 5).padStart(2, '0') : '';
        }

        // ----- 이벤트 -----
        form.addEventListener('change', async function (e) {
            const name = e.target.name;
            // Service 가 바뀌면 Contract Status 규칙도 바뀌므로 장비를 다시 고른다
            if (name === 'work' || name === 'service' || name === 'name') {
                picked = null;
                equip.reset();
            }
            if (name === 'notiReq' && e.target.value === '기존노티') renderNotis();
            if (name === 'notiUnknown' && e.target.checked) field('notiNoManual').value = '';
            if (e.target.dataset.time === 'start') startTouched = true;
            if (e.target.dataset.time === 'arrival' && !startTouched) setTime('start', getTime('arrival'));
            sync();
            if (name === 'salesApproval' && e.target.value === '미승인') {
                await siemens.alert('CCC에서 담당 Sales에게 방문 여부를 확인할 예정입니다.\n노티 발행까지 시간이 소요될 수 있으니 참고 부탁드립니다.');
            }
            if (name === 'mailSent' && e.target.value === 'N') {
                await siemens.alert('CCC로 승인 메일을 보내지 않으면 노티를 받을 수 없습니다.\n즉시 승인 메일 전달해 주세요.');
            }
        });
        // 장비 검색: Search 버튼 / Enter / 목록 선택이 끝난 뒤 고른 장비를 검사한다
        equipRoot.addEventListener('click', checkContract);
        equipRoot.addEventListener('keydown', function (e) { if (e.key === 'Enter') checkContract(); });
        form.querySelectorAll('[data-noti-no]').forEach(function (i) {
            i.addEventListener('input', function () { i.value = i.value.replace(/\D/g, ''); });
        });

        function showStep(step) {
            editBody.hidden = step !== 'edit';
            confirmBody.hidden = step !== 'confirm';
            form.querySelectorAll('[data-step]').forEach(function (b) { b.hidden = b.dataset.step !== step; });
        }

        window.scheduleModal = {
            onSave: null,
            open: async function (row) {
                row = row || {};
                if (row.monitor === '잠금' && !ADMIN) {
                    await siemens.alert('관리자가 잠근 스케쥴은 수정할 수 없습니다.');
                    return;
                }
                current = row.work ? row : null;
                picked = null;
                pending = null;
                lastDescMode = '';
                form.reset();
                form.classList.remove('was-validated');
                equip.reset();
                notiList.innerHTML = '';
                startTouched = !!current;

                // 위에서부터 차례로 채우며 표시를 맞춘다 (앞의 선택이 뒤 항목의 표시를 정한다)
                if (field('name')) field('name').value = row.name || '';
                field('date').value = row.date || '';
                check('period', 'ONE');
                document.getElementById('sched-period-long').disabled = !!current;   // 수정은 그날 하루만
                check('work', row.work);
                sync();
                check('service', row.service);
                sync();
                check('standby', row.standby);
                check('call', (row.call || '').replace('통화', ''));   // 예전 값 '통화불가' → '불가'
                TIMES.forEach(function (k) { setTime(k, row[k]); });

                // 수정: 등록된 장비를 보여 준다 (다시 검색해서 고르면 바뀐다)
                const hasEquip = current && current.hospital;
                if (hasEquip && current.fl === 'Dummy') {
                    field('dummy').checked = true;
                    field('dummyHospital').value = current.hospital;
                    field('dummyEquip').value = current.equip;
                }
                equipCurrent.hidden = !hasEquip || current.fl === 'Dummy';
                equipCurrent.textContent = hasEquip ? '현재 장비: ' + [current.hospital, current.equip, current.fl, current.contract].filter(Boolean).join(' / ') : '';
                sync();
                field('salesApproval').value = row.salesApproval || '';
                check('mailSent', row.mailSent);

                // 노티: 노티있음 → 번호, 노티요청 → 신규노티 / 기존노티 (번호가 목록에 없으면 노티없음 + 직접 입력 또는 확인불가)
                check('notiRel', row.notiRel);
                sync();
                if (row.notiRel === '노티있음') {
                    field('notiNo').value = row.notiNo || '';
                } else if (row.notiRel === '노티요청' && row.notiNo) {
                    check('notiReq', row.notiNo === '신규노티' ? '신규노티' : '기존노티');
                    sync();
                    field('bl').value = row.bl || '';
                    if (row.notiNo !== '신규노티') {
                        renderNotis(row.notiNo);
                        sync();
                        if (row.notiNo === '확인불가') field('notiUnknown').checked = true;
                        else if (checked('notiPick') === 'NONE') field('notiNoManual').value = row.notiNo;
                    }
                }

                check('customerYn', current && SHOW.customer() ? (row.customer ? 'Y' : 'N') : '');
                sync();
                field('customer').value = row.customer || '';
                field('customerEmail').value = row.customerEmail || '';
                field(work() === 'Mobile Work' ? 'location' : 'desc').value = row.desc || '';
                field('priority').value = row.priority || '';
                // 새 스케쥴은 Display 로 시작
                check('monitor', row.monitor || '등록');
                sync();

                title.textContent = current ? 'Edit Schedule' : 'New Schedule';
                showStep('edit');
                siemens.modal.show(el);
            }
        };

        // 입력 값 검사 후 저장할 값을 만든다. 문제가 있으면 메시지를 띄우고 null
        async function collect() {
            sync();
            if (!siemens.form.validate(form)) {
                await siemens.alert('입력하지 않은 항목이 있습니다.');
                const first = form.querySelector(':invalid');
                if (first) first.focus();
                return null;
            }
            const r = rule();
            const isLong = checked('period') === 'LONG';
            const data = {
                date: field('date').value,
                dateTo: isLong ? field('dateTo').value : '',
                work: work(),
                service: checked('service'),
                standby: checked('standby'),
                call: checked('call'),
                notiType: r.code ? r.code[0] : '',
                code: r.code ? r.code[1] : '',
                hospital: '', equip: '', fl: '', contract: '', salesApproval: '',
                mailSent: checked('mailSent'),
                notiRel: checked('notiRel'),
                notiNo: '',
                bl: '',
                desc: work() === 'Mobile Work' ? field('location').value.trim() : field('desc').value.trim(),
                priority: field('priority').disabled ? '' : field('priority').value,
                customer: '', customerEmail: '',
                monitor: checked('monitor')
            };
            TIMES.forEach(function (k) { data[k] = getTime(k); });

            if (isLong && data.dateTo < data.date) return fail('End Date 는 Start Date 보다 빠를 수 없습니다.');
            if (data.travelTo && data.arrival && data.arrival < data.travelTo) return fail('Arrival 은 Travel to 보다 빠를 수 없습니다.');
            if (data.end <= data.start) return fail('End Time 은 Start Time 보다 늦어야 합니다.');

            if (r.equip) {
                // 고른 장비가 아직 검사되지 않았으면 Contract Status 를 검사한다
                if (!dummy() && equip.value() && equip.value() !== picked) {
                    await checkContract();
                    if (!picked) return null;
                }
                const e = equipment();
                if (!e) return fail('장비를 검색해서 선택하세요.');
                data.hospital = e.hospital;
                data.equip = e.equip;
                data.fl = e.fl;
                data.contract = e.contract;
                data.salesApproval = SHOW.sales() ? field('salesApproval').value : '';
            }

            if (r.noti) {
                const NOTI_NO = new RegExp('^' + (r.notiPrefix || '6') + '\\d{11}$');
                const noMsg = (r.notiPrefix || '6') + '으로 시작하지 않거나 12자리 숫자가 아닌 경우 진행할 수 없습니다.';
                if (data.notiRel === '노티있음') {
                    if (!NOTI_NO.test(field('notiNo').value)) return fail(noMsg);
                    data.notiNo = field('notiNo').value;
                } else if (r.noti !== 'simple') {
                    if (checked('notiReq') === '신규노티') {
                        data.notiNo = '신규노티';
                        if (r.newNoti === 'bl') data.bl = field('bl').value;
                    } else if (checked('notiPick') !== 'NONE') {
                        data.notiNo = checked('notiPick');
                    } else if (field('notiUnknown').checked) {
                        data.notiNo = '확인불가';
                    } else {
                        if (!NOTI_NO.test(field('notiNoManual').value)) return fail(noMsg);
                        data.notiNo = field('notiNoManual').value;
                    }
                }
            }

            if (checked('customerYn') === 'Y') {
                data.customer = field('customer').value.trim();
                data.customerEmail = field('customerEmail').value.trim();
            }
            if (field('name')) {
                const opt = field('name').selectedOptions[0];
                data.name = opt.value;
                data.team = opt.dataset.team;
                data.pernr = opt.dataset.pernr;
            }
            return data;
        }
        async function fail(msg) {
            await siemens.alert(msg);
            return null;
        }

        // 최종 확인: 값이 있는 항목만. 누르면 그 항목으로 돌아간다 [제목, 값, 돌아갈 입력 이름]
        function renderSummary(d) {
            const descLabel = d.work === 'Mobile Work' ? 'Location' : DESC[descMode()].label;
            const rows = [
                ['Name', d.name, 'name'],
                [d.dateTo ? 'Start Date' : 'Date', d.date, 'date'],
                ['End Date', d.dateTo, 'dateTo'],
                ['Work Type', d.work, 'work'],
                ['Service', d.service, 'service'],
                ['Noti Type', d.notiType, 'service'],
                ['Code', d.code, 'service'],
                ['Standby', d.standby, 'standby'],
                ['통화연결', d.call, 'call'],
                ['Travel to', d.travelTo, 'travelToH'],
                ['Arrival', d.arrival, 'arrivalH'],
                ['Start Time', d.start, 'startH'],
                ['End Time', d.end, 'endH'],
                ['Hospital Name', d.hospital, 'dummy'],
                ['Equipment Name', d.equip, 'dummy'],
                ['Functional Location', d.fl, 'dummy'],
                ['Contract Status', d.contract, 'dummy'],
                ['Sales Approval', d.salesApproval, 'salesApproval'],
                ['CCC 승인 메일', d.mailSent === 'Y' ? '전달완료' : d.mailSent === 'N' ? '미전달' : '', 'mailSent'],
                ['Noti Release', d.notiRel, 'notiRel'],
                ['Noti No.', d.notiNo, 'notiRel'],
                ['BL', d.bl, 'bl'],
                [descLabel, d.desc, d.work === 'Mobile Work' ? 'location' : 'desc'],
                ['Priority', d.priority, 'priority'],
                ['Customer Name', d.customer, 'customer'],
                ['Email', d.customerEmail, 'customerEmail'],
                ['Real-time Monitor', { '등록': 'Display', '숨김': 'Hidden' }[d.monitor] || d.monitor, 'monitor']
            ];
            document.getElementById('sched-summary').innerHTML = rows.filter(function (r) { return r[1]; }).map(function (r) {
                return `<tr data-focus="\${esc(r[2])}"><th>\${esc(r[0])}</th><td>\${esc(r[1])}</td></tr>`;
            }).join('');
        }

        // [다음] → 최종 확인
        form.addEventListener('submit', async function (e) {
            e.preventDefault();
            pending = await collect();
            if (!pending) return;
            renderSummary(pending);
            showStep('confirm');
        });

        // 확인 화면의 항목을 누르면 입력 화면의 그 항목으로
        document.getElementById('sched-summary').addEventListener('click', function (e) {
            const tr = e.target.closest('tr[data-focus]');
            if (!tr) return;
            showStep('edit');
            // 장비 항목은 장비 영역으로 (Dummy 가 꺼져 있으면 검색 칸)
            const input = form.querySelector('[name="' + tr.dataset.focus + '"]:not(:disabled)') || equipRoot.querySelector('input:not(:disabled)');
            if (!input) return;
            input.closest('.sched-row').scrollIntoView({ block: 'center' });
            input.focus();
        });
        document.getElementById('sched-back').addEventListener('click', function () { showStep('edit'); });

        // [저장]: 샘플은 화면의 목록만 바꾼다. 실제 화면은 서버에 저장한 뒤 목록을 다시 조회한다
        document.getElementById('sched-save').addEventListener('click', async function () {
            const data = pending;
            const dateTo = data.dateTo;
            delete data.dateTo;
            siemens.modal.close(el);
            if (current) {
                if (scheduleModal.onSave) scheduleModal.onSave(Object.assign(current, data), false);
            } else {
                // Long-term: Start Date ~ End Date 의 날짜마다 한 건
                const days = [];
                for (let d = siemens.util.parseDate(data.date); siemens.util.formatDate(d, 'yyyy-MM-dd') <= (dateTo || data.date); d.setDate(d.getDate() + 1)) {
                    days.push(siemens.util.formatDate(d, 'yyyy-MM-dd'));
                }
                days.forEach(function (date) {
                    if (scheduleModal.onSave) scheduleModal.onSave(Object.assign({}, data, { date: date }), true);
                });
            }
            await siemens.alert('저장되었습니다.');
        });
    })();
</script>
