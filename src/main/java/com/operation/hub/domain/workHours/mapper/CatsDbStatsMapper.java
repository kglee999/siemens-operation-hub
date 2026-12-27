package com.operation.hub.domain.workHours.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.operation.hub.model.batch.CatsDb;
import com.operation.hub.model.batch.CatsDbStats;

/**
 * 52시간 가공정보 (siemens_catsdb_stats). SQL 은 mybatis/mapper/workHours/CatsDbStatsMapper.xml
 * CS Webtool 의 WorkingDao 중 근무시간 계산 부분.
 */
@Mapper
public interface CatsDbStatsMapper {

    // 기간의 사람 / 날짜별 구분별 시간 합계 (사번, 날짜 순서)
    List<CatsDbStats> findDailyList(@Param("startDate") String startDate, @Param("endDate") String endDate);

    // 자정(0000)에 끝나 다음날로 이어질 수 있는 작업 (사번, 날짜, 시작시각 순서)
    List<CatsDb> findMidnightList(@Param("startDate") String startDate, @Param("endDate") String endDate);

    // 그 사람의 그날 휴식(850)이 아닌 마지막 작업의 Noti 번호
    String findLastRaufnr(@Param("pernr") String pernr, @Param("workdate") String workdate);

    // 그 사람의 그날 같은 Noti 의 작업과 휴식 (시작시각 순서)
    List<CatsDbStats> findNextList(@Param("pernr") String pernr, @Param("workdate") String workdate, @Param("raufnr") String raufnr);

    // 기간의 가공정보 삭제
    int deleteByWorkdate(@Param("startDate") String startDate, @Param("endDate") String endDate);

    // 여러 행 등록
    int insert(@Param("list") List<CatsDbStats> list, @Param("createdBy") String createdBy);
}
