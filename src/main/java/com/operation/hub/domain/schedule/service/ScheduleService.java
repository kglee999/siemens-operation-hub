package com.operation.hub.domain.schedule.service;

import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.domain.schedule.mapper.ScheduleMapper;
import com.operation.hub.enums.ErrorCode;
import com.operation.hub.enums.ScheduleType;
import com.operation.hub.enums.ScheduleType.WorkType;
import com.operation.hub.exception.BusinessException;
import com.operation.hub.model.Schedule;
import com.operation.hub.model.ScheduleList;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 스케쥴 관리 (siemens_schedule). My Schedule / Team Schedule 이 같이 쓴다.
 * 값 하나의 필수 여부 / 길이 / 허용 값은 Schedule 의 검증 애너테이션이 먼저 확인했고,
 * 여러 항목이 얽힌 것(기간 / 시간 / 팀별 Service / Service 별 항목)은 Schedule.validate() 가 확인한다.
 * 받지 않은 항목의 기본값은 Schedule.applyDefaults() 가 채운다.
 */
@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final ScheduleMapper scheduleMapper;

    // 스케쥴 월별 조회
    @Transactional(readOnly = true)
    public List<ScheduleList> findAllByMonth(String year, String month, LoginVO loginVO) {
        return scheduleMapper.findAllByMonth(loginVO.getIdx(), year, month);
    }

    // My Schedule 등록: 담당자 / 팀은 로그인 사용자
    @Transactional
    public void insertMy(Schedule param, LoginVO loginVO) {
        param.setIdx(null);
        param.setHrIdx(loginVO.getIdx());
        param.setAdminHrIdx(null);
        param.setTeam(loginVO.getTeam());
        param.setCreateType(ScheduleType.CreateType.MY_SCHEDULE.getCode());

        // 입력값 유효성 검증
        param.validate();

        // 입력값 WorkType, Service 값에 따라 미입력값 defalut 값 셋팅
        WorkType workType = WorkType.of(param.getWorkType());
        ScheduleType.ServiceItem serviceItem = ScheduleType.findService(param.getTeam(), param.getService());
        param.applyDefaults(workType, serviceItem);

        param.setCreatedBy(loginVO.getPernr());
        param.setUpdatedBy(loginVO.getPernr());

        int result = scheduleMapper.insert(param);
        if (result == 0) throw new BusinessException(ErrorCode.SERVER_DB_UPDATE_ERROR);
    }
}
