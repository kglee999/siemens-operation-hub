package com.operation.hub.admin.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.operation.hub.admin.model.Pmts;
import com.operation.hub.admin.model.search.PmtsCondition;
import com.operation.hub.admin.model.PmtsData;

// PM/TS 그룹 관리 (siemens_pmts). 대상은 siemens_hr_data 의 CSE 팀. SQL 은 mybatis/mapper/admin/PmtsMapper.xml
@Mapper
public interface PmtsMapper {

    // 목록: 대상 CSE 한 명당 한 행, 검색 연도의 1 ~ 12월 그룹을 month1 ~ month12 로
    List<PmtsData> findAll(PmtsCondition search);

    // 대상 CSE 중 idx 가 목록에 있는 사람 (그리드 저장)
    List<PmtsData> findHrListByIdx(@Param("idxList") List<Long> idxList);

    // 대상 CSE 중 이름(한글)이 같은 사람 (엑셀 업로드). 동명이인이면 여러 건
    List<PmtsData> findHrListByKorName(String korName);

    // 한 사람의 한 해 값을 모두 지운다 (다시 저장하기 전)
    int deleteByHrIdx(@Param("year") String year, @Param("hrIdx") Long hrIdx);

    // 여러 행 등록
    int insert(@Param("list") List<Pmts> list);
}
