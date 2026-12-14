package com.operation.hub.dispatch724.model;

import java.util.Arrays;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 724 당직 관리 그리드의 한 행 (CS Webtool 의 OpDutyRowVO): 날짜 / Region / Modality 와 순번 1 ~ 10 의 엔지니어 이름.
 * 목록 조회가 채우고, 저장할 때는 화면이 같은 모양으로 보낸다. 엑셀 업로드의 한 행도 이 모델로 옮겨 같은 처리를 한다.
 * 화면에는 순번 1 (engineer1) 열만 보이지만 2 ~ 10 도 그대로 주고받으므로 그리드 저장으로 지워지지 않는다 (CS Webtool 과 같다).
 */
@Data
@NoArgsConstructor
public class DutyRow {

    // 한 날짜 / Region / Modality 에 둘 수 있는 최대 순번
    public static final int MAX_SEQ = 10;

    // 당직 날짜 (yyyyMMdd)
    private String dutyDate;
    // HrType.REGION 의 code (SG, RW)
    private String region;
    // HrType.MODALITY 의 code (CT)
    private String modality;
    // 순번 1 ~ 10 의 엔지니어 이름 (한글명 또는 영문명)
    private String engineer1;
    private String engineer2;
    private String engineer3;
    private String engineer4;
    private String engineer5;
    private String engineer6;
    private String engineer7;
    private String engineer8;
    private String engineer9;
    private String engineer10;

    public DutyRow(String dutyDate, String region, String modality) {
        this.dutyDate = dutyDate;
        this.region = region;
        this.modality = modality;
    }

    // 순번 순서대로의 이름 (빈 칸 포함, 1 ~ 10)
    @JsonIgnore
    public List<String> getEngineers() {
        return Arrays.asList(engineer1, engineer2, engineer3, engineer4, engineer5, engineer6, engineer7, engineer8, engineer9, engineer10);
    }

    // 순번(1 ~ 10)에 이름을 넣는다. 범위 밖이면 무시한다
    public void setEngineer(int seq, String name) {
        switch (seq) {
            case 1 -> engineer1 = name;
            case 2 -> engineer2 = name;
            case 3 -> engineer3 = name;
            case 4 -> engineer4 = name;
            case 5 -> engineer5 = name;
            case 6 -> engineer6 = name;
            case 7 -> engineer7 = name;
            case 8 -> engineer8 = name;
            case 9 -> engineer9 = name;
            case 10 -> engineer10 = name;
            default -> { }
        }
    }
}
