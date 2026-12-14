package com.operation.hub.dispatch724.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.operation.hub.dispatch724.model.CseDispatch;
import com.operation.hub.dispatch724.model.CseDispatchType;

// 724 CSE List (siemens_dispatch_type, siemens_dispatch). SQL 은 mybatis/mapper/dispatch/CseListMapper.xml
@Mapper
public interface CseListMapper {

    // 한 날짜의 Dispatch 타입 (정렬 순번 순서)
    List<CseDispatchType> findTypeList(@Param("date") String date);

    // 한 날짜의 배정 엔지니어 (정렬 순번, 사번 순서)
    List<CseDispatch> findAll(@Param("date") String date);

    // 한 날짜의 Dispatch 타입 수 (그 날짜의 배정표가 있는지)
    int countTypeByDate(@Param("date") String date);

    // 그 날짜보다 앞서 배정표가 있는 마지막 날짜 (없으면 null)
    String findLatestDate(@Param("date") String date);

    // 한 날짜에서 list 에 없는 Dispatch 타입을 지운다 (list 가 비면 그 날짜 전체)
    int deleteTypeExcept(@Param("date") String date, @Param("list") List<CseDispatchType> list);

    // Dispatch 타입 등록 (있으면 타입 / 순번 수정). 목록 순서가 정렬 순번
    int insertType(@Param("date") String date, @Param("list") List<CseDispatchType> list);

    // 한 날짜에서 list 에 없는 엔지니어를 지운다 (list 가 비면 그 날짜 전체)
    int deleteExcept(@Param("date") String date, @Param("list") List<CseDispatch> list);

    // 엔지니어 등록 (있으면 이름 / 순번 수정). 목록 순서가 정렬 순번
    int insert(@Param("date") String date, @Param("list") List<CseDispatch> list);

    // fromDate 의 Dispatch 타입을 toDate 로 복사 (스케줄러)
    int insertTypeCopy(@Param("fromDate") String fromDate, @Param("toDate") String toDate);

    // Rotation 으로 채울 CSE: 724 Standby (ON 이거나 오늘이 Standby OFF 기간) + Region / Sub Region / Modality 가 같은 Staff
    List<CseDispatch> findRotationList(@Param("region") String region, @Param("subRegion") String subRegion,
                                       @Param("modality") String modality, @Param("role") String role);

    // Responsible CSE: 그 날짜 / Region / Modality 의 724 당직 관리 사람 (당직 순번 순서, 지금의 siemens_hr_data 이름)
    List<CseDispatch> findResponsibleList(@Param("date") String date, @Param("region") String region, @Param("modality") String modality);

    // 이름(한글 또는 영문)이 같은 사용자 (삭제되지 않은). 동명이인이면 여러 건
    List<CseDispatch> findHrListByName(@Param("name") String name);
}
