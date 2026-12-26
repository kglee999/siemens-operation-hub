package com.operation.hub.domain.dispatch724.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.operation.hub.model.DispatchHistory;
import com.operation.hub.model.excel.DispatchHistoryExcelDownload;
import com.operation.hub.model.search.DispatchHistoryCondition;

// 724 CSE Dispatch History (siemens_dispatch_history). SQL 은 mybatis/mapper/dispatch724/Dispatch724HistoryMapper.xml
@Mapper
public interface Dispatch724HistoryMapper {

    int countAll(DispatchHistoryCondition search);

    // 목록 (한 페이지)
    List<DispatchHistory> findAll(DispatchHistoryCondition search);

    // 엑셀 다운로드: 검색 조건에 맞는 전체 목록
    List<DispatchHistoryExcelDownload> findExcelList(DispatchHistoryCondition search);

    DispatchHistory findByIdx(long idx);

    int update(DispatchHistory param);

    // 기간 안에서 before 와 Service (Noti) / 장비 정보가 같은 다른 이력의 Noti 를 바꾼다 (before 행은 제외)
    int updateNotiByNoti(@Param("before") DispatchHistory before, @Param("serviceNoti") String serviceNoti,
                         @Param("startDate") String startDate, @Param("endDate") String endDate, @Param("updatedBy") String updatedBy);
}
