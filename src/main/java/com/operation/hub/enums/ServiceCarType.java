package com.operation.hub.enums;

import com.operation.hub.interfaces.ValidCodeEnum;

import lombok.Getter;

// 운행기록부에서 쓰는 enum 모음. 운행기록부의 enum 은 모두 여기에 둔다
public class ServiceCarType {

    // 차량 소유 구분 (siemens_service_car.owner)
    @Getter
    public enum Owner implements ValidCodeEnum {
        COMPANY("C", "회사"),
        PERSONAL("P", "개인");

        private final String code;
        private final String name;

        Owner(String code, String name) {
            this.code = code;
            this.name = name;
        }
    }
}
