package com.operation.hub.serviceCar.model;

import lombok.Data;

// 차량에 배정할 사용자 (siemens_hr_data). 차량 등록 / 수정 팝업의 사용자 검색 결과
@Data
public class ServiceCarUser {

    private String pernr;
    private String korName;
}
