package com.operation.hub.serviceCar.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.operation.hub.serviceCar.model.ServiceCarMember;

// 운행기록부 (siemens_service_car_record). SQL 은 mybatis/mapper/serviceCar/ServiceCarRecordMapper.xml
// 지금은 차량관리에서 배정 기간을 바꾸거나 배정을 삭제할 때 쓰는 기록 삭제만 있다 (discarded = 1 로 표시)
@Mapper
public interface ServiceCarRecordMapper {

    // 배정(member 의 carIdx, assgnNo)의 기록 중 startDate ~ endDate 밖의 것을 삭제한다
    int deleteByOutOfPeriod(@Param("member") ServiceCarMember member, @Param("startDate") String startDate,
                            @Param("endDate") String endDate, @Param("deletedBy") String deletedBy);

    // 배정의 기록을 모두 삭제한다
    int deleteByMember(@Param("member") ServiceCarMember member, @Param("deletedBy") String deletedBy);
}
