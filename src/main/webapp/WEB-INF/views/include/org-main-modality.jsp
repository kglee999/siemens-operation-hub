<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Main Modality 선택 상자 (보내는 이름 mainModality). 검색 폼과 등록 / 수정 팝업이 함께 쓴다. 라벨과 배치는 부르는 화면이 정한다.
     컨트롤러가 model 에 mainModalityList (HrType.MODALITY 의 목록) 를 넣어야 한다.
     검색 폼: <jsp:include page="/WEB-INF/views/include/org-main-modality.jsp"/>
     선택 파라미터 (jsp:param): id (기본 search-main-modality. 팝업은 뒤 화면의 검색 폼과 겹치지 않게 준다), blank (빈 항목의 글자, 없거나 비었으면 전체),
     label (aria-label, <label> 이 없을 때), selected (선택된 값), required ('true'), disabled ('true')
     data-team: 그 Modality 를 고를 수 있는 Team (공백으로 구분). 팝업이 Team 에 따라 항목을 거를 때 쓴다 --%>
<select class="form-select" id="<c:out value="${empty param.id ? 'search-main-modality' : param.id}"/>" name="mainModality"<c:if test="${not empty param.label}"> aria-label="<c:out value='${param.label}'/>"</c:if>${param.required eq 'true' ? ' required' : ''}${param.disabled eq 'true' ? ' disabled' : ''}>
    <option value=""><c:out value="${empty param.blank ? '전체' : param.blank}"/></option>
    <c:forEach var="item" items="${mainModalityList}">
        <option value="<c:out value='${item.code}'/>" data-team="<c:out value='${item.mainTeamCodes}'/>"<c:if test="${item.code eq param.selected}"> selected</c:if>><c:out value="${item.code}"/></option>
    </c:forEach>
</select>
