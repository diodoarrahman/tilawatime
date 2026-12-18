package io.github.diodoarrahman.tilawatime.shared.data.mushaf

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class PembacaBundelTest {
    private val mushaf = PembacaBundelMushaf.baca(jsonBundelTiruan())

    @Test
    fun bundelDibacaMenjadi604HalamanDan6236Ayat() {
        assertEquals(JUMLAH_HALAMAN, mushaf.halaman.size)
        assertEquals(JUMLAH_AYAT, mushaf.halaman.sumOf { it.ayat.size })
        assertEquals(
            "kata0 kataB0 kataC0 kataD0 kataE0",
            mushaf
                .halaman(1)
                .ayat
                .first()
                .teks,
        )
    }

    @Test
    fun bundelDenganFormatLainDitolak() {
        assertFailsWith<BundelMushafRusak> { PembacaBundelMushaf.baca(jsonBundelTiruan(format = 2)) }
    }

    @Test
    fun bundelBukanJsonDitolak() {
        assertFailsWith<BundelMushafRusak> { PembacaBundelMushaf.baca("bukan json") }
    }

    @Test
    fun bundelDenganHalamanKurangDitolak() {
        val kurang = jsonBundelTiruan(jumlahHalaman = JUMLAH_HALAMAN - 1)
        assertFailsWith<BundelMushafRusak> { PembacaBundelMushaf.baca(kurang) }
    }

    @Test
    fun br01UnitBernomorBerurutanDariSatuTanpaCelah() {
        val daftar = DaftarUnit(mushaf)
        val semua = (1..daftar.jumlah).map { assertNotNull(daftar.unit(IdUnit(it))) }
        assertContentEquals((1..daftar.jumlah).toList(), semua.map { it.id.urutan })
        assertNull(daftar.unit(IdUnit(0)))
        assertNull(daftar.unit(IdUnit(daftar.jumlah + 1)))
    }

    @Test
    fun br01UnitMenutupSemuaAyatSekaliSajaBerurutan() {
        val daftar = DaftarUnit(mushaf)
        val dariUnit = (1..daftar.jumlah).flatMap { assertNotNull(daftar.unit(IdUnit(it))).ayat }
        assertEquals(mushaf.halaman.flatMap { it.ayat }, dariUnit)
    }

    @Test
    fun br01TiapHalamanPunyaTigaUnitDanJumlahTotalDariData() {
        val daftar = DaftarUnit(mushaf)
        assertEquals(JUMLAH_HALAMAN * MAKS_UNIT_PER_HALAMAN, daftar.jumlah)
        assertEquals(3, daftar.unitDiHalaman(1).size)
    }

    @Test
    fun unitDiAyatMenemukanUnitPemilikAyat() {
        val daftar = DaftarUnit(mushaf)
        val ayat = mushaf.halaman(10).ayat.last()
        val unit = assertNotNull(daftar.unitDiAyat(ayat.surat, ayat.nomor))
        assertEquals(10, unit.halaman)
        assertNull(daftar.unitDiAyat(999, 1))
    }
}
