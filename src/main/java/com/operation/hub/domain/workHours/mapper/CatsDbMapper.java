package com.operation.hub.domain.workHours.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.operation.hub.model.batch.CatsDb;

/**
 * 52시간 CATSDB 원천 데이터 (siemens_catsdb). SQL 은 mybatis/mapper/workHours/CatsDbMapper.xml
 * CS Webtool 의 TestRpaDao (deleteCatsDb, insertCatsDb).
 */
@Mapper
public interface CatsDbMapper {

    // 작업날짜가 기간 안인 행 삭제 (수신 전)
    int deleteByWorkdate(@Param("startDate") String startDate, @Param("endDate") String endDate);

    // 고유번호가 같은 행 삭제 (작업날짜가 바뀌어 기간 밖에 남아 있는 행)
    int deleteByCounter(@Param("counterList") List<String> counterList);

    // 여러 행 등록
    int insert(@Param("list") List<CatsDb> list, @Param("createdBy") String createdBy);
}
