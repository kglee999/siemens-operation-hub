-- Operation Hub 테이블 DDL (MySQL / MariaDB). DB: siemens_operation_hub
-- 실행: mysql -u <계정> -p siemens_operation_hub < table.sql

-- 사용자 관리
CREATE TABLE IF NOT EXISTS siemens_hr_data (
    idx                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '일련번호',
    pernr                VARCHAR(8)   NULL COMMENT '사번 (Personnel No)',
    gid                  VARCHAR(10)  NULL COMMENT 'gid',
    name                 VARCHAR(50)  NULL COMMENT '이름 영문',
    kor_name             VARCHAR(50)  NULL COMMENT '이름 한글명',
    company              VARCHAR(1)   NULL COMMENT '공통 코드 COMPANY',
    team                 VARCHAR(20)  NULL COMMENT 'SIEMENS_TEAM',
    region               VARCHAR(10)  NULL COMMENT 'SIEMENS_REGION',
    sub_region           VARCHAR(10)  NULL COMMENT 'SIEMENS_REGION',
    main_modality        VARCHAR(10)  NULL COMMENT 'SIEMENS_MODALITY',
    sub_modality         VARCHAR(10)  NULL COMMENT 'SIEMENS_MODALITY',
    role                 VARCHAR(1)   NULL COMMENT '공통 코드 ROLE',
    mobile               VARCHAR(50)  NULL COMMENT 'mobile',
    email                VARCHAR(100) NULL COMMENT '이메일',
    manager              BIGINT       NULL COMMENT '매니저 IDX ( HR_DATA idx )',
    access_level         VARCHAR(10)  NULL COMMENT '접근 권한',
    standby_yn           INT          NULL COMMENT '0: off, 1: on',
    standby_off_start_dt VARCHAR(8)   NULL COMMENT 'standby off 시작날짜',
    standby_off_end_dt   VARCHAR(8)   NULL COMMENT 'standby off 종료날짜',
    status               INT          NULL COMMENT '0: Hold, 1: on',
    passwd               VARCHAR(200) NULL COMMENT '패스워드 ( 임시 )',
    last_login_dt        DATETIME     NULL COMMENT '최종 로그인 일시',
    discarded            INT          NULL DEFAULT 0 COMMENT '1: 삭제',
    created_at           DATETIME     NULL COMMENT '등록일',
    created_by           VARCHAR(100) NULL COMMENT '등록자',
    updated_at           DATETIME     NULL COMMENT '수정일',
    updated_by           VARCHAR(100) NULL COMMENT '수정자',
    PRIMARY KEY (idx),
    KEY idx_hr_pernr (pernr, discarded),
    KEY idx_hr_kor_name (kor_name),
    KEY idx_hr_org (region, sub_region, main_modality),
    KEY idx_hr_manager (manager)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='사용자 관리';

-- 공통 코드
CREATE TABLE IF NOT EXISTS siemens_code (
    idx        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '일련번호',
    type       VARCHAR(40)  NOT NULL COMMENT '코드 타입',
    type_nm    VARCHAR(100) NOT NULL COMMENT '코드 타입명',
    code       VARCHAR(10)  NOT NULL COMMENT '코드',
    name       VARCHAR(100) NOT NULL COMMENT '코드명(한글)',
    sn         INT          NULL DEFAULT 0 COMMENT '정렬순서',
    use_yn     SMALLINT     NULL DEFAULT 1 COMMENT '사용여부',
    created_at DATETIME     NULL COMMENT '등록일',
    created_by VARCHAR(100) NULL COMMENT '등록자',
    updated_at DATETIME     NULL COMMENT '수정일',
    updated_by VARCHAR(100) NULL COMMENT '수정자',
    PRIMARY KEY (idx),
    KEY idx_code_code (code, use_yn)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='공통 코드';

-- PM/TS 관리
CREATE TABLE IF NOT EXISTS siemens_pmts (
    year       CHAR(4)      NOT NULL COMMENT '연도',
    month      CHAR(2)      NOT NULL COMMENT '월',
    hr_idx     BIGINT       NOT NULL COMMENT '등록자 IDX ( HR_DATA idx )',
    cse        VARCHAR(100) NULL COMMENT 'CSE 정보',
    pmts       CHAR(2)      NULL COMMENT 'PM, TS 구분',
    created_at DATETIME     NULL COMMENT '등록일',
    created_by VARCHAR(100) NULL COMMENT '등록자',
    PRIMARY KEY (year, month, hr_idx)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='PM/TS 관리';
