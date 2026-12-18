package io.github.diodoarrahman.tilawatime.shared.data.mushaf

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PembagiUnitTest {
    private fun ukuran(halaman: Halaman): List<Int> = PembagiUnit.bagi(halaman).map { it.size }

    @Test
    fun br01HalamanDenganSatuAyatPunyaSatuUnit() {
        assertEquals(listOf(1), ukuran(halamanTiruan(40)))
    }

    @Test
    fun br01HalamanDenganDuaAyatPunyaDuaUnit() {
        assertEquals(listOf(1, 1), ukuran(halamanTiruan(10, 30)))
    }

    @Test
    fun br01HalamanDenganTigaAyatAtauLebihSelaluTigaUnit() {
        assertEquals(listOf(1, 1, 1), ukuran(halamanTiruan(1, 50, 1)))
        assertEquals(3, PembagiUnit.bagi(halamanTiruan(5, 5, 5, 5, 5, 5, 5, 5, 5, 5)).size)
    }

    @Test
    fun br01TitikPotongDiAkhirAyatYangKumulatifnyaPalingDekatSepertigaDanDuaPertiga() {
        assertEquals(listOf(2, 2, 2), ukuran(halamanTiruan(3, 3, 3, 3, 3, 3)))
    }

    @Test
    fun br01JarakSamaMemilihAyatYangLebihAwal() {
        // Kumulatif 2, 4, 6, 9; total 9. Potong 1: ayat 1 dan 2 sama jauh dari 3, diambil ayat 1.
        assertEquals(listOf(1, 2, 1), ukuran(halamanTiruan(2, 2, 2, 3)))
    }

    @Test
    fun br01UnitTidakPernahKosongWalauSatuAyatSangatPanjang() {
        assertEquals(listOf(1, 1, 2), ukuran(halamanTiruan(100, 1, 1, 1)))
    }

    @Test
    fun br01UnitBerurutanTanpaCelahDanTanpaTumpangTindih() {
        val halaman = halamanTiruan(7, 3, 9, 2, 8, 4, 6)
        assertEquals(halaman.ayat, PembagiUnit.bagi(halaman).flatten())
    }

    @Test
    fun br21BasmalahTempelanTidakDihitungSehinggaMenggeserTitikPotong() {
        // Ayat 2:1 = 4 kata basmalah + 4 kata. Tanpa basmalah kata hitung 4,4,4,4 -> [1, 2, 1].
        // Bila basmalah ikut dihitung (8,4,4,4) hasilnya [1, 1, 2].
        val halaman = Halaman(1, listOf(ayatTiruan(2, 1, 8)) + (2..4).map { ayatTiruan(2, it, 4) })
        assertEquals(4, halaman.ayat[0].jumlahKataHitung)
        assertEquals(listOf(1, 2, 1), ukuran(halaman))
    }

    @Test
    fun br21AlFatihahDanAtTaubahTidakMemilikiBasmalahTempelan() {
        assertEquals(0, ayatTiruan(1, 1, 4).jumlahKataBasmalah)
        assertEquals(4, ayatTiruan(1, 1, 4).jumlahKataHitung)
        assertEquals(0, ayatTiruan(9, 1, 6).jumlahKataBasmalah)
        assertEquals(JUMLAH_KATA_BASMALAH, ayatTiruan(2, 1, 6).jumlahKataBasmalah)
        assertEquals(0, ayatTiruan(2, 2, 6).jumlahKataBasmalah)
    }

    @Test
    fun br01TokenTanpaHurufTidakDihitungSebagaiKata() {
        assertEquals(2, Ayat(2, 2, "kata * kata2").jumlahKataHitung)
        assertTrue(Ayat(2, 2, "kata * kata2").kata.contains("*"))
    }
}
