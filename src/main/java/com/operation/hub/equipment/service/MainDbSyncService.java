package com.operation.hub.equipment.service;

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
 * 1. SOURCE 와 CFRM 을 equipment_no 로 비교해 추가 / 수정 / 삭제를 구한다.
 * 2. 추가: CFRM 에 등록
 * 3. 삭제: siemens_main_db_cfrm_del 에 옮겨 적은 뒤 CFRM 에서 삭제
 * 4. 수정: 컬럼 단위 변경 이력을 siemens_main_db_change_log 에 남기고 CFRM 을 SOURCE 값으로 수정
 * 모두 한 트랜잭션이라 실패하면 전체 롤백된다.
 */
@Service
@RequiredArgsConstructor
public class MainDbSyncService {

    // 변경 이력의 변경 경로
    private static final String CHANGE_SOURCE = JobType.SNOW_FLAKE.getCode();

    // 비교 / 변경 이력 / 수정 대상 컬럼 (equipment_no 는 키라서 제외). 바꾸면 MainDbMapper.xml 의 updateCfrm 도 함께 고친다
    static final List<Column> COLUMNS = List.of(
        new Column("equipment_name", MainDb::getEquipmentName),
        new Column("serial_no", MainDb::getSerialNo),
        new Column("material_no", MainDb::getMaterialNo),
        new Column("country", MainDb::getCountry),
        new Column("cse1", MainDb::getCse1),
        new Column("cse1_no", MainDb::getCse1No),
        new Column("cse2", MainDb::getCse2),
        new Column("cse2_no", MainDb::getCse2No),
        new Column("end_user_no", MainDb::getEndUserNo),
        new Column("active", MainDb::getActive),
        new Column("service_by", MainDb::getServiceBy),
        new Column("area", MainDb::getArea),
        new Column("func_loc", MainDb::getFuncLoc),
        new Column("bl", MainDb::getBl),
        new Column("bl_sub", MainDb::getBlSub),
        new Column("cs_region", MainDb::getCsRegion),
        new Column("contract_status", MainDb::getContractStatus));

    private final MainDbMapper mainDbMapper;

    // SOURCE → CFRM 반영. by: 등록 / 수정 / 삭제자. 처리 건수 요약을 돌려준다
    @Transactional
    public String sync(String by) {
        List<MainDb> sourceList = mainDbMapper.findSourceList();
        // SOURCE 가 비어 있으면 CFRM 이 전부 지워지므로 중단한다 (수신 도중 / 수신 오류 보호)
        if (CollectionUtils.isEmpty(sourceList)) throw new IllegalStateException("SOURCE is empty");

        List<MainDb> cfrmList = mainDbMapper.findCfrmList();
        Map<String, MainDb> sourceMap = sourceList.stream().collect(Collectors.toMap(MainDb::getEquipmentNo, Function.identity()));
        Map<String, MainDb> cfrmMap = cfrmList.stream().collect(Collectors.toMap(MainDb::getEquipmentNo, Function.identity()));

        // 추가: SOURCE 에만 있는 장비 (등록자는 CS Webtool 과 같이 SOURCE 의 created_by = SNOWFLAKE 그대로)
        List<MainDb> newList = sourceList.stream().filter(v -> !cfrmMap.containsKey(v.getEquipmentNo())).toList();
        int inserted = 0;
        for (int from = 0; from < newList.size(); from += MainDbService.CHUNK) {
            inserted += mainDbMapper.insertCfrm(newList.subList(from, Math.min(from + MainDbService.CHUNK, newList.size())));
        }

        // 삭제: CFRM 에만 있는 장비
        List<String> delList = cfrmList.stream().map(MainDb::getEquipmentNo).filter(no -> !sourceMap.containsKey(no)).toList();
        int deleted = 0;
        for (int from = 0; from < delList.size(); from += MainDbService.CHUNK) {
            List<String> part = delList.subList(from, Math.min(from + MainDbService.CHUNK, delList.size()));
            mainDbMapper.insertCfrmDel(part, by);
            deleted += mainDbMapper.deleteCfrm(part);
        }

        // 수정: 둘 다 있는 장비를 컬럼마다 비교 (이전 값 = CFRM, 신규 값 = SOURCE)
        List<MainDb> updateList = new ArrayList<>();
        List<MainDbChangeLog> logList = new ArrayList<>();
        for (MainDb source : sourceList) {
            MainDb cfrm = cfrmMap.get(source.getEquipmentNo());
            if (cfrm == null) continue;

            boolean changed = false;
            for (Column column : COLUMNS) {
                String oldValue = column.getter().apply(cfrm);
                String newValue = column.getter().apply(source);
                if (same(oldValue, newValue)) continue;

                changed = true;
                logList.add(new MainDbChangeLog(source.getEquipmentNo(), column.name(), oldValue, newValue, CHANGE_SOURCE, by));
            }
            if (changed) {
                source.setUpdatedBy(by);
                updateList.add(source);
            }
        }

        for (int from = 0; from < logList.size(); from += MainDbService.CHUNK) {
            mainDbMapper.insertChangeLog(logList.subList(from, Math.min(from + MainDbService.CHUNK, logList.size())));
        }
        int updated = 0;
        for (MainDb row : updateList) {
            updated += mainDbMapper.updateCfrm(row);
        }

        return "SOURCE: " + sourceList.size() + "건, CFRM: " + cfrmList.size() + "건 → 추가: " + inserted
            + "건, 수정: " + updated + "건(변경 컬럼 " + logList.size() + "개), 삭제: " + deleted + "건";
    }

    // 비교: 앞뒤 공백을 빼고, 빈 문자열은 null 과 같은 값으로 본다
    private static boolean same(String a, String b) {
        return Objects.equals(normalize(a), normalize(b));
    }

    private static String normalize(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    // 비교 컬럼: DB 컬럼명 (변경 이력의 column_name) 과 값을 읽는 getter
    record Column(String name, Function<MainDb, String> getter) {
    }
}
