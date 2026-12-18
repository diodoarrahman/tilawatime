package io.github.diodoarrahman.tilawatime.shared.verifikasi

import io.github.diodoarrahman.tilawatime.shared.data.mushaf.DaftarUnit
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.PembacaBundelMushaf
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.verifikasi.pencocok.PencocokKata
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Memakai teks Arab asli dari data bundel (L-07): kalau pengguna membaca persis isi unit, pencocok harus
 * meluluskannya, dan bila yang dibaca unit lain, tidak boleh. Hasil model dibuat dari teks itu sendiri
 * (tanpa audio); uji dengan suara sungguhan dilakukan lewat PR 7.
 */
class PencocokDataAsliTest {
    private val folder = "../composeApp/src/commonMain/composeResources/files/mushaf/"
    private val daftar = DaftarUnit(PembacaBundelMushaf.baca(File(folder + "mushaf.json").readText(Charsets.UTF_8)))
    private val pencocok = PencocokKata()

    private fun bahan(urutan: Int) = assertNotNull(daftar.unit(IdUnit(urutan))).keBahanPeriksa()

    private fun bacaan(urutan: Int) = bahan(urutan).ayat.flatMap { it.kata }.joinToString(" ")

    @Test
    fun br04SemuaUnitLuluskanBilaDibacaPersisIsinya() {
        for (urutan in 1..daftar.jumlah) {
            val hasil = pencocok.cocokkan(bahan(urutan), listOf(bacaan(urutan)))
            assertTrue(hasil.unitLulus, "unit $urutan")
            assertEquals(bahan(urutan).ayat.indices.toSet(), hasil.ayatTerverifikasi, "unit $urutan")
        }
    }

    @Test
    fun br04UnitTidakLulusBilaYangDibacaUnitTetangga() {
        // Unit tetangga bisa berbagi kata umum, tetapi tidak boleh sampai meluluskan unit yang diminta.
        for (urutan in 2..daftar.jumlah) {
            val hasil = pencocok.cocokkan(bahan(urutan), listOf(bacaan(urutan - 1)))
            assertFalse(hasil.unitLulus, "unit $urutan dibaca sebagai unit ${urutan - 1}")
        }
    }

    @Test
    fun br21TawudzDanBasmalahDiAwalTidakMengubahKeputusanDiSeluruhMushaf() {
        val basmalah = bacaan(1).split(" ").take(KATA_BASMALAH_FATIHAH).joinToString(" ")
        for (urutan in 2..daftar.jumlah step LANGKAH_CONTOH) {
            val tanpa = pencocok.cocokkan(bahan(urutan), listOf(bacaan(urutan)))
            val dengan = pencocok.cocokkan(bahan(urutan), listOf("$basmalah $basmalah", bacaan(urutan)))
            assertEquals(tanpa, dengan, "unit $urutan")
        }
    }

    @Test
    fun br21AlFatihahAyatSatuTidakTerverifikasiBilaBasmalahTidakDibaca() {
        val fatihah = bahan(1)
        val tanpaBasmalah =
            fatihah.ayat
                .drop(1)
                .flatMap { it.kata }
                .joinToString(" ")
        val hasil = pencocok.cocokkan(fatihah, listOf(tanpaBasmalah))
        assertFalse(0 in hasil.ayatTerverifikasi)
        assertTrue(1 in hasil.ayatTerverifikasi)
    }

    private companion object {
        /** Basmalah Al-Fatihah ayat 1 terdiri dari empat kata di data Tanzil. */
        const val KATA_BASMALAH_FATIHAH = 4
        const val LANGKAH_CONTOH = 7
    }
}
