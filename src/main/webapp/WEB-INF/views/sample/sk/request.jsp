<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- SK Request (서비스키 요청) 퍼블. 샘플 데이터만 표시하는 정적 화면.
     - 자신과 Team / Company / Modality 가 같은 직원의 요청 목록을 월 단위로 보여 준다 (최근 요청 순, 최대 5년 보관).
     - New Request: SK Type → Level → BL → 장비 선택 → Dongle ID → 최종 확인 → 저장 (발행여부는 '발행 전').
     - 발행여부는 SK Request List 에서 Admin 이 바꾸며 여기서는 조회만 한다.
     - 샘플 요청자는 Team CSE / Company SHL 로 가정한다. --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/egn-schedule.css'/>">
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/request.css'/>">
    <title>SK Request | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <div class="page-title">
        <h3>SK Request</h3>
    </div>

    <div class="x_panel">
        <div class="x_content">
            <div class="ts-date-nav mb-0" id="dateNav">
                <button type="button" class="ts-date-btn" data-nav="prev" aria-label="이전 달"><i class="bi bi-caret-left-fill"></i></button>
                <label class="ts-date" for="baseMonth">
                    <span id="baseMonthText">2026년 4월</span>
                    <input type="month" id="baseMonth" value="2026-04" aria-label="조회 월">
                </label>
                <button type="button" class="ts-date-btn" data-nav="next" aria-label="다음 달"><i class="bi bi-caret-right-fill"></i></button>
            </div>
        </div>
    </div>

    <div class="btn-row end mb-1">
        <span class="ts-count">총 <strong id="listCount">0</strong>건</span>
        <button type="button" class="btn btn-default" id="btnExcel">엑셀받기</button>
        <button type="button" class="btn btn-success" id="btnNew">New Request</button>
    </div>
    <div class="x_panel">
        <div class="x_content">
            <table class="table table-striped jambo_table" id="tableList"></table>
        </div>
    </div>

    <%-- New Request --%>
    <div class="modal fade" id="skModal" tabindex="-1" aria-labelledby="skModalTitle" aria-hidden="true" data-bs-backdrop="static">
        <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="skModalTitle">New Request</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="닫기"></button>
                </div>
                <form id="skForm" onsubmit="return false;">
                    <div class="modal-body req-form">
                        <div class="req-row">
                            <div class="req-label">SK Type</div>
                            <div class="req-field siemens-radio">
                                <c:forEach var="v" items="All,Service Key,License File" varStatus="st">
                                    <div class="form-check form-check-inline">
                                        <input class="form-check-input" type="radio" name="skType" id="skType${st.index}" value="${v}">
                                        <label class="form-check-label" for="skType${st.index}">${v}</label>
                                    </div>
                                </c:forEach>
                            </div>
                        </div>
                        <div class="req-row">
                            <div class="req-label">Level</div>
                            <div class="req-field siemens-radio">
                                <c:forEach var="v" items="7,6,5,4,3,2,1,9" varStatus="st">
                                    <div class="form-check form-check-inline">
                                        <input class="form-check-input" type="radio" name="level" id="skLevel${st.index}" value="${v}">
                                        <label class="form-check-label" for="skLevel${st.index}">${v}</label>
                                    </div>
                                </c:forEach>
                                <p class="guide-text mb-0">License File 은 Level 을 선택하지 않습니다.</p>
                            </div>
                        </div>
                        <div class="req-row">
                            <div class="req-label">BL</div>
                            <div class="req-field siemens-radio">
                                <c:forEach var="v" items="AX,CT,MI,MR,RO,SY,XP" varStatus="st">
                                    <div class="form-check form-check-inline">
                                        <input class="form-check-input" type="radio" name="bl" id="skBl${st.index}" value="${v}">
                                        <label class="form-check-label" for="skBl${st.index}">${v}</label>
                                    </div>
                                </c:forEach>
                            </div>
                        </div>
                        <div class="req-row">
                            <div class="req-label">장비 선택</div>
                            <div class="req-field">
                                <jsp:include page="/WEB-INF/views/sample/com/_equip-search.jsp">
                                    <jsp:param name="id" value="skEquip"/>
                                    <jsp:param name="extra" value="Contract Status"/>
                                    <jsp:param name="extraKey" value="contract"/>
                                    <jsp:param name="notFound" value="찾을 수 없는 번호입니다. 다시 확인 후 요청해 주세요."/>
                                </jsp:include>
                            </div>
                        </div>
                        <div class="req-row">
                            <div class="req-label"><label for="skDongle">Dongle ID</label></div>
                            <div class="req-field">
                                <input type="text" class="form-control" id="skDongle" name="dongle" maxlength="30" placeholder="특정 Dongle ID가 필요하시면 입력해 주세요">
                                <p class="guide-text mb-0">모른다면 빈칸으로 두고 "확인" 버튼을 눌러 주시기 바랍니다.</p>
                            </div>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-default" data-bs-dismiss="modal">취소</button>
                        <button type="submit" class="btn btn-success">확인</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
    </main>
</div>
<%@ include file="/WEB-INF/views/include/scripts.jsp" %>
<script>
    (function () {
        'use strict';

        // 샘플 요청자 (로그인 사용자)
        const ME = { team: 'CSE', company: 'SHL', name: '김태형', pernr: '20259930' };

        const baseMonth = document.getElementById('baseMonth');

        // ----- 목록: 조회 월의 요청, 최근 순 -----
        const table = siemens.dataTable('#tableList', {
            url: '/sample/data/sk-request',
            count: '#listCount',
            scroll: 560,
            filter: true,
            empty: '요청 내역이 없습니다.',
            columns: [
                ['date', 'Date'], ['time', 'Time'], ['team', 'Team'], ['company', 'Company'], ['name', 'Name'], ['pernr', 'Personnel No'],
                ['type', 'SK Type'], ['level', 'Level'], ['bl', 'BL'], ['hospital', '병원명'], ['equip', '장비명'],
                ['fl', 'Functional Location'], ['sn', 'Serial No'], ['active', 'Active'], ['contract', 'Contract Status'],
                ['dongle', 'Dongle ID'], ['status', '발행여부']
            ]
        });
        table.search.fixed('month', function (s, r) { return r.date.substring(0, 7) === baseMonth.value; });

        // ----- 조회 월 이동 -----
        const nav = siemens.dateNav('#dateNav', { onChange: function () { table.draw(); } });
        document.getElementById('btnExcel').addEventListener('click', function () { siemens.toast('엑셀 파일을 다운로드합니다.', 'success'); });

        // ----- New Request -----
        const modal = bootstrap.Modal.getOrCreateInstance(document.getElementById('skModal'));
        const form = document.getElementById('skForm');
        const equip = equipSearch('skEquip');
        const checked = function (name) { const el = form.querySelector('[name=' + name + ']:checked'); return el ? el.value : ''; };

        // License File 은 Level, Dongle ID 를 받지 않는다
        function syncType() {
            const license = checked('skType') === 'License File';
            siemens.form.enable(form.elements.level, !license);
            siemens.form.enable(form.elements.dongle, !license);
        }
        form.querySelectorAll('[name=skType]').forEach(function (r) { r.addEventListener('change', syncType); });
        form.querySelectorAll('[name=level]').forEach(function (r) {
            r.addEventListener('change', function () {
                if (r.value === '9') siemens.alert('Level 9는 발행까지 시간이 소요될 수 있습니다.');
            });
        });

        document.getElementById('btnNew').addEventListener('click', function () {
            form.reset();
            equip.reset();
            syncType();
            modal.show();
        });

        form.addEventListener('submit', async function () {
            const type = checked('skType'), level = checked('level'), bl = checked('bl'), e = equip.value();
            if (!type) return siemens.alert('SK Type을 선택하세요.');
            if (type !== 'License File' && !level) return siemens.alert('Level을 선택하세요.');
            if (!bl) return siemens.alert('BL을 선택하세요.');
            if (!e) return siemens.alert('장비를 검색해서 선택하세요.');

            // 요청자 Team 이 CSE / RSC 면 장비의 Service by 가 비어 있어야 한다
            if ((ME.team === 'CSE' || ME.team === 'RSC') && e.serviceBy) {
                return siemens.alert('해당 장비의 서비스 담당자가 아닙니다. (발급불가)');
            }
            if (e.active !== 'ACTV') {
                await siemens.alert('Inactive 장비로 Sales와 확인 후 발행될 예정입니다.\n발행까지 다소 시간이 소요될 수 있으니 참고 부탁드립니다.');
            }

            const dongle = form.elements.dongle.value.trim();
            const summary = ['SK Type : ' + type, 'Level : ' + level, 'BL : ' + bl, 'Hospital Name : ' + e.hospital, 'Equipment Name : ' + e.equip,
                'Contract Status : ' + e.contract, 'Functional Location : ' + e.fl, 'Serial No : ' + e.sn, 'Dongle ID : ' + dongle, '', '요청하시겠습니까?'].join('\n');
            if (!await siemens.confirm(summary, { okText: '저장' })) return;

            const now = new Date();
            // 샘플은 화면의 목록 맨 위에 넣는다. 실제 화면은 서버에 저장한 뒤 table.reload() 로 다시 조회한다
            const request = {
                date: siemens.util.formatDate(now, 'yyyy-MM-dd'), time: siemens.util.formatDate(now, 'HH:mm'),
                team: ME.team, company: ME.company, name: ME.name, pernr: ME.pernr,
                type: type, level: level, bl: bl, hospital: e.hospital, equip: e.equip, fl: e.fl, sn: e.sn,
                active: e.active, contract: e.contract, dongle: dongle, status: '발행 전'
            };
            table.clear().rows.add([request].concat(table.rows().data().toArray()));
            modal.hide();
            nav.set(now);   // 요청한 달로 이동
            table.draw();
            siemens.toast('서비스키 발행을 요청했습니다.', 'success');
        });

    })();
</script>
</body>
</html>
