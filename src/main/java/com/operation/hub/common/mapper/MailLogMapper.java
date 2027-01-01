package com.operation.hub.common.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.operation.hub.model.MailLog;

// 메일 발송 로그 (siemens_mail_log). SQL 은 mybatis/mapper/common/mailLogMapper.xml
@Mapper
public interface MailLogMapper {

    // 로그 등록 (idx 를 채운다)
    int insert(MailLog param);

    // 발송 결과 저장
    int update(MailLog param);
}
