package com.operation.hub.admin.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.operation.hub.admin.mapper.PmtsMapper;
import com.operation.hub.admin.model.Pmts;
import com.operation.hub.admin.model.search.PmtsCondition;
import com.operation.hub.admin.model.PmtsData;
import com.operation.hub.admin.model.PmtsType;
import com.operation.hub.admin.model.excel.PmtsExcelUpload;
import com.operation.hub.enums.ErrorCode;
import com.operation.hub.exception.BusinessException;
import lombok.RequiredArgsConstructor;

/**
 * PM/TS 그룹 관리 (CS Webtool 의 AdmPmTsService + AdmPmTsController 의 저장 처리).
 * 그리드 저장과 엑셀 업로드 모두 사람마다 그 연도의 값을 지우고 값이 있는 달만 다시 넣는다.
 */
@Service
@RequiredArgsConstructor
public class PmtsService {

    private final PmtsMapper pmtsMapper;

    // 목록 (대상 CSE 전체)
    @Transactional(readOnly = true)
    public List<PmtsData> findAll(PmtsCondition search) {
        return pmtsMapper.findAll(search);
    }

    // 그리드 저장. 월 값(빈 값, PM, TS)은 컨트롤러의 @Validated 가 먼저 확인했다. userId: 등록자
    // 저장한 사람들의 idx (siemens_hr_data.idx) 를 돌려준다
    @Transactional
    public List<Long> save(String year, List<PmtsData> list, String userId) {
        List<Long> idxList = list.stream().map(PmtsData::getHrIdx).filter(Objects::nonNull).distinct().toList();

        if (idxList.isEmpty()) throw new BusinessException(ErrorCode.DATA_NOT_FOUND);

        // 사번 / CSE 정보는 화면이 보낸 값이 아니라 저장된 사용자 정보로 정한다
        List<PmtsData> pmtsList = pmtsMapper.findHrListByIdx(idxList);
        Map<Long, PmtsData> pmtsMap = pmtsList.stream().collect(Collectors.toMap(PmtsData::getHrIdx, Function.identity()));

        // hr_data 와 입력된 값이 일치하는지 확인: 화면을 띄운 사이 삭제(discarded = 1)되었거나 CSE 팀이 아니게 된 사람이 있으면
        // 아무것도 저장하지 않는다 (다시 조회하면 그 사람이 목록에서 빠진다)
        if (pmtsMap.size() != idxList.size()) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "삭제되었거나 대상(CSE)이 아닌 사용자가 있습니다. 다시 조회한 뒤 저장하세요.");
        }

        List<Pmts> rows = new ArrayList<>();
        for (PmtsData data : list) {
            if (data.getHrIdx() == null) continue;

            List<Pmts> array = toRows(year, pmtsMap.get(data.getHrIdx()), data, userId);
            rows.addAll(array);
        }
        replace(year, idxList, rows);
        return idxList;
    }

    // 엑셀 업로드. 이름(한글)으로 대상 CSE 를 찾는다. 하나라도 잘못된 행이 있으면 아무것도 저장하지 않고
    // 모든 오류를 목록으로 돌려준다 (HTTP 400, data: ["...", "..."]). 저장한 사람들의 idx (siemens_hr_data.idx) 를 돌려준다
    @Transactional
    public List<Long> excelUpload(List<PmtsExcelUpload> list, String userId) {
        if (list.isEmpty()) throw new BusinessException(ErrorCode.PMTS_EXCEL_UPLOAD_INVALID, List.of("엑셀에 저장할 내용이 없습니다."));

        List<String> errors = new ArrayList<>();
        // 연도별로 모아 연도마다 지우고 넣는다
        Map<String, List<Long>> idxByYear = new LinkedHashMap<>();
        List<Pmts> rows = new ArrayList<>();

        for (PmtsExcelUpload upload : list) {
            String name = upload.getKorName();
            if (!StringUtils.hasText(name)) {
                errors.add("이름이 비어 있는 행이 있습니다.");
                continue;
            }
            if (upload.getYear() == null || !upload.getYear().matches("^\\d{4}$")) {
                errors.add(name + " 의 연도가 올바르지 않습니다.");
                continue;
            }

            PmtsData data = upload.toData();
            List<String> badMonths = new ArrayList<>();
            for (int m = 1; m <= 12; m++) {
                if (StringUtils.hasText(data.month(m)) && PmtsType.of(data.month(m)) == null) badMonths.add(m + "월");
            }
            if (!badMonths.isEmpty()) {
                errors.add(name + " 의 " + String.join(", ", badMonths) + ": PM, TS 둘중 하나의 값만 입력이 가능합니다.");
                continue;
            }

            List<PmtsData> hrList = pmtsMapper.findHrListByKorName(name);
            if (hrList.isEmpty()) {
                errors.add("입력하신 성명 " + name + " 은/는 존재하지 않습니다.");
                continue;
            }
            if (hrList.size() > 1) {
                errors.add("입력하신 성명 " + name + " 은/는 같은 이름이 여러 명입니다.");
                continue;
            }

            PmtsData hr = hrList.get(0);
            List<Long> idxList = idxByYear.computeIfAbsent(upload.getYear(), y -> new ArrayList<>());
            if (idxList.contains(hr.getHrIdx())) {
                errors.add(upload.getYear() + "년 " + name + " 이/가 두 번 이상 있습니다.");
                continue;
            }
            idxList.add(hr.getHrIdx());

            List<Pmts> array = toRows(upload.getYear(), hr, data, userId);
            rows.addAll(array);
        }

        if (!errors.isEmpty()) throw new BusinessException(ErrorCode.PMTS_EXCEL_UPLOAD_INVALID, errors);

        idxByYear.forEach((year, idxList) -> replace(year, idxList, rows.stream().filter(r -> r.getYear().equals(year)).toList()));
        return idxByYear.values().stream().flatMap(List::stream).distinct().toList();
    }

    // 한 사람의 값이 있는 달만 siemens_pmts 행으로 (월 값은 PM / TS 로 맞춘다)
    private static List<Pmts> toRows(String year, PmtsData hr, PmtsData data, String userId) {
        List<Pmts> rows = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            PmtsType type = PmtsType.of(data.month(m));
            if (type != null) rows.add(new Pmts(year, String.format("%02d", m), hr.getHrIdx(), hr.getCse(), type.getCode(), userId));
        }
        return rows;
    }

    // 사람들의 그 연도 값을 지우고 새 값을 넣는다 (CS Webtool 과 같이 지운 뒤 넣는다)
    private void replace(String year, List<Long> idxList, List<Pmts> rows) {
        for (Long hrIdx : idxList) {
            pmtsMapper.deleteByHrIdx(year, hrIdx);
        }
        if (!CollectionUtils.isEmpty(rows)) pmtsMapper.insert(rows);
    }
}
