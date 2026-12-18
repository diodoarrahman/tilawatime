package io.github.diodoarrahman.tilawatime.verifikasi

import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.HasilIzinMikrofon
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
        assertEquals(HasilIzinMikrofon.DIIZINKAN, hasilMintaIzin(diizinkan = true, perluPenjelasan = false))
        assertEquals(HasilIzinMikrofon.DIIZINKAN, hasilMintaIzin(diizinkan = true, perluPenjelasan = true))
    }

    @Test
    fun ditolakTapiMasihBolehDitanyaLagiBerartiDitolakBiasa() {
        assertEquals(HasilIzinMikrofon.DITOLAK, hasilMintaIzin(diizinkan = false, perluPenjelasan = true))
    }

    @Test
    fun ditolakTanpaBolehDitanyaLagiBerartiPermanen() {
        assertEquals(HasilIzinMikrofon.DITOLAK_PERMANEN, hasilMintaIzin(diizinkan = false, perluPenjelasan = false))
    }
}
