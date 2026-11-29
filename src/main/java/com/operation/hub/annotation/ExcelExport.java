package com.operation.hub.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 엑셀로 내려받을 수 있는 모델에 붙인다 (nubebe-influencer 프로젝트의 ExcelExport).
 * 시트 이름과 맨 윗줄의 제목을 정하고, 내보낼 항목은 필드에 @ExcelColumn 으로 표시한다. 파일은 util/ExcelHelper 가 만든다.
 * 예) @ExcelExport(sheetName = "HR Table", title = "HR Table")
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExcelExport {

    String sheetName() default "Sheet1";

    String title() default "";
}
