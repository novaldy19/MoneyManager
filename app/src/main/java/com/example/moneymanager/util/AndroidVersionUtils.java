package com.example.moneymanager.util;

/** Memetakan API level ke nama rilis Android. */
public final class AndroidVersionUtils {

    private AndroidVersionUtils() {
    }

    public static String releaseName(int sdkInt) {
        switch (sdkInt) {
            case 21: case 22: return "Lollipop";
            case 23: return "Marshmallow";
            case 24: case 25: return "Nougat";
            case 26: case 27: return "Oreo";
            case 28: return "Pie";
            case 29: return "Android 10";
            case 30: return "Android 11";
            case 31: return "Android 12";
            case 32: return "Android 12L";
            case 33: return "Android 13";
            case 34: return "Android 14";
            case 35: return "Android 15";
            case 36: return "Android 16";
            default: return sdkInt < 21 ? "Android lama" : "Android terbaru";
        }
    }
}
