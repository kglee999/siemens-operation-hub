package com.operation.hub.domain.schedule.service;

import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.common.service.MailService;
import com.operation.hub.domain.schedule.mapper.NotificationMapper;
import com.operation.hub.domain.schedule.mapper.ScheduleMapper;
import com.operation.hub.domain.snowflake.mapper.EquipmentMapper;
import com.operation.hub.enums.ErrorCode;
import com.operation.hub.enums.HrType.TEAM;
import com.operation.hub.enums.MailType;
import com.operation.hub.enums.ScheduleType;
import com.operation.hub.enums.ScheduleType.SalesApproval;
import com.operation.hub.enums.ScheduleType.SearchType;
import com.operation.hub.enums.ScheduleType.WorkType;
import com.operation.hub.exception.BusinessException;
import com.operation.hub.model.Equipment;
import com.operation.hub.model.Notification;
import com.operation.hub.model.Schedule;
import com.operation.hub.model.ScheduleList;
import com.operation.hub.util.DateUtil;
import com.operation.hub.util.StringUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 스케쥴 관리 (siemens_schedule). My Schedule / Team Schedule 이 같이 쓴다.
 * 값 하나의 필수 여부 / 길이 / 허용 값은 Schedule 의 검증 애너테이션이 먼저 확인했고,
 * 여러 항목이 얽힌 것(기간 / 시간 / 팀별 Service / Service 별 항목)은 Schedule.validate() 가 확인한다.
 * 받지 않은 항목의 기본값은 Schedule.applyDefaults() 가 채운다.
 */
@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final ScheduleMapper scheduleMapper;
    private final EquipmentMapper equipmentMapper;
    private final NotificationMapper notificationMapper;
    private final MailService mailService;
    private final MessageSource messageSource;

    // On Call 장비 노티 발행 메일의 받는 사람, 참조
    @Value("${siemens.operation.on-call-noti-send.to}")
    private String[] onCallNotiTo;
    @Value("${siemens.operation.on-call-noti-send.cc}")
    private String[] onCallNotiCc;

    // 스케쥴 월별 조회
    @Transactional(readOnly = true)
    public List<ScheduleList> findAllByMonth(String year, String month, LoginVO loginVO) {
        return scheduleMapper.findAllByMonth(loginVO.getIdx(), year, month);
    }

    // 등록 팝업의 기본값. date (yyyyMMdd) 는 달력에서 누른 날짜 (없거나 날짜가 아니면 비워 둔다). 스케쥴을 등록하지 않는 팀이면 오류
    public Schedule newMy(String date, LoginVO loginVO) {
        if (ScheduleType.formTeam(loginVO.getTeam()) == null) throw new BusinessException(ErrorCode.SCHEDULE_TEAM_NOT_ALLOWED);

        Schedule schedule = new Schedule();
        schedule.setTeam(loginVO.getTeam());
        schedule.setWorkType(WorkType.SERVICE.getCode());
        if (DateUtil.isDate(date)) {
            schedule.setStartDate(date);
            schedule.setEndDate(date);
        }
        return schedule;
    }

    // 수정할 My Schedule 한 건. 본인의 것이고 잠금 처리되지 않은 것만
    @Transactional(readOnly = true)
    public Schedule findMyByIdx(Long idx, LoginVO loginVO) {
        return findEditable(idx, loginVO);
    }

    // My Schedule 등록: 담당자 / 팀 / Region / Modality 는 로그인 사용자
    @Transactional
    public void insertMy(Schedule param, LoginVO loginVO) {
        param.setIdx(null);
        param.setHrIdx(loginVO.getIdx());
        param.setAdminHrIdx(null);
        param.setTeam(loginVO.getTeam());
        param.setRegion(loginVO.getRegion());
        param.setMainModality(loginVO.getMainModality());
        param.setCreateType(ScheduleType.CreateType.MY_SCHEDULE.getCode());

        // 필드값 유효성 검사
        param.validate();

        // default 값 채움
        WorkType workType = WorkType.of(param.getWorkType());
        ScheduleType.ServiceItem serviceItem = ScheduleType.findService(param.getTeam(), param.getService());
        fillEquipment(param, null, serviceItem);
        param.applyDefaults(workType, serviceItem);
        fillNoti(param, null);

        param.setCreatedBy(loginVO.getPernr());
        param.setUpdatedBy(loginVO.getPernr());

        int result = scheduleMapper.insert(param);
        if (result == 0) throw new BusinessException(ErrorCode.SERVER_DB_UPDATE_ERROR);

        // 메일은 등록할 때만 보낸다 (수정은 보내지 않는다)
        sendOnCallNotiMail(param, serviceItem, loginVO);
    }

    // My Schedule 수정: 담당자 / 팀 / 등록 타입은 등록할 때의 값 그대로
    @Transactional
    public void updateMy(Schedule param, LoginVO loginVO) {
        Schedule saved = findEditable(param.getIdx(), loginVO);
        param.setHrIdx(saved.getHrIdx());
        param.setTeam(saved.getTeam());

        // 필드값 유효성 검사
        param.validate();

        // default 값 채움
        WorkType workType = WorkType.of(param.getWorkType());
        ScheduleType.ServiceItem serviceItem = ScheduleType.findService(param.getTeam(), param.getService());
        fillEquipment(param, saved, serviceItem);
        param.applyDefaults(workType, serviceItem);
        fillNoti(param, saved);

        param.setUpdatedBy(loginVO.getPernr());

        int result = scheduleMapper.update(param);
        if (result == 0) throw new BusinessException(ErrorCode.SERVER_DB_UPDATE_ERROR);
    }

    // My Schedule 삭제 (discarded = 1)
    @Transactional
    public void deleteMy(Long idx, LoginVO loginVO) {
        Schedule saved = findEditable(idx, loginVO);

        int result = scheduleMapper.delete(saved.getIdx(), saved.getHrIdx(), loginVO.getPernr());
        if (result == 0) throw new BusinessException(ErrorCode.SERVER_DB_UPDATE_ERROR);
    }

    // 장비 정보: 장비번호로 siemens_main_db_cfrm 을 조회해 채운다 (직접 입력하는 Dummy 와 장비가 없는 스케쥴은 제외).
    // 수정에서 장비를 바꾸지 않았으면 등록할 때의 값을 그대로 둔다. saved 는 저장된 스케쥴 (등록이면 null)
    private void fillEquipment(Schedule param, Schedule saved, ScheduleType.ServiceItem serviceItem) {
        if (WorkType.of(param.getWorkType()) != WorkType.SERVICE) return;
        if (serviceItem.getFormOption().getContractRule() == null) return;
        if (SearchType.DUMMY.name().equals(param.getSearchType())) return;

        if (saved != null && param.getEquipmentNo().equals(saved.getEquipmentNo())) {
            param.setEquipmentName(saved.getEquipmentName());
            param.setHospitalName(saved.getHospitalName());
            param.setContractStatus(saved.getContractStatus());
            param.setSsm(saved.getSsm());
            return;
        }

        Equipment equipment = equipmentMapper.findByEquipmentNo(param.getEquipmentNo());
        if (equipment == null) throw new BusinessException(ErrorCode.SCHEDULE_EQUIPMENT_REQUIRED);
        param.setEquipmentName(equipment.getEquipmentName());
        param.setHospitalName(equipment.getEndUserFlocKr());
        param.setContractStatus(equipment.getContractStatus());
        param.setSsm(equipment.getSsm());
        param.setFuncLoc(equipment.getFuncLoc());
    }

    // 노티 정보: 노티 번호로 siemens_p58_viqmel 을 조회해 Description / Creation Date 를 채운다. 없는 번호면 비운다.
    // 수정에서 번호를 바꾸지 않았으면 등록할 때의 값을 그대로 둔다 (그 사이 노티 데이터에서 삭제됐어도 남는다)
    private void fillNoti(Schedule param, Schedule saved) {
        param.setDescription(null);
        param.setNotiCreationDate(null);
        if (!StringUtils.hasText(param.getNotiNo())) return;

        boolean isSameNoti = saved != null && param.getNotiNo().equals(saved.getNotiNo());
        if (isSameNoti && saved.getNotiCreationDate() != null) {
            param.setDescription(saved.getDescription());
            param.setNotiCreationDate(saved.getNotiCreationDate());
            return;
        }

        Notification notification = notificationMapper.findByNotificationNo(param.getNotiNo());
        if (notification == null) return;
        param.setDescription(StringUtil.cut(notification.getDescription(), 200));
        param.setNotiCreationDate(notification.getCreationDate());
    }

    // On Call 장비 노티 발행 메일: CS Sales 승인이면 안내, 미승인이면 승인 요청. 승인 대상이 아니면 (0: 미선택) 보내지 않는다.
    // 발송은 비동기라 실패해도 등록은 그대로다 (MailService 가 siemens_mail_log 에 결과를 남긴다)
    private void sendOnCallNotiMail(Schedule param, ScheduleType.ServiceItem serviceItem, LoginVO loginVO) {
        boolean isApproved = SalesApproval.APPROVED.is(param.getCsSalesApprovalYn());
        boolean isNotApproved = SalesApproval.NOT_APPROVED.is(param.getCsSalesApprovalYn());
        if (!isApproved && !isNotApproved) return;

        // 메일 종류: 승인 / 미승인, 그리고 APP 은 표에 Service 항목이 없는 것
        boolean isApp = ScheduleType.formTeam(param.getTeam()) == TEAM.APP;
        MailType mailType;
        if (isApproved) {
            mailType = isApp ? MailType.ON_CALL_NOTI_INFORM_APP : MailType.ON_CALL_NOTI_INFORM;
        } else {
            mailType = isApp ? MailType.ON_CALL_NOTI_REQUEST_APP : MailType.ON_CALL_NOTI_REQUEST;
        }

        // 본문 문장: messages.properties 의 Service 별 문구
        String contentKey = (isApproved ? "mail.on.call.noti.inform.content." : "mail.on.call.noti.request.content.") + serviceItem.getCode();
        String content = messageSource.getMessage(contentKey, null, "", Locale.KOREAN);

        // 넣은 순서대로 바꾸므로 content 가 먼저여야 문장 안의 #{hospitalName} 같은 값도 바뀐다
        Map<String, String> mailParam = new LinkedHashMap<>();
        mailParam.put("content", content);
        mailParam.put("ssm", param.getSsm());
        mailParam.put("date", param.getPeriodText());
        mailParam.put("korName", loginVO.getKorName());
        mailParam.put("service", serviceItem.getName());
        mailParam.put("hospitalName", param.getHospitalName());
        mailParam.put("equipmentName", param.getEquipmentName());
        mailParam.put("funcLoc", param.getFuncLoc());
        mailParam.put("contractStatus", param.getContractStatus());
        mailParam.put("salesApproval", isApproved ? param.getCsSalesName() : SalesApproval.NOT_APPROVED.getName());
        mailParam.put("description", param.getMailDescription());

        // 참조: 등록한 사람 + 설정한 주소
        List<String> cc = new ArrayList<>(List.of(onCallNotiCc));
        if (StringUtils.hasText(loginVO.getEmail())) cc.add(0, loginVO.getEmail());

        mailService.sendEmail(mailType, mailParam, onCallNotiTo, cc.toArray(new String[0]), param.getIdx(), loginVO.getPernr());
    }

    // 로그인 사용자가 수정 / 삭제할 수 있는 스케쥴. 없거나 다른 사람의 것이면 DATA_NOT_FOUND
    private Schedule findEditable(Long idx, LoginVO loginVO) {
        Schedule schedule = scheduleMapper.findByIdx(idx);
        if (schedule == null || !schedule.getHrIdx().equals(loginVO.getIdx())) throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        if (schedule.isLocked()) throw new BusinessException(ErrorCode.SCHEDULE_LOCKED);
        if (ScheduleType.formTeam(schedule.getTeam()) == null) throw new BusinessException(ErrorCode.SCHEDULE_TEAM_NOT_ALLOWED);
        return schedule;
    }
}
