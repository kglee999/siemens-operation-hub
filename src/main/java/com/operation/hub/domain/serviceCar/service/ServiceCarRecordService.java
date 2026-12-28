package com.operation.hub.domain.serviceCar.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.operation.hub.enums.ErrorCode;
import com.operation.hub.exception.BusinessException;
import com.operation.hub.domain.serviceCar.mapper.ServiceCarRecordMapper;
import com.operation.hub.model.ServiceCarMember;
import com.operation.hub.model.ServiceCarRecord;
import com.operation.hub.model.ServiceCarRecordRow;
import com.operation.hub.model.ServiceCarRecordSum;
import com.operation.hub.model.excel.ServiceCarRecordExcelDownload;
import com.operation.hub.model.excel.ServiceCarRecordExcelUpload;
import com.operation.hub.model.search.ServiceCarRecordCondition;
import com.operation.hub.util.DateUtil;
import com.operation.hub.util.StringUtil;
import lombok.RequiredArgsConstructor;

/**
 * 운행기록부 (CS Webtool ServiceCarRecordService). 로그인한 사람이 자신에게 배정된 차량의 기록만 조회하고 입력한다.
 * 계기판 거리는 저장하지 않고 계산한다: 그 차량의 주행 전 거리(보통 첫날에만 입력)와 주행거리를 날짜순으로 더한 값이다.
 */
@Service
@RequiredArgsConstructor
public class ServiceCarRecordService {

    // 한 번에 조회할 수 있는 기간 (년)
    private static final int MAX_SEARCH_YEARS = 2;
    // 거리 한 칸은 이 값보다 작아야 한다 (ServiceCarRecord 의 @Digits 와 같은 정수 8자리)
    private static final double MAX_KM = 100_000_000;
    private static final int MAX_REMARK = 200;

    private final ServiceCarRecordMapper serviceCarRecordMapper;

    // 로그인한 사람에게 배정된 차량 (차량 선택 목록)
    @Transactional(readOnly = true)
    public List<ServiceCarMember> findMemberList(String userId) {
        return serviceCarRecordMapper.findMemberList(userId);
    }

    // 배정 기간과 조회 기간이 겹치는 날을 하루 한 줄로. 차량을 고르지 않았으면 빈 목록
    @Transactional(readOnly = true)
    public ServiceCarRecordRow.ListResponse findAll(ServiceCarRecordCondition search, String userId) {
        ServiceCarRecordRow.ListResponse empty = new ServiceCarRecordRow.ListResponse(List.of(), new ServiceCarRecordSum());
        if (search.getMemberIdx() == null) return empty;

        ServiceCarMember member = findMemberByIdx(search.getMemberIdx(), userId);
        LocalDate today = LocalDate.now();
        String firstDate = StringUtil.blankToNull(search.getFirstDate());
        String lastDate = StringUtil.blankToNull(search.getLastDate());
        if (firstDate == null) firstDate = DateUtil.toYmd(today.withDayOfMonth(1));
        if (lastDate == null) lastDate = DateUtil.toYmd(today);

        if (!DateUtil.isDate(firstDate) || !DateUtil.isDate(lastDate)) throw new BusinessException(ErrorCode.SERVICE_CAR_DATE_INVALID);
        if (firstDate.compareTo(lastDate) > 0 || DateUtil.toDate(firstDate).plusYears(MAX_SEARCH_YEARS).isBefore(DateUtil.toDate(lastDate))) {
            throw new BusinessException(ErrorCode.SERVICE_CAR_RECORD_SEARCH_PERIOD_INVALID);
        }

        // 배정 기간 안의 날만 보여 준다
        if (!DateUtil.isDate(member.getStartDate())) return empty;
        if (firstDate.compareTo(member.getStartDate()) < 0) firstDate = member.getStartDate();
        if (DateUtil.isDate(member.getEndDate()) && lastDate.compareTo(member.getEndDate()) > 0) lastDate = member.getEndDate();
        if (firstDate.compareTo(lastDate) > 0) return empty;

        List<ServiceCarRecordRow> list = findRowList(member, firstDate, lastDate);
        ServiceCarRecordSum sum = serviceCarRecordMapper.findSum(member, firstDate, lastDate);
        return new ServiceCarRecordRow.ListResponse(list, sum);
    }

    // 엑셀로 내려받을 목록: 화면과 같은 줄 + 합계 한 줄
    @Transactional(readOnly = true)
    public List<ServiceCarRecordExcelDownload> findExcelList(ServiceCarRecordCondition search, String userId) {
        ServiceCarRecordRow.ListResponse data = findAll(search, userId);
        List<ServiceCarRecordExcelDownload> list = new ArrayList<>();
        if (data.list().isEmpty()) return list;

        for (ServiceCarRecordRow row : data.list()) {
            ServiceCarRecordExcelDownload excel = new ServiceCarRecordExcelDownload();
            excel.setUseDateNm(row.getUseDateNm());
            excel.setDeptName(row.getDeptName());
            excel.setKorName(row.getKorName());
            excel.setBeforePanelKm(row.getBeforePanelKm());
            excel.setAfterPanelKm(row.getAfterPanelKm());
            excel.setDrivingKm(row.getDrivingKm());
            excel.setWorkKm(row.getWorkKm());
            excel.setCompanyWorkKm(row.getCompanyWorkKm());
            excel.setPersonalWorkKm(row.getPersonalWorkKm());
            excel.setChargeKwh(row.getChargeKwh());
            excel.setRemark(row.getRemark());
            list.add(excel);
        }

        ServiceCarRecordSum sum = data.sum();
        ServiceCarRecordExcelDownload total = new ServiceCarRecordExcelDownload();
        total.setUseDateNm("합계");
        total.setDrivingKm(sum.getDrivingSum());
        total.setWorkKm(sum.getWorkKmSum());
        total.setCompanyWorkKm(sum.getCompanyWorkKmSum());
        total.setPersonalWorkKm(sum.getPersonalWorkKmSum());
        total.setChargeKwh(sum.getChargeSum());
        total.setRemark("업무용 사용거리 " + sum.getWorkSum().toPlainString() + "km, 업무사용비율 " + sum.getWorkRate().toPlainString() + "%");
        list.add(total);
        return list;
    }

    // 로그인한 사람의 배정 한 건. 다른 사람의 배정이거나 없으면 권한 오류
    @Transactional(readOnly = true)
    public ServiceCarMember findMemberByIdx(Long memberIdx, String userId) {

        List<ServiceCarMember> carMemberList = serviceCarRecordMapper.findMemberList(userId);
        return carMemberList.stream()
                .filter(m -> m.getIdx().equals(memberIdx)).findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCode.SERVICE_CAR_NOT_AUTH));
    }

    // 입력 팝업에 보여 줄 하루치 기록. 아직 없으면 거리가 0 인 새 기록. 입력할 수 없는 날이면 오류
    @Transactional(readOnly = true)
    public ServiceCarRecord findByUseDate(ServiceCarMember member, String useDate) {
        checkUseDate(member, useDate);

        List<ServiceCarRecord> saved = serviceCarRecordMapper.findAll(member, useDate, useDate);
        ServiceCarRecord record = saved.isEmpty() ? new ServiceCarRecord() : saved.get(0);
        record.setMemberIdx(member.getIdx());
        record.setUseDate(useDate);
        fillZero(record);
        return record;
    }

    // 저장. 그 날의 기록이 있으면 고치고 없으면 등록한다
    @Transactional
    public void save(ServiceCarRecord param, String userId) {
        ServiceCarMember member = findMemberByIdx(param.getMemberIdx(), userId);

        checkUseDate(member, param.getUseDate());
        insert(param, member);
    }

    // 엑셀 업로드 (CS Webtool 과 같은 처리). 맞는 행은 저장하고, 저장하지 못한 행의 안내 문구를 돌려준다.
    // 차량번호로 내 배정을 찾고(여러 번 배정받았으면 가장 최근 배정), 같은 날이 두 번 있으면 뒤의 행이 남는다
    @Transactional
    public List<String> excelUpload(List<ServiceCarRecordExcelUpload> list, String userId) {
        List<ServiceCarMember> memberList = serviceCarRecordMapper.findMemberList(userId);
        List<String> errors = new ArrayList<>();

        for (ServiceCarRecordExcelUpload row : list) {
            String useDate = StringUtil.trim(row.getUseDate());
            String carNum = StringUtil.trim(row.getCarNum());
            String label = useDate + " " + carNum + " ";

            ServiceCarMember member = memberList.stream().filter(m -> carNum.equals(StringUtil.trim(m.getCarNum())))
                    .max(Comparator.comparing(ServiceCarMember::getAssgnNo)).orElse(null);

            if (member == null) {
                errors.add(label + ErrorCode.SERVICE_CAR_NOT_AUTH.getText());
                continue;
            }
            if (!DateUtil.isDate(useDate) || !isInPeriod(member, useDate) || !isEditable(member, useDate)) {
                errors.add(label + ErrorCode.SERVICE_CAR_RECORD_NOT_PERIOD.getText());
                continue;
            }
            // DB 에 넣을 수 없는 값과 음수는 입력 팝업과 같이 거른다
            if (Stream.of(row.getBeforePanelKm(), row.getWorkKm(), row.getCompanyWorkKm(), row.getPersonalWorkKm())
                    .anyMatch(km -> km != null && !(km >= 0 && km < MAX_KM))) {
                errors.add(label + "거리는 0 이상 8자리까지의 숫자로 입력하세요.");
                continue;
            }
            if (row.getChargeKwh() != null && !isCharge(row.getChargeKwh())) {
                errors.add(label + "전기차 충전량은 0 이상, 정수 8자리, 소수 2자리까지의 숫자로 입력하세요.");
                continue;
            }
            if (row.getRemark() != null && row.getRemark().length() > MAX_REMARK) {
                errors.add(label + "비고는 " + MAX_REMARK + "자까지 입력할 수 있습니다.");
                continue;
            }

            ServiceCarRecord record = new ServiceCarRecord();
            record.setUseDate(useDate);
            record.setBeforePanelKm(toKm(row.getBeforePanelKm()));
            record.setWorkKm(toKm(row.getWorkKm()));
            record.setCompanyWorkKm(toKm(row.getCompanyWorkKm()));
            record.setPersonalWorkKm(toKm(row.getPersonalWorkKm()));
            record.setChargeKwh(row.getChargeKwh() == null ? null : BigDecimal.valueOf(row.getChargeKwh()));
            record.setRemark(row.getRemark());
            insert(record, member);
        }
        return errors;
    }

    // 차량이 처음 배정된 날(첫 배정의 취득/개시일)인지. 이 날에만 입력 팝업에 주행 전 계기판 거리 칸이 나온다
    public boolean isFirstDay(ServiceCarMember member, String useDate) {
        return Boolean.TRUE.equals(member.getFirstAssgn()) && useDate.equals(member.getStartDate());
    }

    // 기간의 하루마다 한 줄 (기록이 없는 날 포함)
    private List<ServiceCarRecordRow> findRowList(ServiceCarMember member, String firstDate, String lastDate) {
        Map<String, ServiceCarRecord> records = serviceCarRecordMapper.findAll(member, firstDate, lastDate).stream()
                .collect(Collectors.toMap(ServiceCarRecord::getUseDate, Function.identity()));
        List<ServiceCarRecordRow> list = new ArrayList<>();
        // 첫 줄의 주행 후 거리: 그 날까지 이 차량의 누적 거리. 다음 줄부터는 앞줄에 주행거리를 더한다
        BigDecimal panelKm = null;

        for (LocalDate date = DateUtil.toDate(firstDate); !date.isAfter(DateUtil.toDate(lastDate)); date = date.plusDays(1)) {
            String useDate = DateUtil.toYmd(date);
            ServiceCarRecord record = records.getOrDefault(useDate, new ServiceCarRecord());
            BigDecimal drivingKm = nvl(record.getDrivingKm());

            if (panelKm == null) {
                BigDecimal totalKm = serviceCarRecordMapper.findPanelKm(member.getCarIdx(), useDate);
                panelKm = nvl(totalKm).subtract(drivingKm);
            }

            ServiceCarRecordRow row = new ServiceCarRecordRow();
            row.setUseDate(useDate);
            row.setUseDateNm(DateUtil.format(useDate, "yyyy.MM.dd (E)"));
            row.setDeptName(member.getDeptName());
            row.setKorName(member.getKorName());
            row.setBeforePanelKm(panelKm);
            panelKm = panelKm.add(drivingKm);
            row.setAfterPanelKm(panelKm);
            row.setDrivingKm(drivingKm);
            row.setWorkKm(record.getWorkKm());
            row.setCompanyWorkKm(record.getCompanyWorkKm());
            row.setPersonalWorkKm(record.getPersonalWorkKm());
            row.setChargeKwh(record.getChargeKwh());
            row.setRemark(record.getRemark());
            row.setEditable(isEditable(member, useDate));
            list.add(row);
        }
        return list;
    }

    // 주행거리를 계산해 저장한다. 주행 전 계기판 거리는 받은 값 그대로 저장한다 (없으면 0). 누적 거리에 더해지므로 보통 첫날에만 들어 있다
    private void insert(ServiceCarRecord record, ServiceCarMember member) {
        fillZero(record);
        record.setDrivingKm(record.getWorkKm().add(record.getCompanyWorkKm()).add(record.getPersonalWorkKm()));
        record.setRemark(StringUtil.blankToNull(record.getRemark()));
        record.setCarIdx(member.getCarIdx());
        record.setAssgnNo(member.getAssgnNo());
        record.setPernr(member.getPernr());
        record.setCreatedBy(member.getPernr());

        int result = serviceCarRecordMapper.insert(record);
        if (result == 0) throw new BusinessException(ErrorCode.SERVER_DB_UPDATE_ERROR);
    }

    // 실제 날짜이고, 배정 기간 안이고, 입력할 수 있는 날이어야 한다
    private static void checkUseDate(ServiceCarMember member, String useDate) {
        if (!DateUtil.isDate(useDate)) throw new BusinessException(ErrorCode.SERVICE_CAR_DATE_INVALID);
        if (!isInPeriod(member, useDate) || !isEditable(member, useDate)) {
            throw new BusinessException(ErrorCode.SERVICE_CAR_RECORD_NOT_PERIOD);
        }
    }

    // 배정 기간 (취득/개시일 ~ 처분/종료일) 안인지. 종료일이 없으면 시작일만 본다
    private static boolean isInPeriod(ServiceCarMember member, String useDate) {
        if (StringUtil.blankToNull(member.getStartDate()) == null || useDate.compareTo(member.getStartDate()) < 0) return false;
        return StringUtil.blankToNull(member.getEndDate()) == null || useDate.compareTo(member.getEndDate()) <= 0;
    }

    // 입력제한(1개월) 차량은 오늘 기준 1개월 전 ~ 1개월 후만, 미제한 차량은 모든 날을 입력할 수 있다
    private static boolean isEditable(ServiceCarMember member, String useDate) {
        if (Integer.valueOf(0).equals(member.getLimitYn())) return true;

        LocalDate today = LocalDate.now();
        return useDate.compareTo(DateUtil.toYmd(today.minusMonths(1))) >= 0 && useDate.compareTo(DateUtil.toYmd(today.plusMonths(1))) <= 0;
    }

    private static void fillZero(ServiceCarRecord record) {
        record.setBeforePanelKm(nvl(record.getBeforePanelKm()));
        record.setWorkKm(nvl(record.getWorkKm()));
        record.setCompanyWorkKm(nvl(record.getCompanyWorkKm()));
        record.setPersonalWorkKm(nvl(record.getPersonalWorkKm()));
    }

    private static BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    // 충전량(kWh)으로 저장할 수 있는 값인지 (입력 팝업과 같은 기준: 0 이상, 정수 8자리, 소수 2자리)
    private static boolean isCharge(double value) {
        return value >= 0 && value < MAX_KM && BigDecimal.valueOf(value).stripTrailingZeros().scale() <= 2;
    }

    private static BigDecimal toKm(Double value) {
        return value == null ? null : BigDecimal.valueOf(value);
    }
}
