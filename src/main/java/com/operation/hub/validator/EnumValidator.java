package com.operation.hub.validator;

import java.util.List;
import java.util.stream.Stream;

import org.springframework.util.StringUtils;

import com.operation.hub.annotation.ValidEnum;
import com.operation.hub.interfaces.ValidCodeEnum;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

// @ValidEnum 검사 (showcle 프로젝트의 EnumValidator)
public class EnumValidator implements ConstraintValidator<ValidEnum, CharSequence> {

    private List<String> acceptedValues;
    private boolean ignoreCase;

    @Override
    public void initialize(ValidEnum constraintAnnotation) {
        Enum<?>[] constants = constraintAnnotation.enumClass().getEnumConstants();

        // code 속성을 갖는 enum(ValidCodeEnum) 은 code 값을, 그 외는 name() 을 기준으로 비교한다.
        if (constants.length > 0 && constants[0] instanceof ValidCodeEnum) {
            acceptedValues = Stream.of(constants)
                    .map(e -> ((ValidCodeEnum) e).getCode())
                    .toList();
        } else {
            acceptedValues = Stream.of(constants)
                    .map(Enum::name)
                    .toList();
        }
        ignoreCase = constraintAnnotation.ignoreCase();
    }

    @Override
    public boolean isValid(CharSequence value, ConstraintValidatorContext context) {
        // 빈 스트링도 true, 빈 값은 NotBlank 로 체크
        if (!StringUtils.hasLength(value)) return true;

        String text = value.toString();
        for (String str : acceptedValues) {
            if (ignoreCase && str.equalsIgnoreCase(text)) return true;
            if (!ignoreCase && str.equals(text)) return true;
        }
        return false;
    }
}
