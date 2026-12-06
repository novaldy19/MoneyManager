package com.example.moneymanager.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class FormatUtils {

    private static final Locale ID = new Locale("id", "ID");

    private FormatUtils() {
    }

    /** 1250000 menjadi "Rp 1.250.000" */
    public static String formatRupiah(long amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(ID);
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0", symbols);
        String number = df.format(Math.abs(amount));
        return (amount < 0 ? "-" : "") + "Rp " + number;
    }

    public static String formatDate(long millis) {
        return new SimpleDateFormat("dd MMM yyyy", ID).format(new Date(millis));
    }

    public static String formatTime(long millis) {
        return new SimpleDateFormat("HH:mm", ID).format(new Date(millis));
    }

    public static String formatDateTime(long millis) {
        return formatDate(millis) + " \u2022 " + formatTime(millis);
    }
}