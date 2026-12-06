package com.example.moneymanager.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class FormatUtilsTest {

    @Test
    public void formatRupiah_usesDotAsThousandsSeparator() {
        assertEquals("Rp 1.250.000", FormatUtils.formatRupiah(1_250_000));
        assertEquals("Rp 18.000", FormatUtils.formatRupiah(18_000));
    }

    @Test
    public void formatRupiah_zeroAndNegative() {
        assertEquals("Rp 0", FormatUtils.formatRupiah(0));
        assertEquals("-Rp 5.000", FormatUtils.formatRupiah(-5_000));
    }

    @Test
    public void formatTime_hasHourMinutePattern() {
        assertTrue(FormatUtils.formatTime(0L).matches("\\d{2}:\\d{2}"));
    }
}
