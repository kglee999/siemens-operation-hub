package com.operation.hub.domain.dispatch724.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.operation.hub.model.CseDispatchType;
import com.operation.hub.model.DispatchEngineer;
import com.operation.hub.model.DispatchEquipment;
import com.operation.hub.model.DispatchHistory;

// 724 CSE Dispatch. SQL 은 mybatis/mapper/dispatch724/Dispatch724CseMapper.xml
@Mapper
public interface Dispatch724CseMapper {

    // Functional Location / Serial No 가 일치하는 장비 (준 조건만 비교, 최대 200건)
    List<DispatchEquipment> findEquipmentList(@Param("funcLoc") String funcLoc, @Param("serialNo") String serialNo);

    DispatchEquipment findEquipmentByNo(String equipmentNo);

    // Rotation: 그 날짜 / Region / Sub Region / Modality 에 배정된 사람 (순번 순서)
    List<DispatchEngineer> findRotationList(@Param("date") String date, @Param("type") CseDispatchType type);

    // Responsible CSE: 그 날짜 / Region / Modality 의 당직 순번이 가장 앞인 한 명 (한글명이 있는 사람)
    List<DispatchEngineer> findResponsibleList(@Param("date") String date, @Param("type") CseDispatchType type);

    // 1st CSE: 장비의 1st CSE, 2nd CSE
    List<DispatchEngineer> findCseList(String equipmentNo);

    // 그 사람의 Manager (없으면 null)
    DispatchEngineer findManager(String pernr);

    // 기간의 근무시간 / 연장근무시간 합계 (사번마다 한 행. 자료가 있는 사람만)
    List<DispatchEngineer> findHourList(@Param("pernrList") List<String> pernrList, @Param("startDate") String startDate, @Param("endDate") String endDate);

    // 기간 안에 같은 Service (Noti) 로 등록된 이력 (순번이 큰 것 먼저)
    List<DispatchHistory> findHistoryByNoti(@Param("serviceNoti") String serviceNoti, @Param("startDate") String startDate, @Param("endDate") String endDate);

    // 이력 등록. 등록한 행의 idx 가 list 의 각 항목에 들어간다
    int insertHistory(@Param("list") List<DispatchHistory> list);

    // Rotation: 그 사람을 배정표의 마지막 순번으로 옮긴다
    int updateSnToLast(@Param("date") String date, @Param("type") CseDispatchType type, @Param("pernr") String pernr);
}
