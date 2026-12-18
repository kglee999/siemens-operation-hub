package com.operation.hub.serviceCar.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.operation.hub.serviceCar.model.ServiceCarStatsRow;
import com.operation.hub.serviceCar.model.excel.ServiceCarStatsExcelDownload;
import com.operation.hub.serviceCar.model.search.ServiceCarStatsCondition;

// 운행기록통계: 배정별 운행기록 합계. SQL 은 mybatis/mapper/serviceCar/ServiceCarStatsMapper.xml
@Mapper
public interface ServiceCarStatsMapper {

    // 목록의 전체 줄 수: 기간 안에 운행기록이 있는 배정의 수
    int countAll(ServiceCarStatsCondition search);

    // 목록 한 페이지
    List<ServiceCarStatsRow> findAll(ServiceCarStatsCondition search);

    // 엑셀 다운로드: 검색 조건에 맞는 전체 목록
    List<ServiceCarStatsExcelDownload> findExcelList(ServiceCarStatsCondition search);
}
