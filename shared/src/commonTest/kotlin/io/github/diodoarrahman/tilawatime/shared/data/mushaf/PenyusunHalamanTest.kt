package io.github.diodoarrahman.tilawatime.shared.data.mushaf

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PenyusunHalamanTest {
    private val lebarHuruf = PengukurKata { it.length.toFloat() }
    private val penyusun = PenyusunLebarLayar(jarakKata = 1f)

    private fun kataAsli(halaman: Halaman): List<String> = halaman.ayat.flatMap { it.kata }

    @Test
    fun l07SetiapKataTampilSamaDenganKataSumberDanBerurutan() {
        val halaman = halamanTiruan(5, 8, 3, 6, surat = 3)
        for (lebar in listOf(5f, 12f, 30f, 200f)) {
            val tampil = penyusun.susun(halaman, lebar, lebarHuruf).flatMap { it.kata }.map { it.teks }
            assertEquals(kataAsli(halaman), tampil, "lebar $lebar")
        }
    }

    @Test
    fun barisTidakMelebihiLebarKecualiSatuKataYangTerlaluLebar() {
        val halaman = halamanTiruan(20, 20, surat = 3)
        penyusun.susun(halaman, 20f, lebarHuruf).forEach { baris ->
            val lebar = baris.kata.sumOf { it.teks.length } + (baris.kata.size - 1)
            assertTrue(lebar <= 20 || baris.kata.size == 1)
        }
    }

    @Test
    fun kataTerlaluLebarDudukSendiriTanpaDipotong() {
        val halaman = Halaman(1, listOf(Ayat(3, 2, "pendek sangatpanjangsekali pendek")))
        val baris = penyusun.susun(halaman, 10f, lebarHuruf)
        val teksPerBaris = baris.map { b -> b.kata.map { it.teks } }
        assertEquals(listOf(listOf("pendek"), listOf("sangatpanjangsekali"), listOf("pendek")), teksPerBaris)
    }

    @Test
    fun br21BasmalahTempelanJadiKepalaSuratDiBarisSendiri() {
        val halaman = Halaman(1, listOf(ayatTiruan(2, 1, 6), ayatTiruan(2, 2, 2)))
        val baris = penyusun.susun(halaman, 1000f, lebarHuruf)
        assertEquals(2, baris.size)
        assertTrue(baris[0].kepalaSurat)
        assertEquals(JUMLAH_KATA_BASMALAH, baris[0].kata.size)
        assertEquals(listOf("kata5", "kata6", "kata1", "kata2"), baris[1].kata.map { it.teks })
        assertTrue(!baris[1].kepalaSurat)
    }

    @Test
    fun alFatihahAyatSatuTampilSebagaiAyatBukanKepala() {
        val halaman = Halaman(1, listOf(ayatTiruan(1, 1, 4), ayatTiruan(1, 2, 3)))
        val baris = penyusun.susun(halaman, 1000f, lebarHuruf)
        assertEquals(1, baris.size)
        assertTrue(!baris[0].kepalaSurat)
    }

    @Test
    fun kataTerakhirTiapAyatMembawaNomorAyatTanpaMengubahTeks() {
        val halaman = halamanTiruan(3, 2, surat = 3, nomorAwal = 5)
        val tampil = penyusun.susun(halaman, 1000f, lebarHuruf).flatMap { it.kata }
        assertEquals(listOf(null, null, 5, null, 6), tampil.map { it.akhirAyat })
        assertEquals(kataAsli(halaman), tampil.map { it.teks })
    }

    @Test
    fun penandaAyatMemakaiLebarSehinggaBarisLebihCepatPenuhTapiKataUtuh() {
        val halaman = halamanTiruan(6, surat = 3, nomorAwal = 5)
        val dengan = PenyusunLebarLayar(jarakKata = 1f, lebarPenandaAyat = 4f)
        val polos = penyusun.susun(halaman, 20f, lebarHuruf).size
        val bertanda = dengan.susun(halaman, 20f, lebarHuruf)
        assertTrue(bertanda.size >= polos)
        assertEquals(kataAsli(halaman), bertanda.flatMap { it.kata }.map { it.teks })
    }

    @Test
    fun setiapSuratMulaiDiBarisBaruDenganTandaAwalSurat() {
        val halaman = Halaman(1, listOf(ayatTiruan(3, 7, 2), ayatTiruan(9, 1, 3), ayatTiruan(9, 2, 2)))
        val baris = penyusun.susun(halaman, 1000f, lebarHuruf)
        assertEquals(listOf<Int?>(null, 9), baris.map { it.awalSurat })
    }

    @Test
    fun suratDenganBasmalahMenaruhTandaAwalSuratDiBarisKepala() {
        val halaman = Halaman(1, listOf(ayatTiruan(2, 1, 6)))
        val baris = penyusun.susun(halaman, 1000f, lebarHuruf)
        assertEquals(2, baris[0].awalSurat)
        assertEquals(null, baris[1].awalSurat)
    }
}
