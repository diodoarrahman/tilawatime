package io.github.diodoarrahman.tilawatime.ui.onboarding

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OnboardingTest {
    @Test
    fun br15IzinIntiButuhAksesPenggunaanDanTampilDiAtas() {
        assertTrue(StatusIzin(aksesPenggunaan = true, tampilDiAtas = true, notifikasi = false).inti)
        assertFalse(StatusIzin(aksesPenggunaan = true, tampilDiAtas = false, notifikasi = true).inti)
        assertFalse(StatusIzin(aksesPenggunaan = false, tampilDiAtas = true, notifikasi = true).inti)
    }

    @Test
    fun br15NotifikasiTidakMenahanLanjutTetapMenentukanSemua() {
        val tanpaNotifikasi = StatusIzin(aksesPenggunaan = true, tampilDiAtas = true, notifikasi = false)
        assertTrue(tanpaNotifikasi.inti)
        assertFalse(tanpaNotifikasi.semua)
        assertTrue(tanpaNotifikasi.copy(notifikasi = true).semua)
    }

    @Test
    fun br15StatusPerIzinSesuaiJenisnya() {
        val status = StatusIzin(aksesPenggunaan = true, tampilDiAtas = false, notifikasi = true)
        assertTrue(status.aktif(JenisIzin.AKSES_PENGGUNAAN))
        assertFalse(status.aktif(JenisIzin.TAMPIL_DI_ATAS))
        assertTrue(status.aktif(JenisIzin.NOTIFIKASI))
    }

    @Test
    fun tipBateraiMemilihPetunjukMenurutMerek() {
        assertTrue(TeksOnboarding.tipBaterai("Xiaomi").startsWith("Xiaomi"))
        assertTrue(TeksOnboarding.tipBaterai("samsung").startsWith("Samsung"))
        assertTrue(TeksOnboarding.tipBaterai("realme").startsWith("OPPO"))
        assertEquals(TeksOnboarding.tipBaterai("MerekTakDikenal"), TeksOnboarding.tipBaterai(""))
    }
}
