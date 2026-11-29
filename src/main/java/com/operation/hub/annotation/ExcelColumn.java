package com.operation.hub.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.apache.poi.ss.usermodel.CellType;

/**
 * 엑셀로 내보낼 필드에 붙인다 (nubebe-influencer 프로젝트의 ExcelColumn).
 * order 순서대로 열이 되고 title 이 열 제목이 된다. 숫자로 넣을 열은 cellType = CellType.NUMERIC.
 * 예) @ExcelColumn(order = 1, title = "사번")
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExcelColumn {

    int order() default 0;

    String title() default "";

    CellType cellType() default CellType.STRING;
}
