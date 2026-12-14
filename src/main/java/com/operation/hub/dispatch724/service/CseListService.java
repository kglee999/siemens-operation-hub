package com.operation.hub.dispatch724.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.operation.hub.util.StringUtil;
import com.operation.hub.util.DateUtil;
import com.operation.hub.admin.model.HrType;
import com.operation.hub.dispatch724.mapper.CseListMapper;
import com.operation.hub.dispatch724.model.CseDispatch;
import com.operation.hub.dispatch724.model.CseDispatchType;
import com.operation.hub.dispatch724.model.CseListRow;
import com.operation.hub.enums.DispatchType;
import com.operation.hub.enums.ErrorCode;
import com.operation.hub.exception.BusinessException;
import lombok.RequiredArgsConstructor;

/**
 * 724 CSE List (CS Webtool 의 OpCseListService). 날짜는 운영일(08시 ~ 익일 08시) 기준 yyyyMMdd.
 * - 조회: 그 날짜의 배정표가 없으면 그 앞의 마지막 배정표를 보여 준다 (DB 에 넣지는 않는다). Responsible CSE 행은 그 날짜의 724 당직 관리 순번 1.
 * - 저장: 운영일 당일만. 화면의 행들로 그 날짜의 타입 / 엔지니어를 바꾼다 (목록에서 빠진 것만 지우고 나머지는 등록 또는 수정).
 * - 스케줄러(DispatchScheduler)가 오늘 배정표가 없으면 앞의 마지막 배정표를 오늘로 복사한다.
 */
@Service
@RequiredArgsConstructor
public class CseListService {

    // 스케줄러가 복사한 행의 등록자
    private static final String SYSTEM = "system";

    private final CseListMapper cseListMapper;

    // 날짜 정리 (yyyyMMdd, 숫자 외 글자는 지운다). 비었거나 여덟 자리가 아니면 오늘 (운영일). CS Webtool normalizeDate
    public static String normalizeDate(String date) {
        String digits = date == null ? "" : date.replaceAll("[^0-9]", "");
        return digits.length() == 8 ? digits : DateUtil.operationDay();
    }

    // 저장할 수 있는 날짜인지 (운영일 당일만. 과거 / 미래는 조회만)
    public static boolean isEditableDate(String date) {
        return normalizeDate(date).equals(DateUtil.operationDay());
    }

    // 그 날짜의 그리드 행. 배정표가 없으면 그 앞의 마지막 배정표 (조회만, DB 에 넣지 않는다)
    @Transactional(readOnly = true)
    public List<CseListRow> findRows(String date) {
        date = normalizeDate(date);
        List<CseDispatchType> typeList = cseListMapper.findTypeList(date);
        List<CseDispatch> dispatchList = cseListMapper.findAll(date);

        if (typeList.isEmpty() && dispatchList.isEmpty()) {
            String latest = cseListMapper.findLatestDate(date);

            if (latest != null) {
                typeList = cseListMapper.findTypeList(latest);
                dispatchList = cseListMapper.findAll(latest);
            }
        }

        List<CseListRow> rows = new ArrayList<>();
        for (CseDispatchType type : typeList) {
            DispatchType.TYPE dispatchType = DispatchType.TYPE.of(type.getDispatchType());
            CseListRow row = new CseListRow(type.getRegion(), type.getSubRegion(), type.getMainModality(), dispatchType == null ? "" : dispatchType.getName());

            // Responsible CSE 는 저장된 엔지니어가 아니라 조회 날짜의 724 당직 관리 순번 1
            if (dispatchType == DispatchType.TYPE.RESPONSIBLE) {
                row.setEngineers(findResponsibleNames(date, type.getRegion(), type.getMainModality()));
            } else {
                row.setEngineers(dispatchList.stream()
                        .filter(d -> d.getRegion().equals(type.getRegion())
                                && d.getSubRegion().equals(type.getSubRegion())
                                && d.getMainModality().equals(type.getMainModality()))
                        .map(CseDispatch::getKorName)
                        .filter(StringUtils::hasText)
                        .distinct()
                        .toList());
            }
            rows.add(row);
        }
        return rows;
    }

    // Rotation 으로 채울 이름: 724 Standby + Region / Sub Region / Modality 가 같은 Staff CSE (최대 8명, 한글명. 한글명이 없는 사람은 뺀다)
    @Transactional(readOnly = true)
    public List<String> findRotationNames(String regionText, String subRegionText, String modalityText) {
        HrType.REGION region = HrType.REGION.of(regionText);
        HrType.MODALITY modality = HrType.MODALITY.of(modalityText);
        if (region == null || modality == null || !modality.isMain(HrType.TEAM.CSE)) return List.of();

        String subRegion = "";
        if (StringUtils.hasText(subRegionText)) {
            HrType.SUB_REGION sub = HrType.SUB_REGION.of(subRegionText);
            if (sub == null) return List.of();
            subRegion = sub.getCode();
        }

        return cseListMapper.findRotationList(region.getCode(), subRegion, modality.getCode(), com.operation.hub.enums.HrType.ROLE.STAFF.getCode())
                .stream()
                .map(CseDispatch::getKorName)
                .filter(StringUtils::hasText)
                .distinct()
                .limit(CseListRow.MAX_ENGINEER)
                .toList();
    }

    // Responsible CSE 이름: 그 날짜의 724 당직 관리에 등록된 사람 중 당직 순번이 가장 앞인 1명 (없으면 빈 목록).
    // 이름은 지금의 siemens_hr_data 한글명이고, 한글명이 없는 사람은 건너뛴다 (CS Webtool findEngineerNames 의 첫 번째)
    @Transactional(readOnly = true)
    public List<String> findResponsibleNames(String date, String regionText, String modalityText) {
        HrType.REGION region = HrType.REGION.of(regionText);
        HrType.MODALITY modality = HrType.MODALITY.of(modalityText);
        if (region == null || modality == null) return List.of();

        return cseListMapper.findResponsibleList(normalizeDate(date), region.getCode(), modality.getCode())
                .stream()
                .map(CseDispatch::getKorName)
                .filter(StringUtils::hasText)
                .distinct()
                .limit(1)
                .toList();
    }

    // 저장 (운영일 당일만). 잘못된 값이 있으면 그 자리에서 BusinessException 을 던지고 아무것도 저장하지 않는다 (CS Webtool 은 IllegalArgumentException).
    // 행이 모두 빈 행이면 그 날짜의 배정표를 모두 지운다. 배정한 엔지니어들의 idx (siemens_hr_data.idx, 중복 없이 저장 순서) 를 돌려준다
    @Transactional
    public List<Long> save(String date, List<CseListRow> rows, String createdBy) {
        if (rows == null || rows.isEmpty()) throw new BusinessException(ErrorCode.CSE_LIST_INVALID, "저장할 데이터가 없습니다.");
        date = normalizeDate(date);

        // 당일(08시 ~ 익일 08시 기준)만 수정할 수 있다
        if (!isEditableDate(date)) throw new BusinessException(ErrorCode.CSE_LIST_NOT_EDITABLE_DATE);

        Map<String, String> dispatchCodes = DispatchType.TYPE.getMap();
        Map<String, CseDispatch> hrCache = new HashMap<>();
        Set<String> typeKeys = new HashSet<>();
        Set<String> savedKeys = new HashSet<>();
        List<CseDispatchType> typeList = new ArrayList<>();
        List<CseDispatch> dispatchList = new ArrayList<>();

        for (CseListRow row : rows) {
            String regionText = StringUtil.trim(row.getRegion());
            String modalityText = StringUtil.trim(row.getModality());

            // Region, Modality 가 모두 비어 있으면 건너뛴다 (그리드의 빈 행)
            if (!StringUtils.hasText(regionText) && !StringUtils.hasText(modalityText)) continue;

            HrType.REGION region = HrType.REGION.of(regionText);
            HrType.MODALITY modality = HrType.MODALITY.of(modalityText);
            String dispatchCode = dispatchCodes.get(StringUtil.trim(row.getDispatchType()));

            if (region == null) throw invalid("존재하지 않는 Region 입니다. (" + regionText + ")");
            if (modality == null || !modality.isMain(HrType.TEAM.CSE)) throw invalid("존재하지 않는 Modality 입니다. (" + modalityText + ")");
            if (dispatchCode == null) throw invalid("DISPATCH 값이 올바르지 않습니다. (" + row.getDispatchType() + ")");

            // Sub Region 이 없으면 빈 문자열
            String subRegionText = StringUtil.trim(row.getSubRegion());
            String subRegion = "";
            if (StringUtils.hasText(subRegionText)) {
                HrType.SUB_REGION sub = HrType.SUB_REGION.of(subRegionText);
                if (sub == null) throw invalid("존재하지 않는 Sub Region 입니다. (" + subRegionText + ")");
                subRegion = sub.getCode();
            }

            // 타입은 Region / Sub Region / Modality 마다 하나 (PK)
            String typeKey = region.getCode() + "_" + subRegion + "_" + modality.getCode();
            if (!typeKeys.add(typeKey)) {
                throw invalid("중복된 행이 있습니다. (" + regionText + " / " + (StringUtils.hasText(subRegionText) ? subRegionText : "-") + " / " + modalityText + ")");
            }
            typeList.add(new CseDispatchType(date, region.getCode(), subRegion, modality.getCode(), dispatchCode, createdBy));

            // 엔지니어: 빈 칸은 건너뛰고, 같은 행의 같은 사람은 한 번만 (PK)
            Set<String> names = new LinkedHashSet<>();
            for (String engineer : row.getEngineers()) {
                if (StringUtils.hasText(engineer)) names.add(engineer.trim());
            }

            Set<String> pernrSet = new LinkedHashSet<>();
            for (String name : names) {
                CseDispatch hr = hrCache.computeIfAbsent(name, this::findHr);
                if (!pernrSet.add(hr.getPernr())) continue;
                if (!savedKeys.add(typeKey + "_" + hr.getPernr())) continue;

                dispatchList.add(new CseDispatch(date, region.getCode(), subRegion, modality.getCode(),
                        hr.getPernr(), hr.getName(), hr.getKorName(), createdBy, hr.getHrIdx()));
            }
        }

        // 타입: 목록에서 빠진 것만 지우고 (목록이 비면 그 날짜 전체) 나머지는 등록 또는 수정
        cseListMapper.deleteTypeExcept(date, typeList);
        if (!typeList.isEmpty()) cseListMapper.insertType(date, typeList);

        // 엔지니어 (한 사람 = 한 행): 목록에서 빠진 사람만 지우고 나머지는 등록 또는 수정 (순번은 목록 순서)
        cseListMapper.deleteExcept(date, dispatchList);
        if (!dispatchList.isEmpty()) cseListMapper.insert(date, dispatchList);

        return dispatchList.stream().map(CseDispatch::getHrIdx).distinct().toList();
    }

    // 그 날짜의 배정표가 없으면 앞의 마지막 배정표(타입 + 엔지니어)를 그 날짜로 복사한다 (스케줄러).
    // 이미 있으면 아무것도 하지 않는다 (Dispatch 로 바뀐 순번을 지키기 위해). 복사했으면 true
    @Transactional
    public boolean copyLatest(String date) {
        if (cseListMapper.countTypeByDate(date) > 0) return false;

        String latest = cseListMapper.findLatestDate(date);
        if (latest == null) return false;

        cseListMapper.insertTypeCopy(latest, date);

        // 엔지니어는 마지막 날짜의 정렬 순번 순서대로 다시 0 부터 매겨 넣는다
        List<CseDispatch> latestList = cseListMapper.findAll(latest);
        if (!latestList.isEmpty()) {
            latestList.forEach(d -> d.setCreatedBy(SYSTEM));
            cseListMapper.insert(date, latestList);
        }
        return true;
    }

    // 이름(한글 / 영문) → 사용자. 없거나 동명이인이거나 사번이 없으면 오류
    private CseDispatch findHr(String name) {
        List<CseDispatch> list = cseListMapper.findHrListByName(name);

        if (list.isEmpty()) throw invalid("등록되지 않은 사용자입니다. (" + name + ")");
        if (list.size() > 1) throw invalid("동명이인이 존재합니다. (" + name + ")");

        CseDispatch hr = list.get(0);
        if (!StringUtils.hasText(hr.getPernr())) throw invalid("사번이 등록되지 않은 사용자입니다. (" + name + ")");
        return hr;
    }

    // 저장 내용 오류 (CSE_LIST_INVALID, data 는 안내 문구)
    private static BusinessException invalid(String text) {
        return new BusinessException(ErrorCode.CSE_LIST_INVALID, text);
    }
}
