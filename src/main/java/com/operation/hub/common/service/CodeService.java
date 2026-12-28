package com.operation.hub.common.service;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.operation.hub.common.mapper.CodeMapper;
import com.operation.hub.model.CodeVO;

import lombok.RequiredArgsConstructor;

// 공통 코드 (siemens_code)
@Service
@RequiredArgsConstructor
public class CodeService {

    private final CodeMapper codeMapper;

    // 한 타입의 코드 목록. 타입별로 캐시에 두므로 DB 는 처음 한 번만 조회한다.
    // 여러 요청이 같은 목록을 함께 쓰므로 고칠 수 없는 목록으로 돌려준다.
    // 예) codeService.findCodeList("COMPANY")
    @Cacheable(value = "code")
    @Transactional(readOnly = true)
    public List<CodeVO> findCodeList(String type) {
        List<CodeVO> codeList = codeMapper.findCodeList(type);
        return List.copyOf(codeList);
    }

    // 코드 캐시를 비운다. 코드를 등록 / 수정 / 삭제한 뒤에 부른다
    @CacheEvict(value = "code", allEntries = true)
    public void clearCache() {
    }
}
