package com.operation.hub.model.excel;

import java.util.List;

// 두 줄짜리 엑셀 열 제목 하나 (ExcelHelper.export). subTitleList 가 있으면 그 수만큼 열을 차지하고, 비었으면 두 줄을 병합한다
public record ExcelHeader(String title, List<String> subTitleList) {

    public ExcelHeader(String title) {
        this(title, List.of());
    }
}
