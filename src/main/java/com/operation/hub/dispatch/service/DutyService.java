package com.operation.hub.dispatch.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.operation.hub.admin.model.HrType;
import com.operation.hub.dispatch.mapper.DutyMapper;
import com.operation.hub.dispatch.model.Duty;
import com.operation.hub.dispatch.model.DutyCondition;
import com.operation.hub.dispatch.model.DutyRow;
import com.operation.hub.enums.ErrorCode;
import com.operation.hub.exception.BusinessException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DutyService {

    private static final DateTimeFormatter YMD = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final DutyMapper dutyMapper;

    // 한 날짜 / Region / Modality 의 순번표를 한 행으로. 저장된 값이 없으면 이름이 모두 빈 행 (CS Webtool 과 같이 선택한 날짜에 저장된 순번만 보여 준다)
    @Transactional(readOnly = true)
    public DutyRow findRow(DutyCondition search) {

        String dutyDate = StringUtils.hasText(search.getDutyDate()) ? search.getDutyDate() : LocalDate.now().format(YMD);
        String region = HrType.REGION.of(search.getRegion()).getCode();
        String modality = HrType.MODALITY.of(search.getModality()).getCode();

        List<Duty> dutyList = dutyMapper.findAll(dutyDate, region, modality);

        DutyRow row = new DutyRow(dutyDate, region, modality);
        int seq = 0;

        for (Duty duty : dutyList) {
            row.setEngineer(++seq, duty.getKorName());
        }
        return row;
    }

    // 순번표 저장 (그리드 / 엑셀 공통). createdBy: 등록자 사번
    // 순번표에 넣은 사람들의 idx (siemens_hr_data.idx, 중복 없이 넣은 순서) 를 돌려준다. 이름을 모두 비운 순번표만 저장하면 빈 목록
    @Transactional
    public List<Long> save(List<DutyRow> rows, String createdBy) {

        List<String> errors = new ArrayList<>();
        Map<String, Duty> hrCache = new HashMap<>();
        Set<String> rowKeys = new HashSet<>();
        List<DutyRow> targetRows = new ArrayList<>();
        List<List<Duty>> targetDuties = new ArrayList<>();

        for (DutyRow row : rows) {
            String dutyDate = trim(row.getDutyDate());
            String regionText = trim(row.getRegion());
            String modalityText = trim(row.getModality());

            // Region, Modality 가 모두 비어 있으면 건너뛴다 (그리드의 빈 행, 엑셀의 빈 줄)
            if (!StringUtils.hasText(regionText) && !StringUtils.hasText(modalityText)) continue;

            if (!StringUtils.hasText(dutyDate) || !StringUtils.hasText(regionText) || !StringUtils.hasText(modalityText)) {
                errors.add("필수값 ( 날짜, Region, Modality ) 값이 없습니다.");
                continue;
            }
            if (!isDate(dutyDate)) {
                errors.add("날짜형식이 잘못되었습니다. : " + dutyDate);
                continue;
            }

            HrType.REGION region = HrType.REGION.of(regionText);
            HrType.MODALITY modality = HrType.MODALITY.of(modalityText);

            if (region == null) {
                errors.add("Region 이 잘못되었습니다. : " + regionText);
                continue;
            }
            if (modality == null) {
                errors.add("Modality 가 잘못되었습니다. : " + modalityText);
                continue;
            }

            // 같은 날짜 / Region / Modality 가 두 번 나오면 어느 쪽을 저장할지 알 수 없다
            if (!rowKeys.add(dutyDate + "_" + region.getCode() + "_" + modality.getCode())) {
                errors.add("중복된 행이 있습니다. : " + dutyDate + " " + modality.getCode() + "-" + region.getCode());
                continue;
            }

            // 엔지니어: 빈 칸은 건너뛰고 순번을 앞에서부터 채운다
            List<Duty> duties = new ArrayList<>();
            Set<String> pernrSet = new HashSet<>();

            int seq = 0;
            for (String engineer : row.getEngineers()) {
                String name = trim(engineer);
                if (!StringUtils.hasText(name)) continue;

                Duty hr = findHr(name, hrCache, errors);
                if (hr == null) continue;

                if (!pernrSet.add(hr.getPernr())) {
                    errors.add("같은 순번표에 중복된 엔지니어가 있습니다. : " + name);
                    continue;
                }
                duties.add(new Duty(dutyDate, region.getCode(), modality.getCode(), ++seq, hr.getPernr(), hr.getName(), hr.getKorName(), createdBy, hr.getHrIdx()));
            }

            targetRows.add(new DutyRow(dutyDate, region.getCode(), modality.getCode()));
            targetDuties.add(duties);
        }

        if (errors.isEmpty() && targetRows.isEmpty()) errors.add("저장할 데이터가 없습니다.");
        if (!errors.isEmpty()) throw new BusinessException(ErrorCode.DUTY_INVALID, errors);

        // 날짜 / Region / Modality 단위로 바꾼다 (지운 뒤 넣는다). 이름이 모두 빈 행은 그 순번표를 비운다
        for (int i = 0; i < targetRows.size(); i++) {
            DutyRow row = targetRows.get(i);
            dutyMapper.deleteByDutyKey(row.getDutyDate(), row.getRegion(), row.getModality());

            List<Duty> duties = targetDuties.get(i);
            if (!duties.isEmpty()) dutyMapper.insert(duties);
        }
        return targetDuties.stream().flatMap(List::stream).map(Duty::getHrIdx).distinct().toList();
    }

    // 이름(한글 / 영문) → 사용자. 없거나 동명이인이면 오류를 담고 null. 같은 이름은 한 번만 찾는다
    private Duty findHr(String name, Map<String, Duty> cache, List<String> errors) {

        if (cache.containsKey(name)) return cache.get(name);

        List<Duty> list = dutyMapper.findHrListByName(name);
        Duty hr = null;

        if (list.isEmpty()) {
            errors.add("입력하신 성명 " + name + " 은/는 존재하지 않습니다.");
        } else if (list.stream().map(Duty::getPernr).distinct().count() > 1) {
            errors.add("입력하신 성명 " + name + " 은/는 동명이인이 있어 등록할 수 없습니다.");
        } else {
            hr = list.get(0);
        }

        cache.put(name, hr);
        return hr;
    }

    // yyyyMMdd 이고 실제 있는 날짜인지 (CS Webtool 은 숫자 8자리만 확인했다)
    private static boolean isDate(String value) {
        if (!value.matches("^\\d{8}$")) return false;

        try {
            return LocalDate.parse(value, YMD).format(YMD).equals(value);
        } catch (RuntimeException e) {
            return false;
        }
    }

    // 앞뒤 공백 (줄바꿈 없는 공백 포함) 제거
    private static String trim(String value) {
        return value == null ? "" : value.replaceAll("^[\\s\\u00A0]+|[\\s\\u00A0]+$", "");
    }
}
