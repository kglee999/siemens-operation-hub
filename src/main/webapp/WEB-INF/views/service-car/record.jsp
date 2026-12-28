<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 운행기록부 (CS Webtool serviceCar/serviceCar_record.jsp). ServiceCarRecordController, 자신에게 배정된 차량만 --%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="/WEB-INF/views/include/head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/assets/css/cswt/service-car.css'/>">
    <title>운행기록부 | Operation Hub</title>
</head>
<body class="nav-md">
<div class="main_container">
    <jsp:include page="/WEB-INF/views/include/sidebar.jsp"/>
    <div class="sidebar-backdrop"></div>
    <jsp:include page="/WEB-INF/views/include/topnav.jsp"/>

    <main class="right_col" role="main">
    <div class="page-title">
        <h3>운행기록부</h3>
    </div>

    <form id="search-form" method="get" action="<c:url value='/service-car/record'/>">
        <div class="x_panel">
            <div class="x_content">
                <div class="siemens-row">
                    <div class="siemens-col"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-member-idx">차량선택</label></div><div class="siemens-fg-field"><select class="form-select" id="search-member-idx" name="memberIdx">
                        <option value="">차량선택</option>
                        <c:forEach var="m" items="${memberList}"><option value="<c:out value='${m.idx}'/>"><c:out value="${m.carNum}"/></option></c:forEach>
                    </select></div></div></div>
                    <div class="siemens-col siemens-col-2"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-first-date">기간설정</label></div><div class="siemens-fg-field"><div class="input-group siemens-period"><span class="input-group-text"><i class="bi bi-calendar3"></i></span><input type="date" class="form-control" id="search-first-date" name="firstDate" value="<c:out value='${firstDate}'/>" required><span class="input-group-text">~</span><input type="date" class="form-control" id="search-last-date" name="lastDate" value="<c:out value='${lastDate}'/>" required aria-label="기간 종료일"></div></div></div></div>
                </div>
            </div>
            <div class="x_content">
                <div class="btn-row center">
                    <button class="btn btn-success" type="submit">검색하기</button>
                    <button class="btn btn-success" type="button" id="btn-record-excel">다운로드</button>
                </div>
            </div>
        </div>
    </form>

    <div class="btn-row end mb-1">
        <button class="btn btn-success" type="button" id="btn-record-excel-upload">엑셀 업로드</button>
    </div>
    <div class="x_panel">
        <div class="x_content">
            <%-- 세로 스크롤 (제목 줄 고정) --%>
            <div class="svc-record-wrap">
                <table class="table table-striped jambo_table svc-record-table${mobile ? ' svc-record-mobile' : ''}" id="record-list">
                </table>
                <%-- 합계 (CS Webtool 과 같이 목록의 맨 끝에 일반 줄로 붙는다). 조회된 줄이 있을 때만 붙이고, 모바일은 세로 3줄 --%>
                <template id="record-sum">
                <c:choose>
                <c:when test="${mobile}">
                <tr>
                    <td colspan="3">과세기간 총 주행거리(km)</td>
                    <td colspan="2" data-sum="driving"></td>
                </tr>
                <tr>
                    <td colspan="3">과세기간 업무용 사용거리(km)</td>
                    <td colspan="2" data-sum="work"></td>
                </tr>
                <tr>
                    <td colspan="3">업무사용비율(%)</td>
                    <td colspan="2" data-sum="rate"></td>
                </tr>
                </c:when>
                <c:otherwise>
                <tr>
                    <td colspan="3" rowspan="2"></td>
                    <td colspan="3">과세기간 총 주행거리(km)</td>
                    <td colspan="3">과세기간 업무용 사용거리(km)</td>
                    <td colspan="3">업무사용비율(%)</td>
                </tr>
                <tr>
                    <td colspan="3" data-sum="driving"></td>
                    <td colspan="3" data-sum="work"></td>
                    <td colspan="3" data-sum="rate"></td>
                </tr>
                </c:otherwise>
                </c:choose>
                </template>
            </div>
        </div>
    </div>
    </main>
</div>
<script>
    (function () {
        'use strict';

        const form = document.getElementById('search-form');
        const el = form.elements;

        // 모바일 / 태블릿 화면인지 (서버가 User-Agent 로 판별)
        const mobile = ${mobile ? 'true' : 'false'};

        // 입력제한 차량은 오늘 기준 1개월 전 ~ 1개월 후만 입력할 수 있다
        const inputColumn = ['editable', '', { className: 'col-btn',
            render: function (v, type, row) {
                return v ? '<button type="button" class="btn btn-info record-input" data-use-date="' + siemens.util.escapeHtml(row.useDate) + '">입력</button>' : '수정불가';
            } }];

        const columns = [
            ['useDateNm', '사용일자', { className: 'col-date' }],
            ['deptName', '부서', { className: 'col-dept' }],
            ['korName', '성명', { className: 'col-name' }],
            ['beforePanelKm', '주행 전 계기판<br>거리(km)', { number: true }],
            ['afterPanelKm', '주행 후 계기판<br>거리(km)', { number: true }],
            ['drivingKm', '주행거리(km)', { number: true }],
            ['workKm', '출/퇴근용(km)', { number: true }],
            ['companyWorkKm', '일반업무용(km)', { number: true }],
            ['personalWorkKm', '개인업무용(km)', { number: true }],
            ['chargeKwh', '전기차<br>충전량(kWh)', { number: true }],
            ['remark', '비고', { className: 'col-remark a-left' }],
            inputColumn
        ];

        // 모바일: 사용일자(날짜와 요일 두 줄), 세 거리, 입력 버튼만 보이고 충전량(입력한 날만)과 비고는 그 아래 줄에 나온다
        const mobileColumns = [
            ['useDateNm', '사용일자', { className: 'col-date',
                render: function (v, type) {
                    return type !== 'display' ? v : siemens.util.escapeHtml(v).replace(' (', '<br>(');
                } }],
            ['workKm', '출/퇴근용(km)', { number: true }],
            ['companyWorkKm', '일반업무용(km)', { number: true }],
            ['personalWorkKm', '개인업무용(km)', { number: true }],
            inputColumn
        ];

        const table = siemens.dataTable('#record-list', {
            url: '/service-car/record/list',
            form: form,
            scroll: 600,
            empty: '조회된 운행기록이 없습니다. 차량과 기간을 확인해 주세요.',
            columns: mobile ? mobileColumns : columns,
            onLoad: function (rows, data) {
                if (!rows.length) return;

                // 합계 줄을 목록 끝에 붙인다 (다시 조회하면 DataTables 가 tbody 를 비우고 새로 그린다)
                const sumRows = document.getElementById('record-sum').content.cloneNode(true);
                sumRows.querySelector('[data-sum="driving"]').textContent = siemens.util.comma(data.sum.drivingSum);
                sumRows.querySelector('[data-sum="work"]').textContent = siemens.util.comma(data.sum.workSum);
                sumRows.querySelector('[data-sum="rate"]').textContent = data.sum.workRate + ' %';
                document.querySelector('#record-list > tbody').append(sumRows);
            }
        });

        // 모바일: 줄마다 충전량 / 비고 줄을 아래에 붙이고 사용일자 칸을 두 줄에 걸친다 (목록을 그릴 때마다 줄이 새로 만들어진다)
        if (mobile) {
            table.on('draw', function () {
                table.rows({ page: 'current' }).every(function () {
                    if (this.child.isShown()) return;

                    const row = this.data();
                    const charge = siemens.util.isEmpty(row.chargeKwh) ? '' : '충전량 ' + siemens.util.comma(row.chargeKwh) + ' kWh';
                    const text = [charge, row.remark].filter(Boolean).join(' / ');
                    const td = Object.assign(document.createElement('td'), { colSpan: 4, className: 'a-left', textContent: text });
                    const tr = document.createElement('tr');
                    tr.append(td);
                    this.child(tr).show();
                    this.node().cells[0].rowSpan = 2;
                });
            });
        }

        // 기간은 최대 2년: 한쪽 날짜를 고르면 다른 쪽에서 고를 수 있는 범위를 맞춘다
        function addYears(value, years) {
            const date = siemens.util.parseDate(value);
            date.setFullYear(date.getFullYear() + years);
            return siemens.util.formatDate(date, 'yyyy-MM-dd');
        }

        function limitPeriod() {
            if (el.lastDate.value) {
                el.firstDate.min = addYears(el.lastDate.value, -2);
                el.firstDate.max = el.lastDate.value;
            }
            if (el.firstDate.value) {
                el.lastDate.min = el.firstDate.value;
                el.lastDate.max = addYears(el.firstDate.value, 2);
            }
        }

        // 차량이나 기간을 바꾸면 바로 조회한다. 날짜를 입력하는 중(연도가 덜 들어간 값 등)에는 조회하지 않는다
        form.addEventListener('change', function () {
            if (!form.checkValidity()) return;
            limitPeriod();
            table.reload();
        });
        limitPeriod();

        document.getElementById('btn-record-excel').addEventListener('click', async function () {
            if (!el.memberIdx.value) {
                await siemens.alert('차량을 선택해주세요.');
                return;
            }
            if (!form.reportValidity()) return;
            await siemens.excel.download('/service-car/record/excel', form);
        });

        // 업로드 팝업이 닫히면 목록을 다시 조회한다
        document.getElementById('btn-record-excel-upload').addEventListener('click', async function () {
            await siemens.modal.open('/service-car/record/excel-upload-form', null, { onClose: function () { table.reload(); } });
        });

        // 입력 팝업. 저장하고 닫혔을 때만 다시 조회한다
        table.on('click', '.record-input', async function (e) {
            const params = { memberIdx: el.memberIdx.value, useDate: e.target.dataset.useDate };
            await siemens.modal.open('/service-car/record/form', params, { onClose: function (saved) { if (saved) table.reload(); } });
        });
    })();
</script>
</body>
</html>
