package com.operation.hub.serviceCar.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.operation.hub.serviceCar.model.ServiceCar;
import com.operation.hub.serviceCar.model.ServiceCarMember;
import com.operation.hub.serviceCar.model.ServiceCarRow;
import com.operation.hub.serviceCar.model.ServiceCarUser;
import com.operation.hub.serviceCar.model.excel.ServiceCarExcelDownload;
import com.operation.hub.serviceCar.model.search.ServiceCarCondition;

// 차량관리: 차량 (siemens_service_car) 과 사용자 배정 (siemens_service_car_member). SQL 은 mybatis/mapper/serviceCar/ServiceCarManageMapper.xml
@Mapper
public interface ServiceCarManageMapper {

    // 검색 조건에 맞는 전체 줄 수 (차량 × 배정)
    int countAll(ServiceCarCondition search);

    // 목록 한 페이지. 최근에 고친 차량, 최근 배정 먼저
    List<ServiceCarRow> findAll(ServiceCarCondition search);

    // 엑셀로 내려받을 목록: 검색 조건에 맞는 전체 (페이징 없음)
    List<ServiceCarExcelDownload> findExcelList(ServiceCarCondition search);

    // 차량 한 건 (없으면 null)
    ServiceCar findByIdx(Long idx);

    // 같은 차량번호의 차량 수. 수정할 때는 자신(idx)을 빼고 센다
    int countByCarNum(@Param("carNum") String carNum, @Param("idx") Long idx);

    // 차량 등록. 생성된 idx 가 car.idx 에 채워진다
    int insert(ServiceCar car);

    int update(ServiceCar car);

    // 차량 삭제: 행을 지우지 않고 discarded = 1 로 표시한다
    int delete(@Param("idx") Long idx, @Param("deletedBy") String deletedBy);

    // 한글 이름 또는 사번이 일치하는 사용자 (동명이인이면 여러 명)
    List<ServiceCarUser> findUserList(String keyword);

    // 사번이 일치하는 사용자 수
    int countUserByPernr(String pernr);

    // 배정 한 건 (차량번호, 계약 기간, 사용자 이름 포함. 없으면 null)
    ServiceCarMember findMemberByIdx(Long idx);

    // 사용자 배정. 배정순번(assgn_no)은 마지막 순번 + 1
    int insertMember(ServiceCarMember member);

    // 배정 기간 수정
    int updateMember(ServiceCarMember member);

    // 배정 삭제: 행을 지우지 않고 discarded = 1 로 표시한다
    int deleteMember(@Param("idx") Long idx, @Param("deletedBy") String deletedBy);
}
