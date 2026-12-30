package com.operation.hub.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.operation.hub.api.mapper.UiMasterMapper;
import com.operation.hub.api.service.UiMasterService;
import com.operation.hub.exception.BusinessException;
import com.operation.hub.model.batch.UiMaster;

// RUH 관련 UI 정보 수신 (UiMasterService.insert): 건수 제한과 500 건씩 나눠 넣는지 확인한다 (DB 없이)
@DisplayName("RUH 관련 UI 정보 수신 서비스")
class UiMasterServiceTest {

    private final UiMasterMapper uiMasterMapper = mock(UiMasterMapper.class);
    private final UiMasterService service = new UiMasterService(uiMasterMapper);

    private static List<UiMaster> rows(int count) {
        return IntStream.range(0, count).mapToObj(i -> {
            UiMaster row = new UiMaster();
            row.setUiNumber("N" + i);
            row.setSerialNo("S1");
            return row;
        }).toList();
    }

    @Test
    @DisplayName("1,201 건은 500 / 500 / 201 건으로 나눠 넣는다")
    @SuppressWarnings("unchecked")
    void insertsInChunks() {
        service.insert(rows(1201));

        verify(uiMasterMapper, times(1)).deleteAll();
        ArgumentCaptor<List<UiMaster>> captor = ArgumentCaptor.forClass(List.class);
        verify(uiMasterMapper, times(3)).insert(captor.capture());
        assertThat(captor.getAllValues()).extracting(List::size).containsExactly(500, 500, 201);
    }

    @Test
    @DisplayName("50,000 건은 받는다")
    void maxRows() {
        service.insert(rows(50000));

        verify(uiMasterMapper, times(100)).insert(any());
    }

    @Test
    @DisplayName("50,001 건은 오류이고 지우지 않는다")
    void tooManyRows() {
        assertThatThrownBy(() -> service.insert(rows(50001)))
            .isInstanceOfSatisfying(BusinessException.class,
                e -> assertThat(e.getText()).isEqualTo("Too many rows (max 50000, received 50001)"));

        verify(uiMasterMapper, never()).deleteAll();
        verify(uiMasterMapper, never()).insert(any());
    }
}
