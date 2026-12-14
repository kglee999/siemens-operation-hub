package com.operation.hub.dispatch724.model;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * 724 당직 관리 그리드 저장 요청 (JSON 본문 { list: [...] }). 행마다 그 날짜 / Region / Modality 의 순번표를 통째로 바꾼다.
 * 행의 값(날짜 형식, Region, Modality, 이름)은 엑셀 업로드와 같은 규칙으로 서비스가 확인한다.
 */
@Data
public class DutySaveRequest {

    @NotEmpty(message = "저장할 데이터가 없습니다.")
    private List<DutyRow> list;

    // 저장 응답 (JsonResponse 의 data): 순번표에 넣은 사람들의 idx (siemens_hr_data.idx). siemens_duty 에는 자체 idx 가 없다 (PmtsSaveRequest.Response 와 같은 방식)
    public record Response(List<Long> idxList) {}
}
