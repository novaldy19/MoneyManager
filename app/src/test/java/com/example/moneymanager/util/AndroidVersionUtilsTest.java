package com.example.moneymanager.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class AndroidVersionUtilsTest {

    @Test
    public void releaseName_knownVersions() {
        assertEquals("Nougat", AndroidVersionUtils.releaseName(24));
        assertEquals("Pie", AndroidVersionUtils.releaseName(28));
        assertEquals("Android 14", AndroidVersionUtils.releaseName(34));
    }

    @Test
    public void releaseName_unknownVersions() {
        assertEquals("Android lama", AndroidVersionUtils.releaseName(10));
        assertEquals("Android terbaru", AndroidVersionUtils.releaseName(99));
    }
}
