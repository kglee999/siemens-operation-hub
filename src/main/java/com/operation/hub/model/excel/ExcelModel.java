package com.operation.hub.model.excel;

import org.apache.poi.ss.usermodel.CellType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// 엑셀의 열 하나 (@ExcelColumn 이 붙은 필드에서 만든다). ExcelHelper 가 쓴다
@Getter
@Setter
@ToString
@AllArgsConstructor
public class ExcelModel {

    private int order;
    private String title;
    private String fieldName;
    private CellType cellType;

    // 값을 읽을 getter 이름 (korName → getKorName)
    public String getMethod() {
        return "get" + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
    }
}
