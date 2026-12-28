<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 검색 폼의 조직설정: Team / Region / Main Modality 선택 상자 (Real-time 모니터링, 업무현황, 일별현황).
     검색 폼의 .siemens-row 안에 <jsp:include page="/WEB-INF/views/include/org-search.jsp"/> 로 넣는다.
     컨트롤러가 model 에 teamList, regionList (HrType 의 값), mainModalityList (HrType.MODALITY.mainList()) 를 넣어야 한다.
     보내는 이름은 team, region, mainModality (검색 조건 클래스의 필드 이름) --%>
<div class="siemens-col siemens-col-2"><div class="siemens-fg"><div class="siemens-fg-label"><label for="search-team">조직설정</label></div><div class="siemens-fg-field"><div class="siemens-selects">
    <jsp:include page="/WEB-INF/views/include/org-team.jsp">
        <jsp:param name="blank" value="Team"/>
        <jsp:param name="label" value="Team"/>
    </jsp:include>
    <jsp:include page="/WEB-INF/views/include/org-region.jsp">
        <jsp:param name="blank" value="Region"/>
        <jsp:param name="label" value="Region"/>
    </jsp:include>
    <jsp:include page="/WEB-INF/views/include/org-main-modality.jsp">
        <jsp:param name="blank" value="Main Modality"/>
        <jsp:param name="label" value="Main Modality"/>
    </jsp:include>
</div></div></div></div>
