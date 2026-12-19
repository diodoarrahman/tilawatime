package io.github.diodoarrahman.tilawatime.shared.data.mushaf

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val FOLDER_BUNDEL = "../composeApp/src/commonMain/composeResources/files/mushaf/"

/** Memeriksa pemetaan unit ke juz pada data bundel asli (BR-23). Berjalan dari folder modul `shared`. */
class UnitPerJuzTest {
    private val daftarUnit =
        DaftarUnit(PembacaBundelMushaf.baca(File(FOLDER_BUNDEL + "mushaf.json").readText(Charsets.UTF_8)))
    private val daftarIsi = DaftarIsi.baca(File(FOLDER_BUNDEL + "daftar.json").readText(Charsets.UTF_8))
    private val perJuz = daftarUnit.unitPerJuz(daftarIsi)

    @Test
    fun br23SetiapUnitMasukMinimalSatuJuzDanSemuaJuzPunyaUnit() {
        assertEquals(JUMLAH_JUZ, perJuz.size)
        assertTrue(perJuz.all { it.isNotEmpty() })
        assertEquals((1..daftarUnit.jumlah).toSet(), perJuz.flatten().toSet())
    }

    @Test
    fun br23JuzPertamaDimulaiDariUnitSatuDanJuzTerakhirBerakhirDiUnitTerakhir() {
        assertTrue(1 in perJuz.first())
        assertTrue(daftarUnit.jumlah in perJuz.last())
    }

    @Test
    fun br23UrutanJuzTidakMundur() {
        perJuz.zipWithNext().forEach { (a, b) -> assertTrue(a.max() <= b.max() && a.min() <= b.min()) }
    }
}
