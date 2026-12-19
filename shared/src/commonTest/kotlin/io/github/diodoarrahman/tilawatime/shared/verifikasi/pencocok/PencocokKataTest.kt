package io.github.diodoarrahman.tilawatime.shared.verifikasi.pencocok

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.AyatDiperiksa
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PermintaanPeriksa
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Kata di sini buatan: tulisan Latin yang diubah huruf demi huruf menjadi huruf Arab (lihat [arab]) supaya pembaca
 * mudah mengikuti, tanpa mengetik ulang teks Al-Qur'an (L-07). Uji dengan teks asli dari data bundel ada di
 * PencocokDataAsliTest (androidHostTest).
 */
class PencocokKataTest {
    private val pencocok = PencocokKata()

    // a..z -> huruf Arab berurutan yang tidak hilang saat normalisasi (bukan alif/hamzah).
    private val hurufArab = "بتثجحخدذرزسشصضطظعغفقكلمنهوي"

    private fun arab(latin: String) = latin.map { if (it in 'a'..'z') hurufArab[it - 'a'] else it }.joinToString("")

    private fun cocok(
        permintaan: PermintaanPeriksa,
        potongan: List<String>,
    ) = pencocok.cocokkan(permintaan, potongan.map(::arab))

    private fun ayat(
        nomor: Int,
        vararg kata: String,
    ) = AyatDiperiksa(surat = 3, nomor = nomor, kata = kata.map(::arab))

    private fun permintaan(vararg ayat: AyatDiperiksa) = PermintaanPeriksa(IdUnit(1), ayat.toList())

    private val lima =
        permintaan(
            ayat(1, "alpha", "bravo"),
            ayat(2, "charlie", "delta", "echo"),
            ayat(3, "foxtrot", "golf"),
            ayat(4, "hotel", "india", "juliet"),
            ayat(5, "kilo", "lima"),
        )
    private val bacaanLima =
        "alpha bravo charlie delta echo foxtrot golf hotel india juliet kilo lima"

    @Test
    fun bacaanUtuhMemverifikasiSemuaAyatDanUnitLulus() {
        val hasil = cocok(lima, listOf(bacaanLima))
        assertEquals(setOf(0, 1, 2, 3, 4), hasil.ayatTerverifikasi)
        assertTrue(hasil.unitLulus)
    }

    @Test
    fun br04EmpatDariLimaAyatLulus() {
        val tanpaAyatLima = "alpha bravo charlie delta echo foxtrot golf hotel india juliet"
        val hasil = cocok(lima, listOf(tanpaAyatLima))
        assertEquals(setOf(0, 1, 2, 3), hasil.ayatTerverifikasi)
        assertTrue(hasil.unitLulus)
    }

    @Test
    fun br04TigaDariLimaAyatBelumLulus() {
        val tigaAyat = "alpha bravo charlie delta echo foxtrot golf"
        val hasil = cocok(lima, listOf(tigaAyat))
        assertEquals(setOf(0, 1, 2), hasil.ayatTerverifikasi)
        assertFalse(hasil.unitLulus)
    }

    @Test
    fun bacaanDiterimaPerPotonganDanDigabungBerurutan() {
        val potongan = listOf("alpha bravo", "charlie delta echo", "foxtrot golf", "hotel india juliet", "kilo lima")
        assertTrue(cocok(lima, potongan).unitLulus)
        assertEquals(setOf(0), cocok(lima, potongan.take(1)).ayatTerverifikasi)
    }

    @Test
    fun br21TawudzDanBasmalahDiAwalTidakMengubahKeputusan() {
        val tanpa = cocok(lima, listOf(bacaanLima))
        val dengan = cocok(lima, listOf("audzu billahi minash shaitan", "bismillah ar rahman", bacaanLima))
        assertEquals(tanpa, dengan)
    }

    @Test
    fun br21BasmalahAlFatihahAyatSatuTetapWajibDibaca() {
        val fatihah = permintaan(ayat(1, "bismi", "allah", "rahman", "rahim"), ayat(2, "hamd", "lillah"))
        val tanpaBasmalah = cocok(fatihah, listOf("hamd lillah"))
        assertEquals(setOf(1), tanpaBasmalah.ayatTerverifikasi)
        val dengan = cocok(fatihah, listOf("bismi allah rahman rahim hamd lillah"))
        assertEquals(setOf(0, 1), dengan.ayatTerverifikasi)
    }

    @Test
    fun ayatLainTidakBisaMencentangAyatYangDiminta() {
        val bacaAyatLain = "mike november oscar papa quebec"
        val hasil = cocok(lima, listOf(bacaAyatLain))
        assertTrue(hasil.ayatTerverifikasi.isEmpty())
        assertFalse(hasil.unitLulus)
    }

    @Test
    fun hanyaMembacaAyatTetanggaTidakMencentangAyatDiminta() {
        // Unit memuat ayat 1-5; pengguna hanya membaca ayat 3.
        val hasil = cocok(lima, listOf("foxtrot golf"))
        assertEquals(setOf(2), hasil.ayatTerverifikasi)
    }

    @Test
    fun melompatiAyatTidakMencentangAyatYangDilompati() {
        val loncatAyatDua = "alpha bravo foxtrot golf hotel india juliet kilo lima"
        val hasil = cocok(lima, listOf(loncatAyatDua))
        assertEquals(setOf(0, 2, 3, 4), hasil.ayatTerverifikasi)
        assertTrue(hasil.unitLulus)
    }

    @Test
    fun satuKataTerlewatDiAyatPendekDitolak() {
        val hasil =
            cocok(
                lima,
                listOf("alpha charlie delta echo foxtrot golf hotel india juliet kilo lima"),
            )
        assertFalse(0 in hasil.ayatTerverifikasi)
    }

    @Test
    fun satuKataTerlewatDiAyatPanjangBolehLolos() {
        val panjang = permintaan(ayat(1, "satu", "dua", "tiga", "empat", "lima"))
        val hasil = cocok(panjang, listOf("satu dua tiga lima"))
        assertEquals(setOf(0), hasil.ayatTerverifikasi)
    }

    @Test
    fun duaKataTerlewatDiAyatPanjangDitolak() {
        val panjang = permintaan(ayat(1, "satu", "dua", "tiga", "empat", "lima"))
        val hasil = cocok(panjang, listOf("satu dua lima"))
        assertTrue(hasil.ayatTerverifikasi.isEmpty())
    }

    @Test
    fun kataUlangDanKataTambahanDiabaikan() {
        val berantakan = "uh alpha alpha bravo eh charlie delta delta echo foxtrot golf hotel india juliet kilo lima ya"
        assertTrue(cocok(lima, listOf(berantakan)).unitLulus)
    }

    @Test
    fun mengulangDariAwalSetelahSalahTetapDiterima() {
        val ulang = "alpha bravo charlie xray alpha bravo charlie delta echo foxtrot golf hotel india juliet kilo lima"
        assertTrue(cocok(lima, listOf(ulang)).unitLulus)
    }

    @Test
    fun satuHurufSalahDengarDimaafkan() {
        val hasil =
            cocok(
                lima,
                listOf("alpha bravo charlie delta ecno foxtrot golf hotel india juliet kilo lima"),
            )
        assertEquals(setOf(0, 1, 2, 3, 4), hasil.ayatTerverifikasi)
    }

    @Test
    fun tidakAdaSuaraTidakMemverifikasiApaPun() {
        val kosong = cocok(lima, emptyList())
        assertTrue(kosong.ayatTerverifikasi.isEmpty())
        assertFalse(kosong.unitLulus)
        assertFalse(cocok(lima, listOf("", "  ")).unitLulus)
    }

    @Test
    fun unitTanpaAyatTidakPernahLulus() {
        assertFalse(cocok(permintaan(), listOf("alpha")).unitLulus)
    }

    @Test
    fun ayatTanpaKataDianggapTerverifikasiAgarUnitTidakBuntu() {
        val hasil = cocok(permintaan(ayat(1)), emptyList())
        assertEquals(setOf(0), hasil.ayatTerverifikasi)
    }

    @Test
    fun bacaanAyatPertamaSajaBelumMenyelesaikanUnit() {
        val hasil = cocok(lima, listOf("alpha bravo"))
        assertEquals(setOf(0), hasil.ayatTerverifikasi)
        assertFalse(hasil.unitLulus)
    }
}
