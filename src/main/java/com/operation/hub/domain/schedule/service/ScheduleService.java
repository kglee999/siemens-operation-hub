package com.operation.hub.domain.schedule.service;

import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.domain.schedule.mapper.ScheduleMapper;
import com.operation.hub.model.ScheduleListVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 스케쥴 관리 (siemens_schedule). My Schedule / Team Schedule 이 같이 쓴다.
 * 값 하나의 필수 여부 / 길이 / 허용 값은 Schedule 의 검증 애너테이션이 먼저 확인했고,
 * 여기서는 기간 / 시간 / 팀별 Service / 소유자 / 잠금을 확인한다.
 */
@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final ScheduleMapper scheduleMapper;

    // 스케쥴 월별 조회
    @Transactional(readOnly = true)
    public List<ScheduleListVO> findAllByMonth(String year, String month, LoginVO loginVO) {
        return scheduleMapper.findAllByMonth(loginVO.getIdx(), year, month);
    }

/*
    private final ScheduleMapper scheduleMapper;

    // 로그인 사용자 본인의 스케쥴 한 건. 없거나 다른 사람의 것이면 DATA_NOT_FOUND
    @Transactional(readOnly = true)
    public Schedule findMyByIdx(Long idx, LoginVO loginVO) {
        if (idx == null) throw new BusinessException(ErrorCode.DATA_NOT_FOUND);

        Schedule schedule = scheduleMapper.findByIdx(idx);
        if (schedule == null || !loginVO.getIdx().equals(schedule.getHrIdx())) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }
        return schedule;
    }

    // My Schedule 등록: 담당자 / 팀은 로그인 사용자
    @Transactional
    public void insertMy(Schedule param, LoginVO loginVO) {
        param.setIdx(null);
        param.setHrIdx(loginVO.getIdx());
        param.setAdminHrIdx(null);
        param.setTeam(loginVO.getTeam());
        param.setCreateType(ScheduleType.CreateType.MY_SCHEDULE.getCode());
        prepare(param, param.getTeam());

        param.setCreatedBy(loginVO.getPernr());
        param.setUpdatedBy(loginVO.getPernr());
        int result = scheduleMapper.insert(param);
        if (result == 0) throw new BusinessException(ErrorCode.SERVER_DB_UPDATE_ERROR);
    }

    // My Schedule 수정: 본인의 것이고 잠금 처리되지 않은 것만
    @Transactional
    public void updateMy(Schedule param, LoginVO loginVO) {
        Schedule saved = findMyByIdx(param.getIdx(), loginVO);

        if (saved.isLocked()) throw new BusinessException(ErrorCode.SCHEDULE_LOCKED);
        prepare(param, saved.getTeam());

        param.setUpdatedBy(loginVO.getPernr());
        int result = scheduleMapper.update(param);
        if (result == 0) throw new BusinessException(ErrorCode.SCHEDULE_LOCKED);
    }

    // 입력 값을 정리하고, 여러 항목이 얽힌 것을 확인한다. team: 담당자의 팀 (Service 확인용)
    private void prepare(Schedule p, String team) {

        // 기간: One Day 는 종료일 = 시작일, Long-term 은 종료일 필수이고 시작일보다 빠를 수 없다
        if (p.getDateType() == 0) {
            p.setEndDate(p.getStartDate());
        } else if (StringUtil.blankToNull(p.getEndDate()) == null) {
            throw new BusinessException(ErrorCode.SCHEDULE_END_DATE_REQUIRED);
        }
        if (!DateUtil.isDate(p.getStartDate()) || !DateUtil.isDate(p.getEndDate())) {
            throw new BusinessException(ErrorCode.SCHEDULE_DATE_INVALID);
        }
        if (p.getStartDate().compareTo(p.getEndDate()) > 0) throw new BusinessException(ErrorCode.SCHEDULE_PERIOD_INVALID);

        // 시간 (HHmm): 빈 값은 null, 있으면 실제 시각이어야 한다. One Day 는 종료시간이 시작시간보다 빠를 수 없다
        p.setStartTime(time(p.getStartTime()));
        p.setEndTime(time(p.getEndTime()));
        p.setTravelTo(time(p.getTravelTo()));
        p.setArrivalTo(time(p.getArrivalTo()));
        if (p.getDateType() == 0 && p.getStartTime() != null && p.getEndTime() != null
                && p.getStartTime().compareTo(p.getEndTime()) > 0) {
            throw new BusinessException(ErrorCode.SCHEDULE_TIME_PERIOD_INVALID);
        }

        // Service 는 담당자 팀의 서비스만 (CSE: C01~, APP: A01~)
        if (!ScheduleType.isServiceOf(team, p.getService())) throw new BusinessException(ErrorCode.SCHEDULE_SERVICE_INVALID);

        // 선택하지 않은 구분 값은 0 (미선택)
        if (p.getStandBy() == null) p.setStandBy(0);
        if (p.getCallAvailable() == null) p.setCallAvailable(0);
        if (p.getCsSalesApprovalYn() == null) p.setCsSalesApprovalYn(0);
        if (p.getNotiRelease() == null) p.setNotiRelease(0);
        if (p.getNotiCheckType() == null) p.setNotiCheckType(0);

        // equipment_name 은 NOT NULL 이라 장비가 없는 스케쥴(Leave 등)은 빈 문자열로 저장한다
        if (p.getEquipmentName() == null) p.setEquipmentName("");
        p.setSearchType(StringUtil.blankToNull(p.getSearchType()));
        p.setSearchKey(StringUtil.blankToNull(p.getSearchKey()));
        p.setEquipmentNo(StringUtil.blankToNull(p.getEquipmentNo()));
        p.setNotiNo(StringUtil.blankToNull(p.getNotiNo()));
        p.setNotiCreationDate(StringUtil.blankToNull(p.getNotiCreationDate()));
    }

    private static String time(String value) {
        String v = StringUtil.blankToNull(value);
        if (v != null && !DateUtil.isTime(v)) throw new BusinessException(ErrorCode.SCHEDULE_TIME_INVALID);
        return v;
    }*/
}
