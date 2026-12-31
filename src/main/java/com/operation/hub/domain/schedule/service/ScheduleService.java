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

    // 등록 팝업의 기본값. 스케쥴을 등록하지 않는 팀이면 오류
    public Schedule newMy(LoginVO loginVO) {
        if (ScheduleType.formTeam(loginVO.getTeam()) == null) throw new BusinessException(ErrorCode.SCHEDULE_TEAM_NOT_ALLOWED);

        Schedule schedule = new Schedule();
        schedule.setTeam(loginVO.getTeam());
        schedule.setWorkType(WorkType.SERVICE.getCode());
        return schedule;
    }

    // 수정할 My Schedule 한 건. 본인의 것이고 잠금 처리되지 않은 것만
    @Transactional(readOnly = true)
    public Schedule findMyByIdx(Long idx, LoginVO loginVO) {
        return findEditable(idx, loginVO);
    }

    // My Schedule 등록: 담당자 / 팀은 로그인 사용자
    @Transactional
    public void insertMy(Schedule param, LoginVO loginVO) {
        param.setIdx(null);
        param.setHrIdx(loginVO.getIdx());
        param.setAdminHrIdx(null);
        param.setTeam(loginVO.getTeam());
        param.setCreateType(ScheduleType.CreateType.MY_SCHEDULE.getCode());

        // 필드값 유효성 검사
        param.validate();

        // default 값 채움
        WorkType workType = WorkType.of(param.getWorkType());
        ScheduleType.ServiceItem serviceItem = ScheduleType.findService(param.getTeam(), param.getService());
        param.applyDefaults(workType, serviceItem);

        param.setCreatedBy(loginVO.getPernr());
        param.setUpdatedBy(loginVO.getPernr());

        int result = scheduleMapper.insert(param);
        if (result == 0) throw new BusinessException(ErrorCode.SERVER_DB_UPDATE_ERROR);
    }

    // My Schedule 수정: 담당자 / 팀 / 등록 타입은 등록할 때의 값 그대로
    @Transactional
    public void updateMy(Schedule param, LoginVO loginVO) {
        Schedule saved = findEditable(param.getIdx(), loginVO);
        param.setHrIdx(saved.getHrIdx());
        param.setTeam(saved.getTeam());

        // 필드값 유효성 검사
        param.validate();

        // default 값 채움
        WorkType workType = WorkType.of(param.getWorkType());
        ScheduleType.ServiceItem serviceItem = ScheduleType.findService(param.getTeam(), param.getService());
        param.applyDefaults(workType, serviceItem);

        param.setUpdatedBy(loginVO.getPernr());

        int result = scheduleMapper.update(param);
        if (result == 0) throw new BusinessException(ErrorCode.SERVER_DB_UPDATE_ERROR);
    }

    // My Schedule 삭제 (discarded = 1)
    @Transactional
    public void deleteMy(Long idx, LoginVO loginVO) {
        Schedule saved = findEditable(idx, loginVO);

        int result = scheduleMapper.delete(saved.getIdx(), saved.getHrIdx(), loginVO.getPernr());
        if (result == 0) throw new BusinessException(ErrorCode.SERVER_DB_UPDATE_ERROR);
    }

    // 로그인 사용자가 수정 / 삭제할 수 있는 스케쥴. 없거나 다른 사람의 것이면 DATA_NOT_FOUND
    private Schedule findEditable(Long idx, LoginVO loginVO) {
        Schedule schedule = scheduleMapper.findByIdx(idx);
        if (schedule == null || !schedule.getHrIdx().equals(loginVO.getIdx())) throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        if (schedule.isLocked()) throw new BusinessException(ErrorCode.SCHEDULE_LOCKED);
        if (ScheduleType.formTeam(schedule.getTeam()) == null) throw new BusinessException(ErrorCode.SCHEDULE_TEAM_NOT_ALLOWED);
        return schedule;
    }
}
