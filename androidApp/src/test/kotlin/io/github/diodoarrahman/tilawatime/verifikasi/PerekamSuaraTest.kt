package io.github.diodoarrahman.tilawatime.verifikasi

import kotlin.test.Test
import kotlin.test.assertEquals

class PerekamSuaraTest {
    @Test
    fun sampelPenuhDiubahMenjadiPecahanSatu() {
        val hasil = konversiPcm16KeFloat(shortArrayOf(Short.MIN_VALUE, 0, 16_384), 3)
        assertEquals(-1f, hasil[0])
        assertEquals(0f, hasil[1])
        assertEquals(0.5f, hasil[2])
    }

    @Test
    fun hanyaSampelYangTerbacaYangDiambil() {
        assertEquals(3, konversiPcm16KeFloat(ShortArray(8) { 100 }, 3).size)
    }

    @Test
    fun jumlahNolMenghasilkanLarikKosong() {
        assertEquals(0, konversiPcm16KeFloat(ShortArray(4), 0).size)
    }

    @Test
    fun izinDiberikanBerartiDiizinkan() {
        assertEquals(HasilMintaIzin.DIIZINKAN, hasilMintaIzin(diizinkan = true, perluPenjelasan = false))
        assertEquals(HasilMintaIzin.DIIZINKAN, hasilMintaIzin(diizinkan = true, perluPenjelasan = true))
    }

    @Test
    fun ditolakTapiMasihBolehDitanyaLagiBerartiDitolakBiasa() {
        assertEquals(HasilMintaIzin.DITOLAK, hasilMintaIzin(diizinkan = false, perluPenjelasan = true))
    }

    @Test
    fun ditolakTanpaBolehDitanyaLagiBerartiPermanen() {
        assertEquals(HasilMintaIzin.DITOLAK_PERMANEN, hasilMintaIzin(diizinkan = false, perluPenjelasan = false))
    }
}
