package com.operation.hub.admin.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.operation.hub.admin.model.HrData;
import com.operation.hub.admin.model.search.HrTableCondition;
import com.operation.hub.admin.model.excel.HrTableExcelDownload;

// HR Table: 사용자 관리 (siemens_hr_data). SQL 은 mybatis/mapper/admin/HrTableMapper.xml
@Mapper
public interface HrTableMapper {

    // 검색 조건에 맞는 전체 건수
    int countAll(HrTableCondition search);

    // 목록 한 페이지 (삭제되지 않은 사용자, 코드 이름 / 매니저 이름 포함). search 의 offset / limit 만큼 조회한다
    List<HrData> findAll(HrTableCondition search);

    // 엑셀로 내려받을 목록: 검색 조건에 맞는 전체 (페이징 없음)
    List<HrTableExcelDownload> findExcelList(HrTableCondition search);

    // 한 건 (없으면 null)
    HrData findByIdx(Long idx);

    // 매니저로 고를 수 있는 사용자 (Role = Manager)
    List<HrData> findManagerList();

    // 같은 사번의 사용자 수. 수정할 때는 자신(idx)을 빼고 센다
    int countByPernr(@Param("pernr") String pernr, @Param("idx") Long idx);

    // 등록. 생성된 idx 가 hrData.idx 에 채워진다
    int insert(HrData hrData);

    // 수정 (Company, Team 은 바꾸지 않는다)
    int update(HrData hrData);

    // 삭제: 행을 지우지 않고 discarded = 1 로 표시한다
    int delete(@Param("idx") Long idx, @Param("updatedBy") String updatedBy);
}
