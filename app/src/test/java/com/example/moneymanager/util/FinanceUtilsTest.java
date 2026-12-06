package com.example.moneymanager.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Menguji perhitungan double dengan delta*/
public class FinanceUtilsTest {

    private static final double DELTA = 0.0001;

    @Test
    public void expenseRatio_normalCase() {
        // 100 dari 300 = 33.3333...%
        assertEquals(33.3333, FinanceUtils.expenseRatioPercent(300, 100), 0.001);
    }

    @Test
    public void expenseRatio_exactHalf() {
        assertEquals(50.0, FinanceUtils.expenseRatioPercent(200, 100), DELTA);
    }

    @Test
    public void expenseRatio_noIncome() {
        assertEquals(0.0, FinanceUtils.expenseRatioPercent(0, 0), DELTA);
        assertEquals(100.0, FinanceUtils.expenseRatioPercent(0, 5000), DELTA);
    }

    @Test
    public void expenseRatio_canExceed100() {
        assertEquals(150.0, FinanceUtils.expenseRatioPercent(100, 150), DELTA);
    }

    @Test
    public void progressValue_isClampedAndRounded() {
        assertEquals(0, FinanceUtils.progressValue(-5));
        assertEquals(34, FinanceUtils.progressValue(33.6));
        assertEquals(100, FinanceUtils.progressValue(250.0));
    }
}
