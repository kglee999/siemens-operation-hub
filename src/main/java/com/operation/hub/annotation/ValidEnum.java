package com.operation.hub.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.operation.hub.validator.EnumValidator;
import com.operation.hub.validator.IntCodeEnumValidator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * 값이 enum 에 있는 값인지 검사한다 (showcle 프로젝트의 ValidEnum).
 * enum 이 ValidCodeEnum 이면 code 로, 아니면 이름(name)으로 비교한다. 빈 값은 통과시키므로 필수 여부는 @NotBlank 로 따로 검사한다.
 * 숫자(Integer) 필드는 enum 이 ValidIntCodeEnum 이어야 하고 숫자 code 로 비교한다.
 * 예) @ValidEnum(enumClass = HrType.REGION.class, message = "Region 값이 올바르지 않습니다.")
 */
@Constraint(validatedBy = {EnumValidator.class, IntCodeEnumValidator.class})
@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidEnum {

    String message() default "Invalid value. This is not permitted.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    Class<? extends Enum<?>> enumClass();

    boolean ignoreCase() default false;
}
