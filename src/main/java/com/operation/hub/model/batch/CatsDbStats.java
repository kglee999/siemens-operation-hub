package com.operation.hub.model.batch;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;

import com.operation.hub.enums.CatsDbType;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 52시간 가공정보 한 행 (siemens_catsdb_stats): 한 사람의 하루 근무시간 합계. CS Webtool 의 CatsDbVO 중 통계 값이다.
 * 자정을 넘긴 작업의 다음날 부분(findNextList)을 읽을 때도 쓰며, 그때만 awart / beguz / enduz 가 있다.
 */
@Getter
@Setter
@ToString
public class CatsDbStats {

    // 근무시간에 넣는 구분 (CatsDbType.AWART 의 isBusiness 가 true 인 것). 한 구분에 코드가 여럿이라 중복을 뺀다
    private static final List<String> BUSINESS_GROUPS = Arrays.stream(CatsDbType.AWART.values())
        .filter(CatsDbType.AWART::isBusiness).map(CatsDbType.AWART::getGroup).distinct().toList();

    // 작업날짜 yyyyMMdd
    private String workdate;
    // 사번
    private String pernr;
    // siemens_hr_data.idx (인사정보에 없는 사번이면 null)
    private Long hrIdx;

    // 구분별 시간
    private BigDecimal work;
    private BigDecimal trav;
    private BigDecimal sbtrav;
    private BigDecimal training;
    private BigDecimal meeting;
    private BigDecimal office;
    private BigDecimal breaktime;
    private BigDecimal comp;
    private BigDecimal nonprod;
    private BigDecimal remote;

    // 총 일한 시간 (근무 + 연장)
    private BigDecimal whour;
    // 자정을 넘긴 작업을 옮기기 전의 원래 시간
    private BigDecimal wohour;
    // 전날 시작한 작업이라 전날로 옮긴 시간
    private BigDecimal wphour;
    // 오늘 시작해 다음날로 이어져 오늘로 가져온 시간
    private BigDecimal wnhour;
    // 근무시간
    private BigDecimal bhour;
    // 연장근무시간
    private BigDecimal ehour;

    // 작업자의 타입, 시작 / 종료 시각 HHmm
    private String awart;
    private String beguz;
    private String enduz;

    // 근무시간에 들어가는 시간의 합: isBusiness 가 true 인 구분만 더한다
    public BigDecimal sumWorkHour() {
        return BUSINESS_GROUPS.stream().map(this::hourOf).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // 구분(CatsDbType.AWART 의 group)의 시간. 대소문자는 가리지 않는다
    private BigDecimal hourOf(String group) {
        if ("Work".equalsIgnoreCase(group)) return work;
        if ("TRAV".equalsIgnoreCase(group)) return trav;
        if ("SBTRAV".equalsIgnoreCase(group)) return sbtrav;
        if ("Training".equalsIgnoreCase(group)) return training;
        if ("Meeting".equalsIgnoreCase(group)) return meeting;
        if ("Office".equalsIgnoreCase(group)) return office;
        if ("Break".equalsIgnoreCase(group)) return breaktime;
        if ("Comp".equalsIgnoreCase(group)) return comp;
        if ("NonProd".equalsIgnoreCase(group)) return nonprod;
        if ("Remote".equalsIgnoreCase(group)) return remote;
        throw new IllegalStateException("Unknown AWART group: " + group);
    }

    // 다른 행의 시간을 구분별로 더한다
    public void add(CatsDbStats other) {
        plus(other, BigDecimal.ONE);
    }

    // 다른 행의 시간을 구분별로 뺀다
    public void subtract(CatsDbStats other) {
        plus(other, BigDecimal.ONE.negate());
    }

    // 저장할 값으로 맞춘다: 모든 시간을 소수 둘째 자리로 반올림 (계산이 끝난 뒤 한 번)
    public void round() {
        work = round(work);
        trav = round(trav);
        sbtrav = round(sbtrav);
        training = round(training);
        meeting = round(meeting);
        office = round(office);
        breaktime = round(breaktime);
        comp = round(comp);
        nonprod = round(nonprod);
        remote = round(remote);
        whour = round(whour);
        wohour = round(wohour);
        wphour = round(wphour);
        wnhour = round(wnhour);
        bhour = round(bhour);
        ehour = round(ehour);
    }

    private static BigDecimal round(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private void plus(CatsDbStats other, BigDecimal sign) {
        work = work.add(other.work.multiply(sign));
        trav = trav.add(other.trav.multiply(sign));
        sbtrav = sbtrav.add(other.sbtrav.multiply(sign));
        training = training.add(other.training.multiply(sign));
        meeting = meeting.add(other.meeting.multiply(sign));
        office = office.add(other.office.multiply(sign));
        breaktime = breaktime.add(other.breaktime.multiply(sign));
        comp = comp.add(other.comp.multiply(sign));
        nonprod = nonprod.add(other.nonprod.multiply(sign));
        remote = remote.add(other.remote.multiply(sign));
    }
}
