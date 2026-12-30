package com.operation.hub.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StringUtilTest {

    @Test
    @DisplayName("앞의 0 만 떼고 중간 / 끝의 0 은 남긴다. 0 뿐이면 빈 문자열, null 은 그대로")
    void removeLeadingZeros() {
        assertThat(StringUtil.removeLeadingZeros("000000001037558130")).isEqualTo("1037558130");
        assertThat(StringUtil.removeLeadingZeros(" 0012030 ")).isEqualTo("12030");
        assertThat(StringUtil.removeLeadingZeros("S100")).isEqualTo("S100");
        assertThat(StringUtil.removeLeadingZeros("0000")).isEmpty();
        assertThat(StringUtil.removeLeadingZeros("")).isEmpty();
        assertThat(StringUtil.removeLeadingZeros(null)).isNull();
    }
}
