package io.github.diodoarrahman.tilawatime.shared.data.mushaf

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Memakai data bundel asli (Tanzil) di composeResources. Tes berjalan dari folder modul `shared`. */
class MushafAsliTest {
    private val berkas = File("../composeApp/src/commonMain/composeResources/files/mushaf/mushaf.json")
    private val mushaf = PembacaBundelMushaf.baca(berkas.readText(Charsets.UTF_8))
    private val daftar = DaftarUnit(mushaf)
    private val isi =
        DaftarIsi.baca(
            File("../composeApp/src/commonMain/composeResources/files/mushaf/daftar.json").readText(),
        )

    @Test
    fun br01Ada604HalamanDan6236Ayat() {
        assertEquals(JUMLAH_HALAMAN, mushaf.halaman.size)
        assertEquals(JUMLAH_AYAT, mushaf.halaman.sumOf { it.ayat.size })
    }

    @Test
    fun br01TiapHalamanPunyaSatuSampaiTigaUnitDanTotalnyaDariData() {
        mushaf.halaman.forEach { halaman ->
            val jumlah = daftar.unitDiHalaman(halaman.nomor).size
            assertEquals(minOf(halaman.ayat.size, MAKS_UNIT_PER_HALAMAN), jumlah, "halaman ${halaman.nomor}")
        }
        assertEquals(JUMLAH_UNIT_DATA_V1, daftar.jumlah)
    }

    @Test
    fun br01UnitBerurutanTanpaCelahTanpaTumpangTindihDanBerakhirDiAkhirAyat() {
        val dariUnit = (1..daftar.jumlah).flatMap { assertNotNull(daftar.unit(IdUnit(it))).ayat }
        assertEquals(mushaf.halaman.flatMap { it.ayat }, dariUnit)
        for (urutan in 1..daftar.jumlah) {
            val unit = assertNotNull(daftar.unit(IdUnit(urutan)))
            assertTrue(unit.ayat.isNotEmpty() && unit.ayat.sumOf { it.jumlahKataHitung } > 0, "unit $urutan")
        }
    }

    @Test
    fun br01UnitTidakMelebihiSeparuhKataHalamanKecualiIsinyaSatuAyatPanjang() {
        // Contoh nyata: halaman 575 punya satu ayat 78 kata dari 127 kata; ayat itu memang harus jadi unit sendiri.
        mushaf.halaman.filter { it.ayat.size >= BANYAK_AYAT_UJI_SEIMBANG }.forEach { halaman ->
            val total = halaman.ayat.sumOf { it.jumlahKataHitung }
            daftar.unitDiHalaman(halaman.nomor).forEach { unit ->
                val kata = unit.ayat.sumOf { it.jumlahKataHitung }
                assertTrue(kata * 2 <= total || unit.ayat.size == 1, "halaman ${halaman.nomor}")
            }
        }
    }

    @Test
    fun br21EmpatKataPertamaAyatSatuAdalahBasmalahDi112Surat() {
        val syaddah = '\u0651'

        fun kunci(ayat: Ayat) = ayat.kata.take(JUMLAH_KATA_BASMALAH).map { kata -> kata.filter { it != syaddah } }
        val semua = mushaf.halaman.flatMap { it.ayat }.associateBy { it.surat to it.nomor }
        val basmalah = kunci(assertNotNull(semua[1 to 1]))
        val berBasmalah = semua.values.filter { it.jumlahKataBasmalah > 0 }
        assertEquals(112, berBasmalah.size)
        berBasmalah.forEach { assertEquals(basmalah, kunci(it), "surat ${it.surat}") }
    }

    @Test
    fun l07SemuaKataHasilSusunanSamaDenganKataSumberDiTigaLebar() {
        val penyusun = PenyusunLebarLayar(jarakKata = 1f)
        val pengukur = PengukurKata { it.length.toFloat() }
        mushaf.halaman.forEach { halaman ->
            val asli = halaman.ayat.flatMap { it.kata }
            listOf(20f, 40f, 80f).forEach { lebar ->
                val tampil = penyusun.susun(halaman, lebar, pengukur).flatMap { it.kata }.map { it.teks }
                assertEquals(asli, tampil, "halaman ${halaman.nomor} lebar $lebar")
            }
        }
    }

    @Test
    fun daftarIsiCocokDenganDataAyat() {
        val jumlahAyatDiData =
            mushaf.halaman
                .flatMap { it.ayat }
                .groupingBy { it.surat }
                .eachCount()
        isi.surat.forEach { assertEquals(jumlahAyatDiData[it.nomor], it.jumlahAyat, "surat ${it.nomor}") }
        isi.juz.forEach { assertNotNull(daftar.unitDiAyat(it.surat, it.ayat), "juz ${it.juz}") }
        assertEquals(1, daftar.unitDiAyat(isi.juz.first().surat, isi.juz.first().ayat)?.halaman)
    }

    private companion object {
        const val JUMLAH_UNIT_DATA_V1 = 1810
        const val BANYAK_AYAT_UJI_SEIMBANG = 10
    }
}
