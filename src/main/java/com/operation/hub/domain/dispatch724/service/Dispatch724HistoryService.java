package com.operation.hub.domain.dispatch724.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.operation.hub.config.xss.XssEscaper;
import com.operation.hub.domain.dispatch724.mapper.Dispatch724HistoryMapper;
import com.operation.hub.enums.DispatchType;
import com.operation.hub.enums.ErrorCode;
import com.operation.hub.exception.BusinessException;
import com.operation.hub.model.DispatchHistory;
import com.operation.hub.model.excel.DispatchHistoryExcelDownload;
import com.operation.hub.model.search.DispatchHistoryCondition;
import com.operation.hub.util.DateUtil;
import com.operation.hub.util.StringUtil;

import lombok.RequiredArgsConstructor;

/**
 * 724 CSE Dispatch History (CS Webtool 의 OpCseDispatchHistoryService): 이력 목록 / 엑셀 / 한 행 수정.
 */
@Service
@RequiredArgsConstructor
public class Dispatch724HistoryService {

    private final Dispatch724HistoryMapper dispatch724HistoryMapper;

    @Transactional(readOnly = true)
    public int countAll(DispatchHistoryCondition search) {
        return dispatch724HistoryMapper.countAll(normalize(search));
    }

    // 목록의 값은 화면의 입력 칸에 들어가 다시 저장되므로 원래 글자로 돌려준다 (이스케이프된 채로 저장하면 저장할 때마다 겹쳐 바뀐다)
    @Transactional(readOnly = true)
    public List<DispatchHistory> findAll(DispatchHistoryCondition search) {
        return XssEscaper.unescapeAll(dispatch724HistoryMapper.findAll(normalize(search)));
    }

    @Transactional(readOnly = true)
    public List<DispatchHistoryExcelDownload> findExcelList(DispatchHistoryCondition search) {
        return dispatch724HistoryMapper.findExcelList(normalize(search));
    }

    // 한 행 수정. Service (Noti) 를 바꾸면 앞뒤 하루 안의 같은 Noti / 같은 장비 이력도 함께 바꾼다
    @Transactional
    public void update(DispatchHistory param, String updatedBy) {
        DispatchHistory before = dispatch724HistoryMapper.findByIdx(param.getIdx());
        if (before == null) throw new BusinessException(ErrorCode.DATA_NOT_FOUND);

        // Manager 의 이력(Escalation)은 Escalation 값도, 나머지는 완료 / 불가만
        boolean escalation = DispatchType.MANAGER_RESULT.isValid(before.getDispatch());
        if (!DispatchType.RESULT.isValid(param.getDispatch()) && !(escalation && DispatchType.MANAGER_RESULT.isValid(param.getDispatch()))) {
            throw new BusinessException(ErrorCode.DISPATCH_INVALID, "Dispatch 를 선택하세요.");
        }
        // 지금 목록에 없는 예전 불가사유는 그대로 둘 수 있다
        if (StringUtils.hasText(param.getReason()) && !DispatchType.REASON.isValid(param.getReason()) && !param.getReason().equals(before.getReason())) {
            throw new BusinessException(ErrorCode.DISPATCH_INVALID, "불가사유가 올바르지 않습니다.");
        }

        param.setPernr(StringUtil.blankToNull(param.getPernr()));
        param.setCseName(StringUtil.blankToNull(param.getCseName()));
        param.setServiceNoti(StringUtil.blankToNull(param.getServiceNoti()));
        param.setUpdatedBy(updatedBy);
        Dispatch724CseService.clearUnusedFields(param);

        if (dispatch724HistoryMapper.update(param) < 1) throw new BusinessException(ErrorCode.DATA_NOT_FOUND);

        if (StringUtils.hasText(before.getServiceNoti()) && !Objects.equals(before.getServiceNoti(), param.getServiceNoti()) && DateUtil.isDate(before.getDate())) {
            LocalDate date = DateUtil.toDate(before.getDate());
            dispatch724HistoryMapper.updateNotiByNoti(before, param.getServiceNoti(), DateUtil.toYmd(date.minusDays(1)), DateUtil.toYmd(date.plusDays(1)), updatedBy);
        }
    }

    // 검색 조건 정리: 기간은 yyyyMMdd (비었거나 날짜가 아니면 이번 달 1일 / 말일), 장비 검색어는 저장된 것과 같은 원래 글자로
    private static DispatchHistoryCondition normalize(DispatchHistoryCondition search) {
        LocalDate today = LocalDate.now();
        search.setFirstDate(toYmd(search.getFirstDate(), today.withDayOfMonth(1)));
        search.setLastDate(toYmd(search.getLastDate(), today.withDayOfMonth(today.lengthOfMonth())));
        search.setFuncLoc(XssEscaper.unescape(search.getFuncLoc()));
        search.setSerialNo(XssEscaper.unescape(search.getSerialNo()));
        return search;
    }

    private static String toYmd(String value, LocalDate defaultDate) {
        String digits = value == null ? "" : value.replaceAll("[^0-9]", "");
        return DateUtil.isDate(digits) ? digits : DateUtil.toYmd(defaultDate);
    }
}
