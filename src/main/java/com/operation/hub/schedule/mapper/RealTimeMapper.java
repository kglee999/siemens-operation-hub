package com.operation.hub.schedule.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.operation.hub.schedule.model.RealTimeSchedule;
import com.operation.hub.schedule.model.RealTimeUser;
import com.operation.hub.schedule.model.search.RealTimeCondition;

@Mapper
public interface RealTimeMapper {

    // 화면의 줄이 되는 사람 (조직설정 조건). 한글 이름이 없는 사람은 뺀다
    List<RealTimeUser> findUserList(RealTimeCondition search);

    // 그 날에 걸치는 스케쥴 (등록 상태만, 조직설정 조건은 담당자 기준)
    List<RealTimeSchedule> findScheduleList(RealTimeCondition search);
}
