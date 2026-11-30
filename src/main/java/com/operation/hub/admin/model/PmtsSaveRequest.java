package com.operation.hub.admin.model;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * PM/TS 그룹 관리 저장 요청 (JSON 본문): 연도와 그리드의 행들. 행마다 그 연도의 기존 값을 지우고 다시 저장한다.
 */
@Data
public class PmtsSaveRequest {

    @NotBlank(message = "연도를 선택하세요.")
    @Pattern(regexp = "^\\d{4}$", message = "연도가 올바르지 않습니다.")
    private String year;

    @NotEmpty(message = "저장할 내용이 없습니다.")
    private List<@Valid PmtsData> list;

    // 저장 응답 (JsonResponse 의 data): 저장한 사람들의 idx (siemens_hr_data.idx). siemens_pmts 에는 자체 idx 가 없다 (HrData.HrDataResponse 와 같은 방식)
    public record Response(List<Long> idxList) {}
}
