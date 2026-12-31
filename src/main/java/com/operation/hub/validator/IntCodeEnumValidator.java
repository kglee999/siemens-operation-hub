package com.operation.hub.validator;

import java.util.List;
import java.util.stream.Stream;

import com.operation.hub.annotation.ValidEnum;
import com.operation.hub.interfaces.ValidIntCodeEnum;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

// 숫자 필드의 @ValidEnum 검사. enum 은 ValidIntCodeEnum 이어야 한다
public class IntCodeEnumValidator implements ConstraintValidator<ValidEnum, Integer> {

    private List<Integer> acceptedValues;

    @Override
    public void initialize(ValidEnum constraintAnnotation) {
        acceptedValues = Stream.of(constraintAnnotation.enumClass().getEnumConstants())
                .map(e -> ((ValidIntCodeEnum) e).getCode())
                .toList();
    }

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        // 빈 값은 @NotNull 로 체크
        return value == null || acceptedValues.contains(value);
    }
}
