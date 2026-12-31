package com.operation.hub.interfaces;

// 숫자 code 값을 가진 enum. 숫자 필드의 @ValidEnum 이 code 로 비교한다
public interface ValidIntCodeEnum {

    int getCode();

    // 값이 이 code 인지 (null 이면 false). 예) DateType.ONE_DAY.is(dateType)
    default boolean is(Integer value) {
        return value != null && value == getCode();
    }
}
