
-- 사용자 관리
CREATE TABLE IF NOT EXISTS op_siemens_hr_data (
    idx                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '일련번호',
    pernr                VARCHAR(8)   NULL COMMENT '사번 (Personnel No)',
    gid                  VARCHAR(10)  NULL COMMENT 'gid',
    name                 VARCHAR(50)  NULL COMMENT '이름 영문',
    kor_name             VARCHAR(50)  NULL COMMENT '이름 한글명',
    company              VARCHAR(1)   NULL COMMENT '공통 코드 COMPANY',
    team                 VARCHAR(20)  NULL COMMENT 'TEAM (OperationType.TEAM)',
    region               VARCHAR(10)  NULL COMMENT 'REGION (OperationType.REGION)',
    sub_region           VARCHAR(10)  NULL COMMENT 'SUB REGION (OperationType.SUB_REGION)',
    main_modality        VARCHAR(10)  NULL COMMENT 'MAIN MODALITY (OperationType.MODALITY)',
    sub_modality         VARCHAR(10)  NULL COMMENT 'SUB MODALITY (OperationType.MODALITY)',
    role                 VARCHAR(1)   NULL COMMENT '공통 코드 ROLE',
    mobile               VARCHAR(50)  NULL COMMENT 'mobile',
    email                VARCHAR(100) NULL COMMENT '이메일',
    manager              BIGINT       NULL COMMENT '매니저 IDX ( HR_DATA idx )',
    access_level         VARCHAR(10)  NULL COMMENT '접근 권한',
    standby_yn           INT          NULL COMMENT '0: off, 1: on',
    standby_off_start_dt VARCHAR(8)   NULL COMMENT 'standby off 시작날짜',
    standby_off_end_dt   VARCHAR(8)   NULL COMMENT 'standby off 종료날짜',
    status               INT          NULL COMMENT '0: Hold, 1: on',
    discarded            INT          DEFAULT 0 COMMENT '1: 삭제',
    created_at           DATETIME     NULL COMMENT '등록일',
    created_by           VARCHAR(100) NULL COMMENT '등록자',
    updated_at           DATETIME     NULL COMMENT '수정일',
    updated_by           VARCHAR(100) NULL COMMENT '수정자',
    PRIMARY KEY (idx)
    ) COMMENT='사용자 관리';

CREATE INDEX IF NOT EXISTS idx_hr_pernr ON op_siemens_hr_data (pernr, discarded);
CREATE INDEX IF NOT EXISTS idx_hr_kor_name ON op_siemens_hr_data (kor_name);
CREATE INDEX IF NOT EXISTS idx_hr_org ON op_siemens_hr_data (region, main_modality, sub_region);
CREATE INDEX IF NOT EXISTS idx_hr_manager ON op_siemens_hr_data (manager);