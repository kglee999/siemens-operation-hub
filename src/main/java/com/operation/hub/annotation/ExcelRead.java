package com.operation.hub.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 업로드한 엑셀에서 읽어 들일 필드에 붙인다 (showcle 프로젝트의 ExcelRead).
 * order: 값을 읽을 열의 위치. A 열이 0, B 열이 1 (CS Webtool 의 ExcelFormat 과 같다).
 * title: 오류 문구에 쓰는 항목 이름 ("3행 연도: 숫자가 아닙니다.").
 * 읽기는 util/ExcelHelper.read 가 한다. 필드 타입은 String, Integer, Long, Double 을 쓸 수 있다.
 * 예) @ExcelRead(order = 0, title = "연도")
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ExcelRead {

    int order() default 0;

    String title() default "";
}
