package io.github.diodoarrahman.tilawatime.penjaga

import io.github.diodoarrahman.tilawatime.shared.domain.aturan.hariLokal
import java.util.TimeZone
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

private const val TUJUH_JAM_MS = 7 * 3_600_000L
private const val DETIK_17_00_UTC_MS = 17 * 3_600_000L

class ZonaWaktuAndroidTest {
    private val zonaAsli = TimeZone.getDefault()

    @AfterTest
    fun pulihkan() = TimeZone.setDefault(zonaAsli)

    @Test
    fun offsetMengikutiZonaPerangkatSaatIni() {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Jakarta"))
        assertEquals(TUJUH_JAM_MS, ZonaWaktuAndroid.offsetMs(0L))
    }

    @Test
    fun br08PergantianHariPukulNolNolLokal() {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Jakarta"))
        // 17.00 UTC = 00.00 WIB hari berikutnya: sudah hari epoch ke-1.
        assertEquals(1L, hariLokal(DETIK_17_00_UTC_MS, ZonaWaktuAndroid))
        assertEquals(0L, hariLokal(DETIK_17_00_UTC_MS - 1, ZonaWaktuAndroid))
    }
}
