package com.operation.hub.model.batch;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// 배치 작업 한 건 (siemens_batch_job)
@Getter
@Setter
@ToString
public class BatchJob {

    private Long idx;
    // 작업 구분 (JobType 의 code)
    private String type;
    // 받은 데이터의 기간 yyyyMMdd (CATS_DB 만)
    private String startDate;
    private String endDate;
}
