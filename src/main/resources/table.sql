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
    status               INT          NULL COMMENT '0: Hold, 1: on (사용 등록신청을 하면 0, 승인되면 1)',
    status_hr_idx        BIGINT       NULL COMMENT '사용 승인자',
    status_update_dt     TIMESTAMP    NULL COMMENT '사용 승인 시간',
    car_admin_yn         INT          NULL DEFAULT 0 COMMENT '운행기록부 관리자 여부 0: N, 1: Y',
    passwd              VARCHAR(200) NULL COMMENT '패스워드 ( 임시 )',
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
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='사용자 관리';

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
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='공통 코드';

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
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='PM/TS 관리';

-- 장비정보 SOURCE (Snowflake 수신 원본)
CREATE TABLE IF NOT EXISTS siemens_main_db_source (
    equipment_no      VARCHAR(20)  NOT NULL COMMENT 'Equipment No',
    equipment_name    VARCHAR(200) NOT NULL COMMENT 'Equipment Name',
    serial_no         VARCHAR(20)  NOT NULL COMMENT 'Serial No',
    material_no       VARCHAR(10)  NOT NULL COMMENT 'Material No',
    country           VARCHAR(10)  NULL COMMENT 'Country',
    warr_start_date   VARCHAR(8)   NULL COMMENT 'Warr Start Date',
    warr_end_date     VARCHAR(8)   NULL COMMENT 'Warr End Date',
    warr_pm_qm_freq   VARCHAR(100) NULL COMMENT 'Warr PM/QM Freq',
    cse1              VARCHAR(40)  NULL COMMENT '1st CSE',
    cse1_no           VARCHAR(100) NULL COMMENT '1st CSE No',
    cse2              VARCHAR(40)  NULL COMMENT '2nd CSE',
    cse2_no           VARCHAR(100) NULL COMMENT '2nd CSE No',
    end_user_no       VARCHAR(10)  NULL COMMENT 'End User No',
    active            VARCHAR(10)  NULL COMMENT 'Active',
    service_by        VARCHAR(100) NULL COMMENT 'Service by',
    application_by    VARCHAR(10)  NULL COMMENT 'Application By',
    application_type  VARCHAR(20)  NULL COMMENT 'Application Type',
    area              VARCHAR(50)  NULL COMMENT 'Area',
    func_loc          VARCHAR(10)  NULL COMMENT 'Functional Location',
    bl                VARCHAR(10)  NULL COMMENT 'BL',
    bl_sub            VARCHAR(2)   NULL COMMENT 'BL sub',
    cs_region         VARCHAR(2)   NULL COMMENT 'CS Region',
    contract_status   VARCHAR(20)  NULL COMMENT 'Contract Status',
    contract_type1    VARCHAR(20)  NULL COMMENT 'Contract Type 1',
    end_user_floc     VARCHAR(100) NULL COMMENT 'End User FLOC',
    end_user_floc_kr  VARCHAR(100) NULL COMMENT 'End User FLOC KR',
    eos_date          VARCHAR(30)  NULL COMMENT 'EOS Date',
    iso_in_house_demo VARCHAR(10)  NULL COMMENT 'ISO/In-House/Demo',
    inst_noti_ihot    VARCHAR(50)  NULL COMMENT 'Inst Noti_IHOT',
    inst_noti_sint    VARCHAR(50)  NULL COMMENT 'Inst Noti_SINT',
    mc_pm_qm_freq     VARCHAR(100) NULL COMMENT 'MC PM/QM Freq',
    maint_start_date  VARCHAR(8)   NULL COMMENT 'Maint Start Date',
    maint_end_date    VARCHAR(8)   NULL COMMENT 'Maint End Date',
    project_no        VARCHAR(50)  NULL COMMENT 'Project No',
    ssm               VARCHAR(10)  NULL COMMENT 'SSM',
    vip               CHAR(1)      NULL COMMENT 'VIP',
    srs_connection_level VARCHAR(50) NULL COMMENT 'SRS Connection Level',
    created_at        DATETIME     NULL COMMENT '등록일',
    created_by        VARCHAR(100) NULL COMMENT '등록자'
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='장비정보';

-- 장비정보 CFRM (SOURCE 를 확정 반영한 장비정보)
CREATE TABLE IF NOT EXISTS siemens_main_db_cfrm (
    equipment_no      VARCHAR(20)  NOT NULL COMMENT 'Equipment No',
    equipment_name    VARCHAR(200) NOT NULL COMMENT 'Equipment Name',
    serial_no         VARCHAR(20)  NOT NULL COMMENT 'Serial No',
    material_no       VARCHAR(10)  NOT NULL COMMENT 'Material No',
    country           VARCHAR(10)  NULL COMMENT 'Country',
    warr_start_date   VARCHAR(8)   NULL COMMENT 'Warr Start Date',
    warr_end_date     VARCHAR(8)   NULL COMMENT 'Warr End Date',
    warr_pm_qm_freq   VARCHAR(100) NULL COMMENT 'Warr PM/QM Freq',
    cse1              VARCHAR(40)  NULL COMMENT '1st CSE',
    cse1_no           VARCHAR(100) NULL COMMENT '1st CSE No',
    cse2              VARCHAR(40)  NULL COMMENT '2nd CSE',
    cse2_no           VARCHAR(100) NULL COMMENT '2nd CSE No',
    end_user_no       VARCHAR(10)  NULL COMMENT 'End User No',
    active            VARCHAR(10)  NULL COMMENT 'Active',
    service_by        VARCHAR(100) NULL COMMENT 'Service by',
    application_by    VARCHAR(10)  NULL COMMENT 'Application By',
    application_type  VARCHAR(20)  NULL COMMENT 'Application Type',
    area              VARCHAR(50)  NULL COMMENT 'Area',
    func_loc          VARCHAR(10)  NULL COMMENT 'Functional Location',
    bl                VARCHAR(10)  NULL COMMENT 'BL',
    bl_sub            VARCHAR(2)   NULL COMMENT 'BL sub',
    cs_region         VARCHAR(2)   NULL COMMENT 'CS Region',
    contract_status   VARCHAR(20)  NULL COMMENT 'Contract Status',
    contract_type1    VARCHAR(20)  NULL COMMENT 'Contract Type 1',
    end_user_floc     VARCHAR(100) NULL COMMENT 'End User FLOC',
    end_user_floc_kr  VARCHAR(100) NULL COMMENT 'End User FLOC KR',
    eos_date          VARCHAR(30)  NULL COMMENT 'EOS Date',
    iso_in_house_demo VARCHAR(10)  NULL COMMENT 'ISO/In-House/Demo',
    inst_noti_ihot    VARCHAR(50)  NULL COMMENT 'Inst Noti_IHOT',
    inst_noti_sint    VARCHAR(50)  NULL COMMENT 'Inst Noti_SINT',
    mc_pm_qm_freq     VARCHAR(100) NULL COMMENT 'MC PM/QM Freq',
    maint_start_date  VARCHAR(8)   NULL COMMENT 'Maint Start Date',
    maint_end_date    VARCHAR(8)   NULL COMMENT 'Maint End Date',
    project_no        VARCHAR(50)  NULL COMMENT 'Project No',
    ssm               VARCHAR(10)  NULL COMMENT 'SSM',
    vip               CHAR(1)      NULL COMMENT 'VIP',
    srs_connection_level VARCHAR(50) NULL COMMENT 'SRS Connection Level',
    created_at        DATETIME     NULL COMMENT '등록일',
    created_by        VARCHAR(100) NULL COMMENT '등록자',
    updated_at        DATETIME     NULL COMMENT '수정일',
    updated_by        VARCHAR(100) NULL COMMENT '수정자',
    PRIMARY KEY (equipment_no),
    KEY idx_cfrm_serial (serial_no),
    KEY idx_cfrm_func_loc (func_loc)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='장비정보 CFRM';

-- 신규 작업 체크 (Snowflake 수신 -> 장비정보 CFRM 반영 작업의 수행 여부)
CREATE TABLE IF NOT EXISTS siemens_batch_job (
    idx        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '일련번호',
    type       VARCHAR(20)  NULL COMMENT 'SNOW_FLAKE : 장비정보, CATS_DB : 52시간 CATSDB',
    start_date VARCHAR(8)   NULL COMMENT '데이터 시작일자 (YYYYMMDD, CATS_DB 만)',
    end_date   VARCHAR(8)   NULL COMMENT '데이터 종료일자 (YYYYMMDD, CATS_DB 만)',
    processed  INT          NULL DEFAULT 0 COMMENT '1: 진행완료, 0: 진행전',
    created_at DATETIME     NULL COMMENT '등록일',
    created_by VARCHAR(100) NULL COMMENT '등록자',
    PRIMARY KEY (idx),
    KEY idx_batch_job_type_processed (type, processed)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='신규 작업 체크 테이블';

-- 변경 정보 확인 (siemens_main_db_cfrm 수정 내용을 컬럼 단위로 기록)
CREATE TABLE IF NOT EXISTS siemens_main_db_change_log (
    idx          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '일련 번호',
    equipment_no VARCHAR(20)  NOT NULL COMMENT '변경된 장비번호',
    column_name  VARCHAR(100) NULL COMMENT '변경 컬럼 명칭',
    old_value    TEXT         NULL COMMENT '이전 값',
    new_value    TEXT         NULL COMMENT '신규 값',
    source       VARCHAR(30)  NULL COMMENT '변경 경로',
    created_at   DATETIME     NULL COMMENT '등록일',
    created_by   VARCHAR(100) NULL COMMENT '등록자',
    PRIMARY KEY (idx),
    KEY idx_change_log_equipment (equipment_no, created_at)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='변경 정보 확인 테이블';

-- 삭제 장비 저장 (같은 장비가 여러 번 삭제될 수 있어 equipment_no 는 PK 가 아님)
CREATE TABLE IF NOT EXISTS siemens_main_db_cfrm_del (
    idx               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '일련번호',
    equipment_no      VARCHAR(20)  NOT NULL COMMENT 'Equipment No',
    equipment_name    VARCHAR(200) NOT NULL COMMENT 'Equipment Name',
    serial_no         VARCHAR(20)  NOT NULL COMMENT 'Serial No',
    material_no       VARCHAR(10)  NOT NULL COMMENT 'Material No',
    country           VARCHAR(10)  NULL COMMENT 'Country',
    warr_start_date   VARCHAR(8)   NULL COMMENT 'Warr Start Date',
    warr_end_date     VARCHAR(8)   NULL COMMENT 'Warr End Date',
    warr_pm_qm_freq   VARCHAR(100) NULL COMMENT 'Warr PM/QM Freq',
    cse1              VARCHAR(40)  NULL COMMENT '1st CSE',
    cse1_no           VARCHAR(100) NULL COMMENT '1st CSE No',
    cse2              VARCHAR(40)  NULL COMMENT '2nd CSE',
    cse2_no           VARCHAR(100) NULL COMMENT '2nd CSE No',
    end_user_no       VARCHAR(10)  NULL COMMENT 'End User No',
    active            VARCHAR(10)  NULL COMMENT 'Active',
    service_by        VARCHAR(100) NULL COMMENT 'Service by',
    application_by    VARCHAR(10)  NULL COMMENT 'Application By',
    application_type  VARCHAR(20)  NULL COMMENT 'Application Type',
    area              VARCHAR(50)  NULL COMMENT 'Area',
    func_loc          VARCHAR(10)  NULL COMMENT 'Functional Location',
    bl                VARCHAR(10)  NULL COMMENT 'BL',
    bl_sub            VARCHAR(2)   NULL COMMENT 'BL sub',
    cs_region         VARCHAR(2)   NULL COMMENT 'CS Region',
    contract_status   VARCHAR(20)  NULL COMMENT 'Contract Status',
    contract_type1    VARCHAR(20)  NULL COMMENT 'Contract Type 1',
    end_user_floc     VARCHAR(100) NULL COMMENT 'End User FLOC',
    end_user_floc_kr  VARCHAR(100) NULL COMMENT 'End User FLOC KR',
    eos_date          VARCHAR(30)  NULL COMMENT 'EOS Date',
    iso_in_house_demo VARCHAR(10)  NULL COMMENT 'ISO/In-House/Demo',
    inst_noti_ihot    VARCHAR(50)  NULL COMMENT 'Inst Noti_IHOT',
    inst_noti_sint    VARCHAR(50)  NULL COMMENT 'Inst Noti_SINT',
    mc_pm_qm_freq     VARCHAR(100) NULL COMMENT 'MC PM/QM Freq',
    maint_start_date  VARCHAR(8)   NULL COMMENT 'Maint Start Date',
    maint_end_date    VARCHAR(8)   NULL COMMENT 'Maint End Date',
    project_no        VARCHAR(50)  NULL COMMENT 'Project No',
    ssm               VARCHAR(10)  NULL COMMENT 'SSM',
    vip               CHAR(1)      NULL COMMENT 'VIP',
    srs_connection_level VARCHAR(50) NULL COMMENT 'SRS Connection Level',
    deleted_at        DATETIME     NULL COMMENT '삭제일',
    deleted_by        VARCHAR(100) NULL COMMENT '삭제자',
    PRIMARY KEY (idx),
    KEY idx_cfrm_del_equipment (equipment_no)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='삭제 장비 저장 테이블';

-- 724 엔지니어 배정 타입 (날짜 / 지역 / 모달리티별 DISPATCH 타입)
CREATE TABLE IF NOT EXISTS siemens_dispatch_type (
    date          VARCHAR(8)   NOT NULL COMMENT '배정 날짜',
    region        VARCHAR(10)  NOT NULL COMMENT 'SIEMENS_REGION',
    sub_region    VARCHAR(10)  NOT NULL DEFAULT '' COMMENT 'SIEMENS_REGION (없으면 빈 문자열)',
    main_modality VARCHAR(10)  NOT NULL COMMENT 'SIEMENS_MODALITY',
    dispatch_type VARCHAR(3)   NULL COMMENT '공통 코드 DISPATCH',
    sn            INT          NULL DEFAULT 0 COMMENT '정렬 순서',
    created_at    DATETIME     NULL COMMENT '등록일',
    created_by    VARCHAR(100) NULL COMMENT '등록자',
    updated_at    DATETIME     NULL COMMENT '수정일',
    updated_by    VARCHAR(100) NULL COMMENT '수정자',
    PRIMARY KEY (date, region, sub_region, main_modality)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='724 엔지니어 배정 타입';

-- 724 엔지니어 배정 ROTATION TYPE (날짜별 담당 엔지니어)
CREATE TABLE IF NOT EXISTS siemens_dispatch (
    date          VARCHAR(8)   NOT NULL COMMENT '배정 날짜',
    region        VARCHAR(10)  NOT NULL COMMENT 'SIEMENS_REGION',
    sub_region    VARCHAR(10)  NOT NULL DEFAULT '' COMMENT 'SIEMENS_REGION (없으면 빈 문자열)',
    main_modality VARCHAR(10)  NOT NULL COMMENT 'SIEMENS_MODALITY',
    pernr         VARCHAR(8)   NOT NULL COMMENT '사번',
    name          VARCHAR(50)  NULL COMMENT '영문 이름',
    kor_name      VARCHAR(50)  NULL COMMENT '한글 이름',
    sn            INT          NULL DEFAULT 0 COMMENT '정렬 순서',
    created_at    DATETIME     NULL COMMENT '등록일',
    created_by    VARCHAR(100) NULL COMMENT '등록자',
    PRIMARY KEY (date, region, sub_region, main_modality, pernr),
    KEY idx_dispatch_pernr (pernr)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='724 엔지니어 배정 ROTATION TYPE';

-- 724 엔지니어 DISPATCH HISTORY
CREATE TABLE IF NOT EXISTS siemens_dispatch_history (
    idx            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '일련번호',
    date           VARCHAR(8)   NULL COMMENT '일자 (yyyyMMdd)',
    equipment_no   VARCHAR(20)  NULL COMMENT '장비번호',
    bl             VARCHAR(10)  NULL COMMENT 'BL',
    hospital_name  VARCHAR(100) NULL COMMENT '병원명',
    equipment_name VARCHAR(100) NULL COMMENT '장비명',
    func_loc       VARCHAR(50)  NULL COMMENT 'Functional Location',
    serial_no      VARCHAR(50)  NULL COMMENT 'Serial No',
    seq            INT          NOT NULL COMMENT '엔지니어 저장시 순번',
    pernr          VARCHAR(8)   NULL COMMENT '사번',
    cse_name       VARCHAR(50)  NULL COMMENT 'CSE 이름',
    w_hour         VARCHAR(20)  NULL DEFAULT '0.0' COMMENT '근무시간',
    e_hour         VARCHAR(20)  NULL DEFAULT '0.0' COMMENT '연장근무시간',
    service_noti   VARCHAR(20)  NULL COMMENT 'Service(Noti)',
    dispatch       VARCHAR(20)  NULL COMMENT 'DISPATCH',
    reason         TEXT         NULL COMMENT '사유',
    remark         TEXT         NULL COMMENT '비고',
    discarded      INT          NULL DEFAULT 0 COMMENT '1: 삭제',
    created_at     DATETIME     NULL COMMENT '등록일',
    created_by     VARCHAR(100) NULL COMMENT '등록자',
    updated_at     DATETIME     NULL COMMENT '수정일',
    updated_by     VARCHAR(100) NULL COMMENT '수정자',
    deleted_at     DATETIME     NULL COMMENT '삭제일',
    deleted_by     VARCHAR(100) NULL COMMENT '삭제자',
    PRIMARY KEY (idx),
    KEY idx_dispatch_history_date (date, discarded),
    KEY idx_dispatch_history_pernr (pernr, date),
    KEY idx_dispatch_history_serial (serial_no),
    KEY idx_dispatch_history_noti (service_noti, seq),
    KEY idx_dispatch_history_equipment (equipment_no)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='724 엔지니어 DISPATCH_HISTORY';

-- 724 엔지니어 당직 관리 (Responsible CSE): 날짜 / Region / Modality 별 당직 순번 (1 row = 순번 1명)
CREATE TABLE IF NOT EXISTS siemens_duty (
    duty_date     VARCHAR(8)   NOT NULL COMMENT '당직 날짜 (YYYYMMDD)',
    region        VARCHAR(10)  NOT NULL COMMENT 'REGION (OperationType.REGION : SG, RW)',
    main_modality VARCHAR(10)  NOT NULL COMMENT 'MODALITY (OperationType.MODALITY : CT)',
    duty_seq      INT          NOT NULL COMMENT '당직 순번 (1~10)',
    pernr         VARCHAR(8)   NOT NULL COMMENT '사번',
    name          VARCHAR(50)  NULL COMMENT '영문 이름',
    kor_name      VARCHAR(50)  NULL COMMENT '한글 이름',
    created_at    DATETIME     NULL COMMENT '등록일',
    created_by    VARCHAR(100) NULL COMMENT '등록자',
    PRIMARY KEY (duty_date, region, main_modality, duty_seq, pernr),
    KEY idx_duty_pernr (pernr)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='724 엔지니어 당직 관리 (Responsible CSE)';

-- 배치 로그 (예: Snowflake 장비정보 수신)
CREATE TABLE IF NOT EXISTS siemens_batch_log (
    idx            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '일련번호',
    batch_type     VARCHAR(30)   NULL COMMENT '배치 구분 (예: MAIN_DB_SOURCE)',
    status         VARCHAR(10)   NULL COMMENT '결과 (SUCCESS / FAIL)',
    started_at     DATETIME      NULL COMMENT '작업 시작시간',
    ended_at       DATETIME      NULL COMMENT '작업 종료시간',
    elapsed_ms     BIGINT        NULL COMMENT '소요시간(ms)',
    result_summary VARCHAR(1000) NULL COMMENT '작업별 처리 결과 요약 (수신/등록/수정/삭제 건수 등)',
    error_message  VARCHAR(500)  NULL COMMENT '실패 사유 등',
    message        VARCHAR(500)  NULL COMMENT '실패 사유 등',
    created_at     DATETIME      NULL COMMENT '등록일',
    created_by     VARCHAR(100)  NULL COMMENT '등록자 (수신 주체, 예: SNOWFLAKE)',
    PRIMARY KEY (idx),
    KEY idx_batch_log_type_started (batch_type, started_at)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='배치 로그 테이블';

-- 운행기록부 차량정보
CREATE TABLE IF NOT EXISTS siemens_service_car (
    idx                 INT          NOT NULL AUTO_INCREMENT COMMENT '차량아이디',
    car_num             VARCHAR(20)  NOT NULL COMMENT '차량번호',
    car_type            VARCHAR(50)  NOT NULL COMMENT '차종',
    owner               CHAR(1)      NOT NULL COMMENT '차량 소유 구분 : 회사 C, 개인 P',
    contract_start_date VARCHAR(8)   NULL COMMENT '계약시작날짜',
    contract_end_date   VARCHAR(8)   NULL COMMENT '계약종료날짜',
    limit_yn            INT          NULL DEFAULT 1 COMMENT '차량 등록 제한 여부 ( 제한 없으면 전체 날짜 등록 가능 )',
    discarded           INT          NULL DEFAULT 0 COMMENT '1: 삭제',
    created_at          DATETIME     NULL COMMENT '등록일',
    created_by          VARCHAR(100) NULL COMMENT '등록자',
    updated_at          DATETIME     NULL COMMENT '수정일',
    updated_by          VARCHAR(100) NULL COMMENT '수정자',
    deleted_at          DATETIME     NULL COMMENT '삭제일',
    deleted_by          VARCHAR(100) NULL COMMENT '삭제자',
    PRIMARY KEY (idx),
    KEY idx_service_car_num (car_num, discarded),
    KEY idx_service_car_contract (discarded, contract_start_date, contract_end_date)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='운행기록부 차량정보';

-- 운행기록부 맴버정보: 차량별 사용자 배정 이력 (assgn_no 는 전체에서 유일한 배정순번)
CREATE TABLE IF NOT EXISTS siemens_service_car_member (
    idx        INT          NOT NULL AUTO_INCREMENT COMMENT '일련번호',
    car_idx    INT          NOT NULL COMMENT '차량아이디',
    assgn_no   INT          NOT NULL COMMENT '배정순번',
    pernr      VARCHAR(8)   NULL COMMENT '사번 (Personnel No)',
    start_date VARCHAR(8)   NULL COMMENT '취득개시일',
    end_date   VARCHAR(8)   NULL COMMENT '처분종료일',
    discarded  INT          NULL DEFAULT 0 COMMENT '1: 삭제',
    created_at DATETIME     NULL COMMENT '등록일',
    created_by VARCHAR(100) NULL COMMENT '등록자',
    updated_at DATETIME     NULL COMMENT '수정일',
    updated_by VARCHAR(100) NULL COMMENT '수정자',
    deleted_at DATETIME     NULL COMMENT '삭제일',
    deleted_by VARCHAR(100) NULL COMMENT '삭제자',
    PRIMARY KEY (idx),
    UNIQUE KEY uk_service_car_member_assgn_no (assgn_no),
    KEY idx_service_car_member_car (car_idx, discarded),
    KEY idx_service_car_member_pernr (pernr, discarded, start_date, end_date)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='운행기록부 맴버정보';

-- 운행기록부: 일자 / 차량 / 배정순번 별 주행 기록
CREATE TABLE IF NOT EXISTS siemens_service_car_record (
    idx        INT           NOT NULL AUTO_INCREMENT COMMENT '일련번호',
    use_date   VARCHAR(8)    NOT NULL COMMENT '사용일자',
    car_idx    INT           NOT NULL COMMENT '차량아이디',
    assgn_no   INT           NOT NULL COMMENT '배정순번',
    pernr      VARCHAR(8)    NULL COMMENT '사번 (Personnel No)',
    b_panel_km DECIMAL(10,0) NULL DEFAULT 0 COMMENT '주행전 계기판의 거리',
    driving_km DECIMAL(10,0) NULL DEFAULT 0 COMMENT '주행거리',
    work_km    DECIMAL(10,0) NULL DEFAULT 0 COMMENT '출.퇴근용',
    c_work_km  DECIMAL(10,0) NULL DEFAULT 0 COMMENT '일반업무용',
    p_work_km  DECIMAL(10,0) NULL DEFAULT 0 COMMENT '개인업무용',
    charge_kwh DECIMAL(10,2) NULL COMMENT '전기차 충전량(kWh). 전기차만 입력',
    remark     VARCHAR(200)  NULL COMMENT '비고',
    discarded  INT           NULL DEFAULT 0 COMMENT '1: 삭제',
    created_at DATETIME      NULL COMMENT '등록일',
    created_by VARCHAR(100)  NULL COMMENT '등록자',
    updated_at DATETIME      NULL COMMENT '수정일',
    updated_by VARCHAR(100)  NULL COMMENT '수정자',
    deleted_at DATETIME      NULL COMMENT '삭제일',
    deleted_by VARCHAR(100)  NULL COMMENT '삭제자',
    PRIMARY KEY (idx),
    UNIQUE KEY uk_service_car_record (use_date, car_idx, assgn_no),
    KEY idx_service_car_record_car (car_idx, use_date),
    KEY idx_service_car_record_assgn (assgn_no, use_date),
    KEY idx_service_car_record_pernr (pernr, use_date)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='운행기록부';

-- 스케쥴 관리 (My Schedule / Team Schedule)
-- 설계서에 타입이 없던 컬럼(equipment_no ~ create_type 중 일부)은 CS Webtool SIMENS_SCHEDULE / siemens_main_db_cfrm 기준으로 정함
-- 기간 조회는 겹침 조건(end_date >= 시작일 AND start_date <= 종료일)으로 해야 인덱스를 탄다 (LEFT(start_date, 6) = ? 금지)
CREATE TABLE IF NOT EXISTS siemens_schedule (
    idx                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '일련번호',
    hr_idx               BIGINT       NULL COMMENT '스케쥴 담당자',
    admin_hr_idx         BIGINT       NULL COMMENT 'admin 이 올렸을 경우 admin idx',
    team                 VARCHAR(20)  NULL COMMENT 'SIEMENS_TEAM',
    region               VARCHAR(10)  NULL COMMENT 'SIEMENS_REGION',
    main_modality        VARCHAR(10)  NULL COMMENT 'SIEMENS_MODALITY',
    date_type            INT          NOT NULL COMMENT '0: One Day, 1: Long-term',
    start_date           VARCHAR(8)   NOT NULL COMMENT 'First Day (yyyyMMdd)',
    end_date             VARCHAR(8)   NOT NULL COMMENT 'Last Day (yyyyMMdd)',
    start_time           VARCHAR(4)   NULL COMMENT '시작 시간',
    end_time             VARCHAR(4)   NULL COMMENT '종료 시간',
    travel_to            VARCHAR(4)   NULL COMMENT 'TRAVEL TO 시간',
    arrival_to           VARCHAR(4)   NULL COMMENT 'ARRIVAL TO 시간',
    work_type            CHAR(2)      NOT NULL COMMENT 'WORK TYPE',
    service              CHAR(3)      NOT NULL COMMENT 'SERVICE',
    stand_by             INT          NULL DEFAULT 0 COMMENT '0: 미선택, 1: Standby, 2: Non-Standby',
    call_available       INT          NULL DEFAULT 0 COMMENT '0: 미선택, 1: 통화 가능, 2: 통화 불가',
    location             VARCHAR(200) NULL COMMENT 'Mobile Work 일하는 장소',
    search_type          VARCHAR(20)  NULL COMMENT '검색 키값 FUNC_LOC : func_loc, SERIAL_NO : serial_no, DUMMY : dummy',
    search_key           VARCHAR(20)  NULL COMMENT '검색 값',
    equipment_no         VARCHAR(20)  NULL COMMENT '장비 일련번호',
    equipment_name       VARCHAR(200) NULL COMMENT '장비명',
    hospital_name        VARCHAR(200) NULL COMMENT '병원명 (end_user_floc_kr)',
    contract_status      VARCHAR(20)  NULL COMMENT '계약정보',
    cs_sales_approval_yn INT          NULL DEFAULT 0 COMMENT 'cs_sales 승인여부 ( On call 장비일 경우 등록 ) 0: 미선택, 1: 승인, 2: 미승인',
    cs_sales             BIGINT       NULL COMMENT 'cs_sales 승인 담당자 IDX',
    cs_sales_name        VARCHAR(50)  NULL COMMENT 'cs_sales 승인 담당자 이름',
    ssm                  VARCHAR(10)  NULL COMMENT 'cs sales 에 메일 발송시 정보 가져와서 매핑',
    email_sent_yn        INT          NULL COMMENT '메일 전달여부 0: 미발송, 1: 발송',
    noti_release         INT          NULL COMMENT '0: 미선택, 1: 네 ( 노티있음 ), 2: 아니오(노티요청)',
    noti_check_type      INT          NULL COMMENT '0: 미선택, 1: 신규노티, 2: 기존노티, 3: 확인불가',
    noti_no              VARCHAR(12)  NULL COMMENT 'Notification No',
    description          VARCHAR(200) NULL COMMENT 'Description',
    noti_creation_date   VARCHAR(8)   NULL COMMENT 'Creation Date',
    noti_title           VARCHAR(200) NULL COMMENT '노티 제목',
    noti_priority        VARCHAR(10)  NULL COMMENT '노티 우선순위',
    noti_type            VARCHAR(10)  NULL COMMENT '노티 타입',
    code                 VARCHAR(20)  NULL COMMENT '노티 코드',
    project_no           VARCHAR(50)  NULL COMMENT 'PROJECT_NO ( 필수값 아님 )',
    ui_number            VARCHAR(50)  NULL COMMENT 'APP_Service_UI 서비스 넘버 등록',
    customer_name        VARCHAR(50)  NULL COMMENT 'Customer Name',
    customer_email       VARCHAR(100) NULL COMMENT 'Customer email',
    status               INT          NULL DEFAULT 0 COMMENT '0: 등록, 1: 숨김, 2: 취소',
    admin_check_yn       INT          NULL COMMENT '잠금 여부 0: 활성화 1: 잠금처리',
    admin_check_idx      BIGINT       NULL COMMENT '잠금 여부 체크한 담당자 idx',
    admin_check_dt       DATETIME     NULL COMMENT '어드민 잠금 처리한 시간',
    create_type          INT          NULL DEFAULT 0 COMMENT '등록 타입 1: my schedule, 2: team schedule',
    discarded            INT          NULL DEFAULT 0 COMMENT '1: 삭제',
    created_at           DATETIME     NULL COMMENT '등록일',
    created_by           VARCHAR(100) NULL COMMENT '등록자',
    updated_at           DATETIME     NULL COMMENT '수정일',
    updated_by           VARCHAR(100) NULL COMMENT '수정자',
    deleted_at           DATETIME     NULL COMMENT '삭제일',
    deleted_by           VARCHAR(100) NULL COMMENT '삭제자',
    PRIMARY KEY (idx),
    KEY idx_schedule_hr_date (hr_idx, discarded, end_date, start_date),
    KEY idx_schedule_date (end_date, start_date),
    KEY idx_schedule_equipment (equipment_no)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='스케쥴 관리';

-- 52시간 CATSDB 원천 데이터 (RPA 에서 등록하므로 컬럼명은 CS Webtool SIEMENS_CATSDB 그대로 유지)
CREATE TABLE siemens_catsdb (
    counter    VARCHAR(10) NOT NULL COMMENT '고유번호',
    pernr      VARCHAR(10) NOT NULL COMMENT '사번',
    workdate   VARCHAR(8)  NOT NULL COMMENT '작업날짜',
    raufnr     VARCHAR(50) NULL COMMENT 'Notification 번호',
    awart      VARCHAR(10) NULL COMMENT '작업자의 타입',
    laeda      VARCHAR(8)  NULL COMMENT '생성날짜 (YYYYMMDD)',
    ersda      VARCHAR(8)  NULL COMMENT '수정날짜 (YYYYMMDD)',
    catshours  VARCHAR(20) NULL COMMENT '총 일한 시간',
    beguz      VARCHAR(6)  NULL COMMENT '작업 시작시간 HH24MI',
    enduz      VARCHAR(6)  NULL COMMENT '작업종료시간 HH24MI',
    created_at DATETIME     NULL COMMENT '등록일',
    created_by VARCHAR(100) NULL COMMENT '등록자',
    updated_at DATETIME     NULL COMMENT '수정일',
    updated_by VARCHAR(100) NULL COMMENT '수정자',
    PRIMARY KEY (COUNTER),
    KEY idx_catsdb_workdate (workdate, pernr)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='52시간 CATSDB 원천 데이터';

-- 52시간 가공정보: 주 시작일 / 사람(siemens_hr_data.idx) 별 근무 시간 합계
CREATE TABLE IF NOT EXISTS siemens_catsdb_stats (
    workdate   VARCHAR(8)   NOT NULL COMMENT '주시작일',
    hr_idx     BIGINT       NOT NULL COMMENT '테이블 IDX',
    whour      VARCHAR(20)  NULL DEFAULT '0' COMMENT '총 일한 시간',
    wohour     VARCHAR(20)  NULL DEFAULT '0',
    wphour     VARCHAR(20)  NULL DEFAULT '0' COMMENT '총 일한 시간(전날일이 오늘 이어진 경우)',
    wnhour     VARCHAR(20)  NULL DEFAULT '0' COMMENT '총 일한 시간(오늘일이 내일 이어진 경우)',
    bhour      VARCHAR(20)  NULL DEFAULT '0' COMMENT '총 근무 시간',
    ehour      VARCHAR(20)  NULL DEFAULT '0' COMMENT '총 연장근무 시간',
    work       VARCHAR(20)  NULL DEFAULT '0' COMMENT 'Work',
    trav       VARCHAR(20)  NULL DEFAULT '0' COMMENT 'TRAV',
    sbtrav     VARCHAR(20)  NULL DEFAULT '0' COMMENT 'SBTRAV',
    training   VARCHAR(20)  NULL DEFAULT '0' COMMENT 'Training',
    meeting    VARCHAR(20)  NULL DEFAULT '0' COMMENT 'Meeting',
    office     VARCHAR(20)  NULL DEFAULT '0' COMMENT 'office',
    breaktime  VARCHAR(20)  NULL DEFAULT '0' COMMENT 'Breaktime',
    comp       VARCHAR(20)  NULL DEFAULT '0' COMMENT 'Comp',
    nonprod    VARCHAR(20)  NULL DEFAULT '0' COMMENT 'Non Prod',
    remote     VARCHAR(20)  NULL DEFAULT '0' COMMENT 'Remote',
    created_at DATETIME     NULL COMMENT '등록일',
    created_by VARCHAR(100) NULL COMMENT '수정자',
    PRIMARY KEY (workdate, hr_idx)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='52시간 가공정보';

-- 메일 발송 로그: 보내기 전에 저장하고(A) 결과(S / F)를 남긴다 (MailService)
CREATE TABLE IF NOT EXISTS siemens_mail_log (
    idx           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '일련번호',
    mail_type     VARCHAR(30)  NULL COMMENT '메일 TYPE (MailType 의 이름)',
    ref_idx       BIGINT       NULL COMMENT '참조 IDX',
    sender        VARCHAR(100) NULL COMMENT '발신자',
    receiver      VARCHAR(2000) NULL COMMENT '수신자',
    subject       VARCHAR(500) NULL COMMENT '메일 제목',
    content       TEXT         NULL COMMENT '메일 내용',
    status        CHAR(1)      NULL DEFAULT 'A' COMMENT 'A: 발송전, S: 발송성공, F: 발송실패',
    error_message VARCHAR(2000) NULL COMMENT '실패 사유',
    sent_at       DATETIME     NULL COMMENT '발송시간',
    created_at    DATETIME     NULL COMMENT '등록시간',
    created_by    VARCHAR(100) NULL COMMENT '등록자',
    PRIMARY KEY (idx),
    KEY idx_mail_log_created (created_at),
    KEY idx_mail_log_type_ref (mail_type, ref_idx),
    KEY idx_mail_log_status (status, created_at)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='메일 발송 로그';

-- 근무시간 주의 메일 발송 기록: 한 주에 같은 기준으로 한 번만 보낸다 (WorkingSendScheduler)
CREATE TABLE IF NOT EXISTS siemens_work_hours_mail (
    start_date VARCHAR(8)   NOT NULL COMMENT '주 시작일 (토요일, yyyyMMdd)',
    hr_idx     BIGINT       NOT NULL COMMENT '대상자 (siemens_hr_data.idx)',
    status     VARCHAR(3)   NOT NULL COMMENT 'W1: 근무 38시간, W2: 연장 9시간, EW1: 근무 30시간, EW2: 연장 6시간 초과',
    created_at DATETIME     NULL COMMENT '발송일',
    created_by VARCHAR(100) NULL COMMENT '등록자',
    PRIMARY KEY (start_date, hr_idx, status)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='근무시간 메일 발송 기록';

-- RUH 관련 UI 정보
CREATE TABLE IF NOT EXISTS siemens_ui_master (
    ui_number       VARCHAR(20)  NOT NULL COMMENT 'UI Number / Project Info',
    serial_no       VARCHAR(20)  NOT NULL COMMENT 'Serial Number',
    equipment_no    VARCHAR(20)  NULL COMMENT 'CI Number',
    ui_status       VARCHAR(50)  NULL COMMENT 'Descr of UI/CI Status',
    notification_no VARCHAR(12)  NULL COMMENT 'Notification',
    ui_title        VARCHAR(500) NULL COMMENT 'Project Title',
    PRIMARY KEY (ui_number, serial_no)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='RUH 관련 UI 정보';

-- 기존에 생성된 노티정보 (컬럼 주석은 SAP P58 VIQMEL 의 필드명)
CREATE TABLE IF NOT EXISTS siemens_p58_viqmel (
    notification_no VARCHAR(12)  NOT NULL COMMENT 'QMNUM',
    equipment_no    VARCHAR(20)  NULL COMMENT 'EQUNR',
    serial_no       VARCHAR(20)  NULL COMMENT 'SERIALNR',
    description     VARCHAR(500) NULL COMMENT 'QMTXT',
    creation_date   VARCHAR(8)   NULL COMMENT 'AUSVN',
    PRIMARY KEY (notification_no),
    KEY idx_p58_viqmel_equipment (equipment_no, creation_date)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='기존에 생성된 노티정보';

-- 서비스 키 요청 (SK Request)
CREATE TABLE IF NOT EXISTS siemens_service_key (
    idx              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '일련번호',
    date             CHAR(8)      NOT NULL COMMENT '등록 날짜',
    time             CHAR(4)      NOT NULL COMMENT '등록 시간',
    hr_idx           BIGINT       NOT NULL COMMENT '등록자 IDX',
    company          VARCHAR(1)   NOT NULL COMMENT '공통 코드 COMPANY',
    team             VARCHAR(20)  NOT NULL COMMENT 'SIEMENS_TEAM',
    region           VARCHAR(10)  NOT NULL COMMENT 'SIEMENS_REGION',
    main_modality    VARCHAR(10)  NOT NULL COMMENT 'SIEMENS_MODALITY',
    sk_type          VARCHAR(20)  NOT NULL COMMENT 'ALL: All, SERVICE_KEY: Service Key, LICENSE_FILE: License File',
    level            INT          NULL COMMENT '1, 2, 3, 4, 5, 6, 7, 9',
    bl               VARCHAR(10)  NULL COMMENT 'AX, CT, MI, MR, RO, SY, XP',
    search_type      VARCHAR(20)  NOT NULL COMMENT '검색 키값 FUNC_LOC: func_loc, SERIAL_NO: serial_no',
    search_key       VARCHAR(20)  NULL COMMENT '검색 값',
    equipment_no     VARCHAR(20)  NULL COMMENT '장비 일련번호',
    equipment_name   VARCHAR(200) NULL COMMENT '장비명',
    hospital_name    VARCHAR(200) NULL COMMENT '장비 병원명 (end_user_floc_kr)',
    func_loc         VARCHAR(10)  NULL COMMENT '장비 function location',
    serial_no        VARCHAR(20)  NULL COMMENT '장비 serial no',
    service_by       VARCHAR(100) NULL COMMENT '장비 service by',
    application_by   VARCHAR(10)  NULL COMMENT '장비 application by',
    contract_status  VARCHAR(20)  NULL COMMENT '계약정보',
    country          VARCHAR(10)  NULL COMMENT '장비의 country',
    active           VARCHAR(10)  NULL COMMENT '장비 active',
    dongle_id        VARCHAR(30)  NULL COMMENT 'Dongle ID',
    warr_end_date    CHAR(8)      NULL COMMENT 'Warr End Date',
    maint_end_date   CHAR(8)      NULL COMMENT 'Maint End Date',
    issued_yn        CHAR(1)      NULL DEFAULT 'A' COMMENT '발행여부 A: 발행 전, B: 확인중, Y: 발행완료, N: 승인 불가',
    issued_hr_idx    BIGINT       NULL COMMENT '발행한 담당자 idx',
    issued_update_dt DATETIME     NULL COMMENT '발행 시간',
    discarded        INT          NULL DEFAULT 0 COMMENT '1: 삭제',
    created_at       DATETIME     NULL COMMENT '등록일',
    created_by       VARCHAR(100) NULL COMMENT '등록자',
    updated_at       DATETIME     NULL COMMENT '수정일',
    updated_by       VARCHAR(100) NULL COMMENT '수정자',
    deleted_at       DATETIME     NULL COMMENT '삭제일',
    deleted_by       VARCHAR(100) NULL COMMENT '삭제자',
    PRIMARY KEY (idx)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='서비스 키 요청';

-- RUH Triggering
CREATE TABLE IF NOT EXISTS siemens_ruh_triggering (
    idx                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '일련번호',
    date                 CHAR(8)      NULL COMMENT '날짜',
    am_pm                CHAR(2)      NULL COMMENT 'AM: 오전, PM: 오후',
    hr_idx               BIGINT       NOT NULL COMMENT '등록자 IDX',
    company              VARCHAR(1)   NOT NULL COMMENT '공통 코드 COMPANY',
    team                 VARCHAR(20)  NOT NULL COMMENT 'SIEMENS_TEAM',
    region               VARCHAR(10)  NOT NULL COMMENT 'SIEMENS_REGION',
    main_modality        VARCHAR(10)  NOT NULL COMMENT 'SIEMENS_MODALITY',
    search_type          VARCHAR(20)  NOT NULL COMMENT '검색 키값 FUNC_LOC: func_loc, SERIAL_NO: serial_no',
    search_key           VARCHAR(20)  NULL COMMENT '검색 값',
    equipment_no         VARCHAR(20)  NULL COMMENT '장비 일련번호',
    equipment_name       VARCHAR(200) NULL COMMENT '장비명',
    hospital_name        VARCHAR(200) NULL COMMENT '장비 병원명 (end_user_floc_kr)',
    func_loc             VARCHAR(10)  NULL COMMENT '장비 function location',
    serial_no            VARCHAR(20)  NULL COMMENT '장비 serial no',
    service_by           VARCHAR(100) NULL COMMENT '장비 service by',
    application_by       VARCHAR(10)  NULL COMMENT '장비 application by',
    contract_status      VARCHAR(20)  NULL COMMENT '계약정보',
    country              VARCHAR(10)  NULL COMMENT '장비의 country',
    srs_connection_level VARCHAR(50)  NULL COMMENT '장비 srs connection level',
    active               VARCHAR(10)  NULL COMMENT '장비 active',
    notification_no      VARCHAR(12)  NULL COMMENT 'SIEMENS_UI_MASTER',
    ui_number            VARCHAR(20)  NULL COMMENT 'SIEMENS_UI_MASTER',
    ui_status            VARCHAR(50)  NULL COMMENT 'SIEMENS_UI_MASTER',
    admin_status         CHAR(1)      NULL COMMENT 'A: 처리 전, B: 확인중, Y: 완료',
    admin_hr_idx         BIGINT       NULL COMMENT '최종상태 업데이트한 담당자 idx',
    admin_update_dt      DATETIME     NULL COMMENT '최종 상태 업데이트한 시간',
    discarded            INT          NULL DEFAULT 0 COMMENT '1: 삭제',
    created_at           DATETIME     NULL COMMENT '등록일',
    created_by           VARCHAR(100) NULL COMMENT '등록자',
    updated_at           DATETIME     NULL COMMENT '수정일',
    updated_by           VARCHAR(100) NULL COMMENT '수정자',
    deleted_at           DATETIME     NULL COMMENT '삭제일',
    deleted_by           VARCHAR(100) NULL COMMENT '삭제자',
    PRIMARY KEY (idx)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='RUH Triggering 요청';
