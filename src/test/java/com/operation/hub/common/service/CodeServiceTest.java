package com.operation.hub.common.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.operation.hub.common.mapper.CodeMapper;
import com.operation.hub.model.CodeVO;

// 공통 코드 캐시 확인: 같은 타입은 DB 를 한 번만 조회하고, 캐시를 비우면 다시 조회한다 (DB 없이 매퍼를 가짜로 바꿔 확인)
@SpringBootTest
class CodeServiceTest {

    @Autowired
    private CodeService codeService;

    @MockitoBean
    private CodeMapper codeMapper;

    @Test
    void listIsCachedPerType() {
        CodeVO staff = new CodeVO();
        staff.setType("ROLE");
        staff.setCode("S");
        staff.setName("Staff");
        given(codeMapper.findCodeList("ROLE")).willReturn(new ArrayList<>(List.of(staff)));
        given(codeMapper.findCodeList("AUTH")).willReturn(new ArrayList<>());
        codeService.clearCache();

        List<CodeVO> first = codeService.findCodeList("ROLE");
        List<CodeVO> second = codeService.findCodeList("ROLE");
        codeService.findCodeList("AUTH");

        assertThat(first).extracting(CodeVO::getName).containsExactly("Staff");
        assertThat(second).isSameAs(first);
        verify(codeMapper, times(1)).findCodeList("ROLE");
        verify(codeMapper, times(1)).findCodeList("AUTH");

        codeService.clearCache();
        codeService.findCodeList("ROLE");
        verify(codeMapper, times(2)).findCodeList("ROLE");
    }
}
