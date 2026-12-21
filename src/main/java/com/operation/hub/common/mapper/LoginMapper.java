package com.operation.hub.common.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.operation.hub.model.principal.LoginVO;

@Mapper
public interface LoginMapper {

    // 사용자 조회
    LoginVO findByPernr(String pernr);

    // 최종 로그인 일시 업데이트
    int updateLastLoginDt(String pernr);
}
