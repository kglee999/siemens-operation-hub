package com.operation.hub.domain.serviceCar.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.operation.hub.model.ServiceCarMember;
import com.operation.hub.model.ServiceCarRecord;
import com.operation.hub.model.ServiceCarRecordSum;

// 운행기록부 (siemens_service_car_record). SQL 은 mybatis/mapper/serviceCar/ServiceCarRecordMapper.xml
@Mapper
public interface ServiceCarRecordMapper {

    // 그 사번에 배정된 차량 (삭제된 차량 / 배정 제외). 입력제한, 부서, 첫 배정 여부 포함
    List<ServiceCarMember> findMemberList(String pernr);

    // 배정(member 의 carIdx, assgnNo)의 기간 안 기록 (날짜순)
    List<ServiceCarRecord> findAll(@Param("member") ServiceCarMember member, @Param("firstDate") String firstDate, @Param("lastDate") String lastDate);

    // 배정(member 의 carIdx, assgnNo)의 기간 합계. 기록이 없어도 한 줄 (0)
    ServiceCarRecordSum findSum(@Param("member") ServiceCarMember member, @Param("firstDate") String firstDate, @Param("lastDate") String lastDate);

    // 그 날까지 차량의 누적 거리 (첫날의 주행 전 계기판 거리 + 모든 사용자의 주행거리). 기록이 없으면 0
    BigDecimal findPanelKm(@Param("carIdx") Long carIdx, @Param("useDate") String useDate);

    // 하루치 기록 등록. 그 날의 기록이 있으면 (삭제된 것도) 새 값으로 고친다. 저장한 행의 idx 가 record.idx 에 채워진다
    int insert(ServiceCarRecord record);

    // 배정(member 의 carIdx, assgnNo)의 기록 중 startDate ~ endDate 밖의 것을 삭제한다 (discarded = 1)
    int deleteByOutOfPeriod(@Param("member") ServiceCarMember member, @Param("startDate") String startDate,
                            @Param("endDate") String endDate, @Param("deletedBy") String deletedBy);

    // 배정의 기록을 모두 삭제한다 (discarded = 1)
    int deleteByMember(@Param("member") ServiceCarMember member, @Param("deletedBy") String deletedBy);
}
