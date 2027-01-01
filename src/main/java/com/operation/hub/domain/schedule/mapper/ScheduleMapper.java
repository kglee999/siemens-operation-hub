package com.operation.hub.domain.schedule.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.operation.hub.model.Schedule;
import com.operation.hub.model.ScheduleList;

// 스케쥴 관리 (siemens_schedule). My Schedule / Team Schedule 이 같이 쓴다. SQL 은 mybatis/mapper/schedule/ScheduleMapper.xml
@Mapper
public interface ScheduleMapper {

    // 스케쥴 월별 조회
    List<ScheduleList> findAllByMonth(@Param("hrIdx") Long hrIdx, @Param("year") String year, @Param("month") String month);

    // 한 건 (수정 팝업). 삭제된 것은 null
    Schedule findByIdx(Long idx);

    // 등록. 새로 생긴 idx 는 param.idx 에 채워진다
    int insert(Schedule param);

    // 수정. 담당자(hrIdx)의 것이고 잠금 처리되지 않은 것만
    int update(Schedule param);

    // 삭제: 행을 지우지 않고 discarded = 1 로 표시한다. 담당자(hrIdx)의 것이고 잠금 처리되지 않은 것만
    int delete(@Param("idx") Long idx, @Param("hrIdx") Long hrIdx, @Param("deletedBy") String deletedBy);
}
