package com.operation.hub.dispatch724.model;

import java.util.Arrays;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 724 CSE List 그리드의 한 행 (CS Webtool 의 OpDispatchRowVO): Region / Sub Region / Modality / Dispatch 와 1 ~ 8 칸의 엔지니어 이름.
 * 목록 조회가 채우고, 저장할 때는 화면이 같은 모양으로 보낸다. Dispatch 는 화면에 보이는 이름 (Rotation / Responsible CSE / 1st CSE).
 */
@Data
@NoArgsConstructor
public class CseListRow {

    // 한 행에 둘 수 있는 엔지니어 수 (Rotation 은 8칸, Responsible CSE 는 1칸, 1st CSE 는 0칸)
    public static final int MAX_ENGINEER = 8;

    // HrType.REGION 의 code
    private String region;
    // HrType.SUB_REGION 의 code (없으면 빈 값)
    private String subRegion;
    // HrType.MODALITY 의 code
    private String modality;
    // DispatchType.TYPE 의 name (Rotation / Responsible CSE / 1st CSE)
    private String dispatchType;
    // 1 ~ 8 칸의 엔지니어 이름 (한글명. 저장할 때는 영문명도 받는다)
    private String engineer1;
    private String engineer2;
    private String engineer3;
    private String engineer4;
    private String engineer5;
    private String engineer6;
    private String engineer7;
    private String engineer8;

    public CseListRow(String region, String subRegion, String modality, String dispatchType) {
        this.region = region;
        this.subRegion = subRegion;
        this.modality = modality;
        this.dispatchType = dispatchType;
    }

    // 칸 순서대로의 이름 (빈 칸 포함, 1 ~ 8)
    @JsonIgnore
    public List<String> getEngineers() {
        return Arrays.asList(engineer1, engineer2, engineer3, engineer4, engineer5, engineer6, engineer7, engineer8);
    }

    // 이름을 앞 칸부터 채운다 (8명을 넘으면 무시)
    public void setEngineers(List<String> names) {
        for (int i = 0; i < names.size() && i < MAX_ENGINEER; i++) setEngineer(i + 1, names.get(i));
    }

    // 칸(1 ~ 8)에 이름을 넣는다. 범위 밖이면 무시한다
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
            default -> { }
        }
    }

    // 목록 응답 (JsonResponse 의 data): 조회 날짜 (yyyyMMdd), 저장 가능 여부 (운영일 당일만), 행 목록
    public record ListResponse(String date, boolean editable, List<CseListRow> list) {}
}
