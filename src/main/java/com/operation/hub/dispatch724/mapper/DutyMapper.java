package com.operation.hub.dispatch724.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.operation.hub.dispatch724.model.Duty;

// 724 당직 관리 (siemens_duty). SQL 은 mybatis/mapper/dispatch/DutyMapper.xml
@Mapper
public interface DutyMapper {

    // 한 날짜 / Region / Modality 의 당직 순번 (순번 순서, 삭제된 사용자 제외)
    List<Duty> findAll(@Param("dutyDate") String dutyDate, @Param("region") String region, @Param("modality") String modality);

    // 이름(한글 또는 영문)이 같은 사용자 (삭제되지 않은). 동명이인이면 여러 건
    List<Duty> findHrListByName(String name);

    // 한 날짜 / Region / Modality 의 순번을 모두 지운다 (다시 저장하기 전)
    int deleteByDutyKey(@Param("dutyDate") String dutyDate, @Param("region") String region, @Param("modality") String modality);

    // 여러 행 등록
    int insert(@Param("list") List<Duty> list);
}
