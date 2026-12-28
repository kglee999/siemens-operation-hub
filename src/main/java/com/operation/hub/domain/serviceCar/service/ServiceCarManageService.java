package com.operation.hub.domain.serviceCar.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.operation.hub.enums.ErrorCode;
import com.operation.hub.exception.BusinessException;
import com.operation.hub.domain.serviceCar.mapper.ServiceCarManageMapper;
import com.operation.hub.domain.serviceCar.mapper.ServiceCarRecordMapper;
import com.operation.hub.model.ServiceCar;
import com.operation.hub.model.ServiceCarMember;
import com.operation.hub.model.ServiceCarRow;
import com.operation.hub.model.ServiceCarUser;
import com.operation.hub.model.excel.ServiceCarExcelDownload;
import com.operation.hub.model.search.ServiceCarCondition;
import com.operation.hub.util.DateUtil;
import com.operation.hub.util.StringUtil;

import lombok.RequiredArgsConstructor;

/**
 * 차량관리 (CS Webtool ServiceCarManageService). 차량과 사용자 배정을 관리한다.
 * 배정 기간을 바꾸거나 배정을 삭제하면 그 기간 밖의 운행기록도 함께 삭제한다.
 */
@Service
@RequiredArgsConstructor
public class ServiceCarManageService {

    private final ServiceCarManageMapper serviceCarManageMapper;
    private final ServiceCarRecordMapper serviceCarRecordMapper;

    @Transactional(readOnly = true)
    public int countAll(ServiceCarCondition search) {
        return serviceCarManageMapper.countAll(search);
    }

    @Transactional(readOnly = true)
    public List<ServiceCarRow> findAll(ServiceCarCondition search) {
        return serviceCarManageMapper.findAll(search);
    }

    @Transactional(readOnly = true)
    public List<ServiceCarExcelDownload> findExcelList(ServiceCarCondition search) {
        return serviceCarManageMapper.findExcelList(search);
    }

    // 차량 한 건. 없으면 DATA_NOT_FOUND
    @Transactional(readOnly = true)
    public ServiceCar findByIdx(Long idx) {
        if (idx == null) throw new BusinessException(ErrorCode.DATA_NOT_FOUND);

        ServiceCar car = serviceCarManageMapper.findByIdx(idx);
        if (car == null) throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        return car;
    }

    // 배정 한 건. 없으면 DATA_NOT_FOUND
    @Transactional(readOnly = true)
    public ServiceCarMember findMemberByIdx(Long idx) {
        if (idx == null) throw new BusinessException(ErrorCode.DATA_NOT_FOUND);

        ServiceCarMember member = serviceCarManageMapper.findMemberByIdx(idx);
        if (member == null) throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        return member;
    }

    // 이름 또는 사번으로 배정할 사용자를 찾는다. 동명이인이면 사번으로 찾게 한다
    @Transactional(readOnly = true)
    public ServiceCarUser findUser(String keyword) {
        String value = StringUtil.blankToNull(keyword);
        if (value == null) throw new BusinessException(ErrorCode.SERVICE_CAR_USER_NOT_FOUND);

        List<ServiceCarUser> list = serviceCarManageMapper.findUserList(value);
        if (list.isEmpty()) throw new BusinessException(ErrorCode.SERVICE_CAR_USER_NOT_FOUND);
        if (list.size() > 1) throw new BusinessException(ErrorCode.SERVICE_CAR_USER_DUPLICATED);
        return list.get(0);
    }

    // 차량 등록. 사번이 있으면 사용자도 배정한다. userId: 등록자
    @Transactional
    public void insert(ServiceCar param, String userId) {
        param.setIdx(null);
        prepare(param, userId);

        int result = serviceCarManageMapper.insert(param);
        if (result == 0) throw new BusinessException(ErrorCode.SERVER_DB_UPDATE_ERROR);
        insertMember(param, userId);
    }

    // 차량 수정. 사번이 있으면 사용자를 새로 배정한다 (기존 배정은 그대로 둔다). userId: 수정자
    @Transactional
    public void update(ServiceCar param, String userId) {
        findByIdx(param.getIdx());
        prepare(param, userId);

        int result = serviceCarManageMapper.update(param);
        if (result == 0) throw new BusinessException(ErrorCode.SERVER_DB_UPDATE_ERROR);
        insertMember(param, userId);
    }

    @Transactional
    public void delete(Long idx, String userId) {
        if (idx == null) throw new BusinessException(ErrorCode.DATA_NOT_FOUND);

        int result = serviceCarManageMapper.delete(idx, userId);
        if (result == 0) throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
    }

    // 배정 기간 수정 (처분/종료). 바뀐 기간 밖의 운행기록은 삭제한다
    @Transactional
    public void updateMember(ServiceCarMember param, String userId) {
        ServiceCarMember saved = findMemberByIdx(param.getIdx());

        checkContractPeriod(param.getStartDate(), saved.getContractStartDate(), saved.getContractEndDate());
        checkContractPeriod(param.getEndDate(), saved.getContractStartDate(), saved.getContractEndDate());
        if (param.getStartDate().compareTo(param.getEndDate()) > 0) {
            throw new BusinessException(ErrorCode.SERVICE_CAR_USER_PERIOD_INVALID);
        }

        serviceCarRecordMapper.deleteByOutOfPeriod(saved, param.getStartDate(), param.getEndDate(), userId);
        param.setUpdatedBy(userId);
        int result = serviceCarManageMapper.updateMember(param);
        if (result == 0) throw new BusinessException(ErrorCode.SERVER_DB_UPDATE_ERROR);
    }

    // 배정 삭제. 그 배정의 운행기록도 모두 삭제한다
    @Transactional
    public void deleteMember(Long idx, String userId) {
        ServiceCarMember saved = findMemberByIdx(idx);

        serviceCarRecordMapper.deleteByMember(saved, userId);
        int result = serviceCarManageMapper.deleteMember(idx, userId);
        if (result == 0) throw new BusinessException(ErrorCode.SERVER_DB_UPDATE_ERROR);
    }

    // 입력 값을 정리하고 계약 기간, 차량번호 중복, 배정할 사용자를 확인한다
    private void prepare(ServiceCar p, String userId) {
        p.setCarNum(p.getCarNum().trim());
        p.setCarType(p.getCarType().trim());
        p.setPernr(StringUtil.blankToNull(p.getPernr()));

        if (!DateUtil.isDate(p.getContractStartDate()) || !DateUtil.isDate(p.getContractEndDate())) {
            throw new BusinessException(ErrorCode.SERVICE_CAR_DATE_INVALID);
        }
        if (p.getContractStartDate().compareTo(p.getContractEndDate()) > 0) {
            throw new BusinessException(ErrorCode.SERVICE_CAR_CONTRACT_PERIOD_INVALID);
        }
        int carCount = serviceCarManageMapper.countByCarNum(p.getCarNum(), p.getIdx());
        if (carCount > 0) {
            throw new BusinessException(ErrorCode.SERVICE_CAR_NUM_ALREADY_EXISTS);
        }
        if (p.getPernr() != null) {
            checkContractPeriod(p.getStartDate(), p.getContractStartDate(), p.getContractEndDate());
            int userCount = serviceCarManageMapper.countUserByPernr(p.getPernr());
            if (userCount == 0) {
                throw new BusinessException(ErrorCode.SERVICE_CAR_USER_NOT_FOUND);
            }
        }

        p.setCreatedBy(userId);
        p.setUpdatedBy(userId);
    }

    // 고른 사용자가 있으면 배정한다
    private void insertMember(ServiceCar car, String userId) {
        if (car.getPernr() == null) return;

        ServiceCarMember member = new ServiceCarMember();
        member.setCarIdx(car.getIdx());
        member.setPernr(car.getPernr());
        member.setStartDate(car.getStartDate());
        member.setCreatedBy(userId);
        int result = serviceCarManageMapper.insertMember(member);
        if (result == 0) throw new BusinessException(ErrorCode.SERVER_DB_UPDATE_ERROR);
    }

    // 취득/개시일, 처분/종료일은 실제 날짜이고 계약 기간 안이어야 한다
    private static void checkContractPeriod(String date, String contractStartDate, String contractEndDate) {
        if (!DateUtil.isDate(date)) throw new BusinessException(ErrorCode.SERVICE_CAR_DATE_INVALID);
        if (date.compareTo(contractStartDate) < 0 || date.compareTo(contractEndDate) > 0) {
            throw new BusinessException(ErrorCode.SERVICE_CAR_NOT_CONTRACT_DATE);
        }
    }
}
