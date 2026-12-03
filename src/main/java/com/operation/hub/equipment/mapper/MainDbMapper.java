package com.operation.hub.equipment.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.operation.hub.equipment.model.MainDb;
import com.operation.hub.equipment.model.MainDbChangeLog;

/**
 * 장비 정보. SQL 은 mybatis/mapper/equipment/MainDbMapper.xml
 * SOURCE (siemens_main_db_source): Snowflake 가 보낸 전체 목록 그대로. CFRM (siemens_main_db_cfrm): SOURCE 를 배치가 반영한 확정 장비 정보.
 * CS Webtool 의 OpMainDbDao (수신 부분) + OpMainDbSyncDao.
 */
@Mapper
public interface MainDbMapper {

    // SOURCE 전체 삭제 (수신 전)
    int deleteSourceAll();

    // SOURCE 여러 행 등록
    int insertSource(@Param("list") List<MainDb> list);

    // SOURCE 전체
    List<MainDb> findSourceList();

    // CFRM 전체
    List<MainDb> findCfrmList();

    // CFRM 여러 행 등록 (추가된 장비)
    int insertCfrm(@Param("list") List<MainDb> list);

    // CFRM 한 장비 수정 (equipment_no 기준, MainDbSyncService.COLUMNS 의 컬럼만)
    int updateCfrm(MainDb mainDb);

    // 지울 CFRM 장비를 삭제 테이블(siemens_main_db_cfrm_del)에 옮겨 적는다
    int insertCfrmDel(@Param("equipmentNoList") List<String> equipmentNoList, @Param("deletedBy") String deletedBy);

    // CFRM 장비 삭제
    int deleteCfrm(@Param("equipmentNoList") List<String> equipmentNoList);

    // 컬럼 단위 변경 이력 여러 행 등록
    int insertChangeLog(@Param("list") List<MainDbChangeLog> list);
}
