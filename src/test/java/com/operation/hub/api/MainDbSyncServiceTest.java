package com.operation.hub.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.operation.hub.api.mapper.MainDbMapper;
import com.operation.hub.model.batch.MainDb;
import com.operation.hub.model.batch.MainDbChangeLog;
import com.operation.hub.api.service.MainDbSyncService;

// 장비 반영 배치 (MainDbSyncService): SOURCE 와 CFRM 을 비교해 추가 / 수정 / 삭제를 매퍼에 넘기는지 확인한다 (DB 없이)
@DisplayName("장비 반영 배치")
class MainDbSyncServiceTest {

    private final MainDbMapper mainDbMapper = mock(MainDbMapper.class);
    private final MainDbSyncService service = new MainDbSyncService(mainDbMapper);

    private static MainDb equipment(String equipmentNo, String cse1, String area) {
        MainDb row = new MainDb();
        row.setEquipmentNo(equipmentNo);
        row.setEquipmentName("SOMATOM Force");
        row.setSerialNo("S-" + equipmentNo);
        row.setMaterialNo("10430000");
        row.setCse1(cse1);
        row.setArea(area);
        return row;
    }

    @Test
    @DisplayName("추가 / 수정(컬럼 단위 이력) / 삭제를 구하고, 공백과 빈 값은 같은 값으로 본다")
    @SuppressWarnings("unchecked")
    void sync() {
        // E1: 그대로 (공백 / 빈 값 차이만), E2: cse1 변경, E3: CFRM 에만 (삭제), E4: SOURCE 에만 (추가)
        given(mainDbMapper.findSourceList()).willReturn(List.of(
            equipment("E1", " 홍길동 ", ""), equipment("E2", "김철수", "02"), equipment("E4", "이영희", "031")));
        given(mainDbMapper.findCfrmList()).willReturn(List.of(
            equipment("E1", "홍길동", null), equipment("E2", "홍길동", "02"), equipment("E3", "박민수", "051")));
        given(mainDbMapper.insertCfrm(anyList())).willAnswer(inv -> ((List<MainDb>) inv.getArgument(0)).size());
        given(mainDbMapper.deleteCfrm(anyList())).willAnswer(inv -> ((List<String>) inv.getArgument(0)).size());
        given(mainDbMapper.updateCfrm(any())).willReturn(1);

        String summary = service.sync("BATCH");

        assertThat(summary).isEqualTo("SOURCE: 3건, CFRM: 3건 → 추가: 1건, 수정: 1건(변경 컬럼 1개), 삭제: 1건");

        ArgumentCaptor<List<MainDb>> inserted = ArgumentCaptor.forClass(List.class);
        verify(mainDbMapper).insertCfrm(inserted.capture());
        assertThat(inserted.getValue()).extracting(MainDb::getEquipmentNo).containsExactly("E4");

        verify(mainDbMapper).insertCfrmDel(List.of("E3"), "BATCH");
        verify(mainDbMapper).deleteCfrm(List.of("E3"));

        ArgumentCaptor<List<MainDbChangeLog>> logs = ArgumentCaptor.forClass(List.class);
        verify(mainDbMapper).insertChangeLog(logs.capture());
        assertThat(logs.getValue()).singleElement().satisfies(log -> {
            assertThat(log.getEquipmentNo()).isEqualTo("E2");
            assertThat(log.getColumnName()).isEqualTo("cse1");
            assertThat(log.getOldValue()).isEqualTo("홍길동");
            assertThat(log.getNewValue()).isEqualTo("김철수");
            assertThat(log.getSource()).isEqualTo("SNOW_FLAKE");
        });

        ArgumentCaptor<MainDb> updated = ArgumentCaptor.forClass(MainDb.class);
        verify(mainDbMapper).updateCfrm(updated.capture());
        assertThat(updated.getValue().getEquipmentNo()).isEqualTo("E2");
        assertThat(updated.getValue().getUpdatedBy()).isEqualTo("BATCH");
    }

    @Test
    @DisplayName("이미 등록된 장비에 SRS Connection Level 이 들어오면 CFRM 을 수정하고 이력을 남긴다")
    @SuppressWarnings("unchecked")
    void srsConnectionLevel() {
        MainDb source = equipment("E1", "홍길동", "02");
        source.setSrsConnectionLevel("Level 1");
        given(mainDbMapper.findSourceList()).willReturn(List.of(source));
        given(mainDbMapper.findCfrmList()).willReturn(List.of(equipment("E1", "홍길동", "02")));
        given(mainDbMapper.updateCfrm(any())).willReturn(1);

        assertThat(service.sync("BATCH")).isEqualTo("SOURCE: 1건, CFRM: 1건 → 추가: 0건, 수정: 1건(변경 컬럼 1개), 삭제: 0건");

        ArgumentCaptor<List<MainDbChangeLog>> logs = ArgumentCaptor.forClass(List.class);
        verify(mainDbMapper).insertChangeLog(logs.capture());
        assertThat(logs.getValue().get(0).getColumnName()).isEqualTo("srs_connection_level");
        assertThat(logs.getValue().get(0).getNewValue()).isEqualTo("Level 1");
    }

    @Test
    @DisplayName("첫 반영 (CFRM 비어 있음): 전부 추가만 하고 삭제 / 수정 / 이력은 없다")
    @SuppressWarnings("unchecked")
    void firstSync() {
        given(mainDbMapper.findSourceList()).willReturn(List.of(equipment("E1", "홍길동", "02"), equipment("E2", "김철수", "02")));
        given(mainDbMapper.findCfrmList()).willReturn(List.of());
        given(mainDbMapper.insertCfrm(anyList())).willAnswer(inv -> ((List<MainDb>) inv.getArgument(0)).size());

        assertThat(service.sync("BATCH")).isEqualTo("SOURCE: 2건, CFRM: 0건 → 추가: 2건, 수정: 0건(변경 컬럼 0개), 삭제: 0건");
        verify(mainDbMapper, never()).deleteCfrm(anyList());
        verify(mainDbMapper, never()).insertChangeLog(anyList());
        verify(mainDbMapper, never()).updateCfrm(any());
    }

    @Test
    @DisplayName("바뀐 것이 없으면 매퍼에 쓰기 요청을 하지 않는다")
    void noChange() {
        given(mainDbMapper.findSourceList()).willReturn(List.of(equipment("E1", "홍길동", "02")));
        given(mainDbMapper.findCfrmList()).willReturn(List.of(equipment("E1", "홍길동", "02")));

        assertThat(service.sync("BATCH")).isEqualTo("SOURCE: 1건, CFRM: 1건 → 추가: 0건, 수정: 0건(변경 컬럼 0개), 삭제: 0건");
        verify(mainDbMapper, never()).insertCfrm(anyList());
        verify(mainDbMapper, never()).deleteCfrm(anyList());
        verify(mainDbMapper, never()).insertChangeLog(anyList());
        verify(mainDbMapper, never()).updateCfrm(any());
    }

    @Test
    @DisplayName("SOURCE 가 비어 있으면 CFRM 을 지우지 않고 멈춘다")
    void emptySource() {
        given(mainDbMapper.findSourceList()).willReturn(List.of());

        assertThatThrownBy(() -> service.sync("BATCH")).isInstanceOf(IllegalStateException.class).hasMessage("SOURCE is empty");
        verify(mainDbMapper, never()).deleteCfrm(anyList());
    }
}
