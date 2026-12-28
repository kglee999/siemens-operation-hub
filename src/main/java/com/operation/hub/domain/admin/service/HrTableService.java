package com.operation.hub.domain.admin.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.operation.hub.util.StringUtil;
import com.operation.hub.domain.admin.mapper.HrTableMapper;
import com.operation.hub.model.HrData;
import com.operation.hub.model.search.HrTableCondition;
import com.operation.hub.model.excel.HrTableExcelDownload;
import com.operation.hub.enums.HrType;
import com.operation.hub.enums.ErrorCode;
import com.operation.hub.exception.BusinessException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HrTableService {

    private final HrTableMapper hrTableMapper;

    // 검색 조건에 맞는 전체 건수
    @Transactional(readOnly = true)
    public int countAll(HrTableCondition search) {
        return hrTableMapper.countAll(search);
    }

    // 목록 한 페이지
    @Transactional(readOnly = true)
    public List<HrData> findAll(HrTableCondition search) {
        return hrTableMapper.findAll(search);
    }

    // 엑셀로 내려받을 목록 (검색 조건에 맞는 전체)
    @Transactional(readOnly = true)
    public List<HrTableExcelDownload> findExcelList(HrTableCondition search) {
        return hrTableMapper.findExcelList(search);
    }

    // 한 건. 없으면 DATA_NOT_FOUND
    @Transactional(readOnly = true)
    public HrData findByIdx(Long idx) {
        HrData hrData = hrTableMapper.findByIdx(idx);

        if (hrData == null) throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        return hrData;
    }

    // 매니저로 고를 수 있는 사용자
    @Transactional(readOnly = true)
    public List<HrData> findManagerList() {
        return hrTableMapper.findManagerList();
    }

    // 등록. userId: 등록자
    @Transactional
    public void insert(HrData param, String userId) {
        param.setIdx(null);
        save(param, userId, false);
    }

    // 수정. userId: 수정자
    @Transactional
    public void update(HrData param, String userId) {
        save(param, userId, true);
    }

    // 등록 / 수정의 공통 처리
    private void save(HrData param, String userId, boolean modify) {

        // 수정에서는 Company, Team 을 바꾸지 않으므로 저장된 Team 기준으로 확인한다
        HrType.TEAM team = HrType.TEAM.of(modify ? findByIdx(param.getIdx()).getTeam() : param.getTeam());
        prepare(param, team, modify);

        int check = hrTableMapper.countByPernr(param.getPernr(), param.getIdx());

        if (check > 0) {
            throw new BusinessException(ErrorCode.HR_PERNR_ALREADY_EXISTS);
        }

        param.setCreatedBy(userId);
        param.setUpdatedBy(userId);
        int count = modify ? hrTableMapper.update(param) : hrTableMapper.insert(param);
        if (count == 0) throw new BusinessException(ErrorCode.SERVER_DB_UPDATE_ERROR);
    }

    @Transactional
    public void delete(Long idx, String userId) {
        if (idx == null) throw new BusinessException(ErrorCode.DATA_NOT_FOUND);

        int result = hrTableMapper.delete(idx, userId);
        if (result == 0) throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
    }

    // 입력 값을 정리하고, 등록 / 수정에 따라 다르거나 여러 항목이 얽힌 것을 확인한다.
    // 값 하나의 필수 여부 / 길이 / 허용 값(Team, Region, Modality ...)과 등록 / 수정에만 필수인 항목은
    // HrData 의 검증 애너테이션이 먼저 확인했다 (컨트롤러의 @Validated(OnCreate.class) / @Validated(OnUpdate.class)).
    private void prepare(HrData p, HrType.TEAM team, boolean modify) {
        p.setPernr(p.getPernr().trim());
        p.setGid(StringUtil.blankToNull(p.getGid()));
        p.setName(StringUtil.blankToNull(p.getName()));
        p.setMobile(StringUtil.blankToNull(p.getMobile()));
        p.setEmail(StringUtil.blankToNull(p.getEmail()));
        p.setAccessLevel(StringUtil.blankToNull(p.getAccessLevel()));
        p.setStandbyOffStartDt(StringUtil.blankToNull(p.getStandbyOffStartDt()));
        p.setStandbyOffEndDt(StringUtil.blankToNull(p.getStandbyOffEndDt()));
        if (p.getStandbyYn() == null) p.setStandbyYn(1);
        if (p.getStatus() == null) p.setStatus(1);

        // 고르는 값은 enum 의 code 로 저장한다 (XSS 필터를 거친 D&amp;A → D&A)
        HrType.REGION region = HrType.REGION.of(p.getRegion());
        p.setRegion(region == null ? null : region.getCode());
        // Sub Region 은 그 Region 에 속한 값만 저장한다 (지금은 RE 의 대구 / 부산). 아니면 비운다
        HrType.SUB_REGION subRegion = HrType.SUB_REGION.of(p.getSubRegion());
        p.setSubRegion(subRegion != null && subRegion.getRegion() == region ? subRegion.getCode() : null);

        HrType.MODALITY mainModality = HrType.MODALITY.of(p.getMainModality());
        p.setMainModality(mainModality == null ? null : mainModality.getCode());
        // Sub Modality 는 Team 이 CSE 일 때만 저장한다
        HrType.MODALITY subModality = team == HrType.TEAM.CSE ? HrType.MODALITY.of(p.getSubModality()) : null;
        p.setSubModality(subModality == null ? null : subModality.getCode());

        // 수정할 때만: 본인을 Manager 로 지정할 수 없다
        if (modify && p.getIdx().equals(p.getManager())) throw new BusinessException(ErrorCode.HR_MANAGER_SELF);

        // 724 Off 설정 기간 (yyyyMMdd): 둘 다 있거나 둘 다 없어야 하고, 시작일이 종료일보다 늦을 수 없다
        String start = p.getStandbyOffStartDt();
        String end = p.getStandbyOffEndDt();
        if ((start == null) != (end == null)) throw new BusinessException(ErrorCode.HR_STANDBY_OFF_PERIOD_REQUIRED);
        if (start != null && start.compareTo(end) > 0) throw new BusinessException(ErrorCode.HR_STANDBY_OFF_PERIOD_INVALID);
    }
}
