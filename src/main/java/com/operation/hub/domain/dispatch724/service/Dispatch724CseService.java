package com.operation.hub.domain.dispatch724.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.operation.hub.config.xss.XssEscaper;
import com.operation.hub.domain.dispatch724.mapper.CseListMapper;
import com.operation.hub.domain.dispatch724.mapper.Dispatch724CseMapper;
import com.operation.hub.enums.DispatchType;
import com.operation.hub.enums.ErrorCode;
import com.operation.hub.enums.HrType;
import com.operation.hub.enums.MainDbType;
import com.operation.hub.exception.BusinessException;
import com.operation.hub.model.CseDispatchType;
import com.operation.hub.model.DispatchEngineer;
import com.operation.hub.model.DispatchEquipment;
import com.operation.hub.model.DispatchHistory;
import com.operation.hub.model.DispatchSaveRequest;
import com.operation.hub.util.DateUtil;
import com.operation.hub.util.StringUtil;

import lombok.RequiredArgsConstructor;

/**
 * 724 CSE Dispatch (CS Webtool 의 OpCseDispatchService). 날짜는 운영일(08시 ~ 익일 08시) 기준 yyyyMMdd.
 * 1. 장비를 Functional Location / Serial No 로 찾는다.
 * 2. 장비의 CS Region / BL / Area 에 맞는 724 CSE List 의 Dispatch 방법(Rotation / Responsible CSE / 1st CSE)으로 연락할 사람을 정한다. 마지막은 첫 번째 사람의 Manager.
 * 3. 연락 결과를 이력(siemens_dispatch_history)으로 저장하고, Rotation 이면 "완료" 한 CSE 를 724 CSE List 의 마지막 순번으로 보낸다.
 */
@Service
@RequiredArgsConstructor
public class Dispatch724CseService {

    // siemens_dispatch_history.hospital_name / equipment_name 의 길이
    private static final int NAME_LENGTH = 100;

    private final Dispatch724CseMapper dispatch724CseMapper;
    private final CseListMapper cseListMapper;

    // 장비 조회: 준 조건과 모두 일치하는 장비. 장비 정보는 원래 글자로 저장되어 있어 검색어도 원래 글자로 비교한다
    @Transactional(readOnly = true)
    public List<DispatchEquipment> findEquipmentList(String funcLoc, String serialNo) {
        funcLoc = StringUtil.trim(XssEscaper.unescape(funcLoc));
        serialNo = StringUtil.trim(XssEscaper.unescape(serialNo));
        if (funcLoc.isEmpty() && serialNo.isEmpty()) throw invalid("Functional Location 또는 Serial No 를 입력하세요.");

        return dispatch724CseMapper.findEquipmentList(funcLoc, serialNo);
    }

    // 장비의 Dispatch 방법과 연락할 사람 (Available CSE List). 배정표에 맞는 행이 없으면 빈 목록
    @Transactional(readOnly = true)
    public DispatchEngineer.ListResponse findEngineerList(String equipmentNo) {
        DispatchEquipment equipment = findEquipment(equipmentNo);
        String today = DateUtil.operationDay();
        String scheduleDate = findScheduleDate(today);

        CseDispatchType type = findDispatchType(equipment, scheduleDate);
        DispatchType.TYPE dispatchType = type == null ? null : DispatchType.TYPE.of(type.getDispatchType());
        if (dispatchType == null) return new DispatchEngineer.ListResponse("", List.of());

        List<DispatchEngineer> list = new ArrayList<>(switch (dispatchType) {
            case ROTATION -> dispatch724CseMapper.findRotationList(scheduleDate, type);
            // 당직은 오늘 것만 본다 (앞 날짜로 대신하지 않는다)
            case RESPONSIBLE -> dispatch724CseMapper.findResponsibleList(today, type);
            case CSE -> dispatch724CseMapper.findCseList(equipmentNo);
        });

        addManager(list);
        setHours(list, today);
        return new DispatchEngineer.ListResponse(dispatchType.getName(), list);
    }

    // 어제 ~ 오늘 같은 Service (Noti) 로 등록된 이력이 있는지 (저장하기 전에 화면이 확인한다)
    @Transactional(readOnly = true)
    public boolean existsRecentNoti(String serviceNoti) {
        return StringUtils.hasText(serviceNoti) && !findRecentHistory(serviceNoti.trim()).isEmpty();
    }

    // 저장: 보낸 행을 순서대로 이력으로 등록하고 등록한 idx 를 돌려준다. 잘못된 행이 하나라도 있으면 아무것도 저장하지 않는다
    @Transactional
    public List<Long> save(DispatchSaveRequest param, String createdBy) {
        String today = DateUtil.operationDay();
        if (!today.equals(param.getDate())) throw invalid("Dispatch Date 는 당일(오전 8시 기준) 날짜만 처리할 수 있습니다. 화면을 새로고침한 뒤 다시 시도하세요.");

        DispatchEquipment equipment = findEquipment(param.getEquipmentNo());

        // 이력에 남길 날짜 / 장비 정보. 어제 ~ 오늘 같은 Noti 의 이력이 있으면 그 이력의 값과 순번에 이어서 등록한다
        DispatchHistory base = findRecentHistory(param.getServiceNoti()).stream().findFirst().orElseGet(() -> toHistory(today, equipment));
        int seq = base.getSeq();

        List<DispatchHistory> list = new ArrayList<>();
        for (DispatchSaveRequest.Row row : param.getList()) {
            DispatchHistory history = new DispatchHistory();
            history.setDate(base.getDate());
            history.setEquipmentNo(base.getEquipmentNo());
            history.setBl(base.getBl());
            history.setHospitalName(base.getHospitalName());
            history.setEquipmentName(base.getEquipmentName());
            history.setFuncLoc(base.getFuncLoc());
            history.setSerialNo(base.getSerialNo());
            history.setSeq(++seq);
            history.setPernr(row.getPernr().trim());
            history.setCseName(StringUtil.blankToNull(row.getKorName()));
            history.setWorkHour(String.valueOf(row.getWorkHour()));
            history.setExtraHour(String.valueOf(row.getExtraHour()));
            history.setServiceNoti(param.getServiceNoti());
            history.setDispatch(row.getDispatch());
            history.setReason(row.getReason());
            history.setRemark(row.getRemark());
            history.setCreatedBy(createdBy);
            validateRow(row);
            clearUnusedFields(history);
            list.add(history);
        }
        dispatch724CseMapper.insertHistory(list);
        moveCompletedToLast(equipment, param.getList(), today);

        return list.stream().map(DispatchHistory::getIdx).toList();
    }

    // 고른 Dispatch 에서 쓰지 않는 불가사유 / Remark 를 비운다 (이력 수정도 같은 규칙).
    // 불가사유: 불가 / Escalation 불가. Remark: 완료, 불가사유가 기타인 불가, Escalation 불가
    static void clearUnusedFields(DispatchHistory history) {
        String dispatch = history.getDispatch();
        boolean done = DispatchType.RESULT.DONE.getName().equals(dispatch);
        boolean impossible = DispatchType.RESULT.IMPOSSIBLE.getName().equals(dispatch);
        boolean escalationImpossible = DispatchType.MANAGER_RESULT.ESCALATION_IMPOSSIBLE.getName().equals(dispatch);

        String reason = impossible || escalationImpossible ? StringUtil.blankToNull(history.getReason()) : null;
        boolean remarkAllowed = done || escalationImpossible || (impossible && DispatchType.REASON.ETC.getName().equals(reason));
        history.setReason(reason);
        history.setRemark(remarkAllowed ? StringUtil.blankToNull(history.getRemark()) : null);
    }

    // Dispatch 값(Manager 행은 Escalation 완료 / 불가, 나머지는 완료 / 불가)과 불가사유 확인
    private static void validateRow(DispatchSaveRequest.Row row) {
        boolean valid = row.isManager() ? DispatchType.MANAGER_RESULT.isValid(row.getDispatch()) : DispatchType.RESULT.isValid(row.getDispatch());
        if (!valid) throw invalid(row.getKorName() + " : Dispatch 를 선택하세요.");

        if (StringUtils.hasText(row.getReason()) && !DispatchType.REASON.isValid(row.getReason())) {
            throw invalid(row.getKorName() + " : 불가사유가 올바르지 않습니다.");
        }
        if (DispatchType.RESULT.IMPOSSIBLE.getName().equals(row.getDispatch()) && !StringUtils.hasText(row.getReason())) {
            throw invalid(row.getKorName() + " : 불가사유를 선택하세요.");
        }
    }

    private DispatchEquipment findEquipment(String equipmentNo) {
        DispatchEquipment equipment = dispatch724CseMapper.findEquipmentByNo(equipmentNo);
        if (equipment == null) throw invalid("장비 정보를 찾을 수 없습니다.");
        return equipment;
    }

    // 새 Noti 의 이력에 남길 값: 오늘 날짜와 조회한 장비 (순번은 0 다음부터)
    private static DispatchHistory toHistory(String date, DispatchEquipment equipment) {
        DispatchHistory history = new DispatchHistory();
        history.setDate(date);
        history.setEquipmentNo(equipment.getEquipmentNo());
        history.setBl(StringUtil.blankToNull(equipment.getBl()));
        history.setHospitalName(StringUtil.cut(equipment.getHospitalName(), NAME_LENGTH));
        history.setEquipmentName(StringUtil.cut(equipment.getEquipmentName(), NAME_LENGTH));
        history.setFuncLoc(equipment.getFuncLoc());
        history.setSerialNo(equipment.getSerialNo());
        history.setSeq(0);
        return history;
    }

    // 어제 ~ 오늘(달력 날짜)의 같은 Noti 이력, 순번이 큰 것 먼저
    private List<DispatchHistory> findRecentHistory(String serviceNoti) {
        LocalDate now = LocalDate.now();
        return dispatch724CseMapper.findHistoryByNoti(serviceNoti, DateUtil.toYmd(now.minusDays(1)), DateUtil.toYmd(now));
    }

    // 배정표를 볼 날짜: 오늘 배정표가 없으면 그 앞의 마지막 날짜 (724 CSE List 화면과 같다)
    private String findScheduleDate(String today) {
        int count = cseListMapper.countTypeByDate(today);
        if (count > 0) return today;

        String latest = cseListMapper.findLatestDate(today);
        return latest == null ? today : latest;
    }

    // 장비에 맞는 Dispatch 방법. CS Region 과 Modality(장비 BL 을 바꾼 값)가 같은 행 중, 장비 Area 의 Sub Region 과 같은 행이 먼저이고 없으면 Sub Region 이 없는 행
    private CseDispatchType findDispatchType(DispatchEquipment equipment, String scheduleDate) {
        String region = StringUtil.trim(equipment.getCsRegion());
        HrType.MODALITY modality = MainDbType.BL_MODALITY_MAP.toMain(equipment.getBl());
        if (region.isEmpty() || modality == null) return null;

        MainDbType.AREA area = MainDbType.AREA.of(StringUtil.trim(equipment.getArea()));
        String subRegion = area != null && region.equals(area.getRegion()) ? area.getSub_region() : "";

        List<CseDispatchType> typeList = cseListMapper.findTypeList(scheduleDate).stream()
                .filter(t -> region.equals(t.getRegion()) && modality.getCode().equals(t.getMainModality()))
                .toList();
        return typeList.stream().filter(t -> !subRegion.isEmpty() && subRegion.equals(t.getSubRegion())).findFirst()
                .orElseGet(() -> typeList.stream().filter(t -> !StringUtils.hasText(t.getSubRegion())).findFirst().orElse(null));
    }

    // 목록 마지막에 첫 번째 사람의 Manager 를 넣는다. 이미 목록에 있는 사람이면 마지막으로 옮긴다
    private void addManager(List<DispatchEngineer> list) {
        if (list.isEmpty()) return;

        DispatchEngineer manager = dispatch724CseMapper.findManager(list.get(0).getPernr());
        if (manager == null) return;

        list.removeIf(e -> manager.getPernr().equals(e.getPernr()));
        list.add(manager);
    }

    // 오늘이 속한 주(토 ~ 금)의 근무시간 / 연장근무시간
    private void setHours(List<DispatchEngineer> list, String today) {
        if (list.isEmpty()) return;

        String[] week = DateUtil.weekPeriod(today);
        Map<String, DispatchEngineer> hours = dispatch724CseMapper
                .findHourList(list.stream().map(DispatchEngineer::getPernr).toList(), week[0], week[1]).stream()
                .collect(Collectors.toMap(DispatchEngineer::getPernr, Function.identity()));

        for (DispatchEngineer engineer : list) {
            DispatchEngineer hour = hours.get(engineer.getPernr());
            if (hour == null) continue;
            engineer.setWorkHour(hour.getWorkHour());
            engineer.setExtraHour(hour.getExtraHour());
        }
    }

    // Rotation 장비면 "완료" 한 CSE 를 화면 순서대로 배정표의 마지막 순번으로 보낸다 ("불가" 는 순번 그대로).
    // 오늘 배정표가 아직 없으면 앞의 마지막 배정표를 바꾼다 (스케줄러가 그 배정표를 오늘로 복사하므로 순번이 이어진다)
    private void moveCompletedToLast(DispatchEquipment equipment, List<DispatchSaveRequest.Row> rows, String today) {
        String scheduleDate = findScheduleDate(today);
        CseDispatchType type = findDispatchType(equipment, scheduleDate);
        if (type == null || DispatchType.TYPE.of(type.getDispatchType()) != DispatchType.TYPE.ROTATION) return;

        Set<String> pernrSet = rows.stream()
                .filter(row -> DispatchType.RESULT.DONE.getName().equals(row.getDispatch()))
                .map(row -> row.getPernr().trim())
                .collect(Collectors.toCollection(LinkedHashSet::new));
        pernrSet.forEach(pernr -> dispatch724CseMapper.updateSnToLast(scheduleDate, type, pernr));
    }

    // 저장 / 조회 내용 오류 (DISPATCH_INVALID, data 는 안내 문구)
    private static BusinessException invalid(String text) {
        return new BusinessException(ErrorCode.DISPATCH_INVALID, text);
    }
}
