package com.example.moneymanager.util;

public final class FinanceUtils {

    private FinanceUtils() {
    }

    /** Persentase pengeluaran terhadap pemasukan. */
    public static double expenseRatioPercent(long income, long expense) {
        if (income <= 0) {
            return expense > 0 ? 100.0 : 0.0;
        }
        return expense * 100.0 / income;
    }

    /** Mengubah persen menjadi angka 0..100 untuk ProgressBar. */
    public static int progressValue(double percent) {
        long rounded = Math.round(percent);
        if (rounded < 0) return 0;
        if (rounded > 100) return 100;
        return (int) rounded;
    }
}