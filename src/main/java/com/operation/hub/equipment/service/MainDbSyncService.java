package com.operation.hub.equipment.service;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.operation.hub.enums.JobType;
import com.operation.hub.equipment.mapper.MainDbMapper;
import com.operation.hub.equipment.model.MainDb;
import com.operation.hub.equipment.model.MainDbChangeLog;

import lombok.RequiredArgsConstructor;

/**
 * Snowflake 수신 장비 정보(SOURCE)를 확정 장비 정보(CFRM)에 반영 (CS Webtool 의 OpMainDbSyncService).
 * 1. SOURCE 와 CFRM 을 equipment_no 기준으로 비교해 추가 / 수정 / 삭제를 구한다.
 * 2. 삭제 : siemens_main_db_cfrm_del 에 저장 후 CFRM 에서 삭제
 * 3. 추가 : CFRM 에 등록
 * 4. 수정 : CFRM 을 수정하고 컬럼 단위 변경 이력을 siemens_main_db_change_log 에 저장
 * 모두 하나의 트랜잭션이며, 실패하면 전체 롤백된다.
 */
@Service
@RequiredArgsConstructor
public class MainDbSyncService {

    // 수정 체크 / 변경 이력 / 수정 반영 대상 컬럼 (equipment_no 는 키이므로 제외). 컬럼을 바꾸면 MainDbMapper.xml 의 updateCfrm 도 함께 수정한다.
    static final List<String> COLUMNS = List.of(
            "equipment_name", "serial_no", "material_no", "country", "cse1", "cse1_no", "cse2", "cse2_no", "end_user_no",
            "active", "service_by", "area", "func_loc", "bl", "bl_sub", "cs_region", "contract_status");
    // 변경 이력 변경 경로
    private static final String CHANGE_SOURCE = JobType.SNOW_FLAKE.getCode();
    // 비교 대상 필드 (COLUMNS 의 DB 컬럼명 → MainDb 의 camelCase 필드)
    private static final List<Field> COMPARE_FIELDS = new ArrayList<>();

    // 비교 필드를 미리 셋팅
    static {
        try {
            for (String column : COLUMNS) {
                Field f = MainDb.class.getDeclaredField(toFieldName(column));
                f.setAccessible(true);
                COMPARE_FIELDS.add(f);
            }
        } catch (NoSuchFieldException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private final MainDbMapper mainDbMapper;

    // SOURCE → CFRM 반영. by: 등록 / 수정 / 삭제자. 처리 건수 요약을 돌려준다
    @Transactional
    public String sync(String by) {
        // 원천 데이터
        List<MainDb> sourceList = mainDbMapper.findSourceList();

        // 수신 데이터가 비어 있으면 CFRM 전체가 삭제되므로 중단 (수신 도중 / 수신 오류 보호)
        if (CollectionUtils.isEmpty(sourceList)) throw new IllegalStateException("SOURCE is empty");

        Map<String, MainDb> sourceMap = sourceList.stream().collect(Collectors.toMap(MainDb::getEquipmentNo, Function.identity()));

        // 장비 데이터
        List<MainDb> cfrmList = mainDbMapper.findCfrmList();
        Map<String, MainDb> cfrmMap = cfrmList.stream().collect(Collectors.toMap(MainDb::getEquipmentNo, Function.identity()));

        // 신규 장비 등록 (등록자는 CS Webtool 과 같이 SOURCE 의 created_by 그대로)
        List<MainDb> newList = sourceList.stream().filter(v -> !cfrmMap.containsKey(v.getEquipmentNo())).toList();
        int inserted = insertCfrm(newList);

        // 삭제 장비 삭제
        List<String> delList = cfrmList.stream().map(MainDb::getEquipmentNo).filter(no -> !sourceMap.containsKey(no)).toList();
        int deleted = deleteCfrm(delList, by);

        // 변경 장비 체크 : SOURCE 와 CFRM 에 모두 있는 장비만 비교 (이전 값 = CFRM, 변경 값 = SOURCE)
        List<MainDb> updateList = new ArrayList<>();
        List<MainDbChangeLog> logList = new ArrayList<>();

        for (MainDb source : sourceList) {
            MainDb cfrm = cfrmMap.get(source.getEquipmentNo());
            if (cfrm == null) continue;

            boolean changed = false;

            for (int i = 0; i < COLUMNS.size(); i++) {
                Field f = COMPARE_FIELDS.get(i);
                String oldValue = value(f, cfrm);
                String newValue = value(f, source);

                if (!same(oldValue, newValue)) {
                    changed = true;
                    logList.add(new MainDbChangeLog(source.getEquipmentNo(), COLUMNS.get(i), oldValue, newValue, CHANGE_SOURCE, by));
                }
            }
            if (changed) {
                source.setUpdatedBy(by);
                updateList.add(source);
            }
        }

        // 수정 이력 저장 (CFRM 을 수정하기 전의 값이 담겨 있다)
        for (int from = 0; from < logList.size(); from += MainDbService.CHUNK) {
            mainDbMapper.insertChangeLog(logList.subList(from, Math.min(from + MainDbService.CHUNK, logList.size())));
        }

        // 수정 처리 (SOURCE 값으로 CFRM 갱신)
        int updated = 0;
        for (MainDb row : updateList) {
            updated += mainDbMapper.updateCfrm(row);
        }

        return "SOURCE: " + sourceList.size() + "건, CFRM: " + cfrmList.size() + "건 → 추가: " + inserted
                + "건, 수정: " + updated + "건(변경 컬럼 " + logList.size() + "개), 삭제: " + deleted + "건";
    }

    // CFRM 등록 (CHUNK 건씩)
    private int insertCfrm(List<MainDb> list) {
        int n = 0;
        for (int from = 0; from < list.size(); from += MainDbService.CHUNK) {
            n += mainDbMapper.insertCfrm(list.subList(from, Math.min(from + MainDbService.CHUNK, list.size())));
        }
        return n;
    }

    // CFRM_DEL 에 옮겨 적은 뒤 CFRM 에서 삭제 (CHUNK 건씩)
    private int deleteCfrm(List<String> delList, String by) {
        int n = 0;
        for (int from = 0; from < delList.size(); from += MainDbService.CHUNK) {
            List<String> part = delList.subList(from, Math.min(from + MainDbService.CHUNK, delList.size()));
            mainDbMapper.insertCfrmDel(part, by);
            n += mainDbMapper.deleteCfrm(part);
        }
        return n;
    }

    private static String value(Field f, MainDb row) {
        try {
            return (String) f.get(row);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    // 비교 : 앞뒤 공백 제거, 빈 문자열은 null 과 같은 값으로 본다
    private static boolean same(String a, String b) {
        return Objects.equals(normalize(a), normalize(b));
    }

    private static String normalize(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    // DB 컬럼명 → 필드명 (cse1_no → cse1No)
    private static String toFieldName(String column) {
        StringBuilder sb = new StringBuilder();
        boolean upper = false;
        for (char c : column.toCharArray()) {
            if (c == '_') {
                upper = true;
            } else {
                sb.append(upper ? Character.toUpperCase(c) : c);
                upper = false;
            }
        }
        return sb.toString();
    }
}
