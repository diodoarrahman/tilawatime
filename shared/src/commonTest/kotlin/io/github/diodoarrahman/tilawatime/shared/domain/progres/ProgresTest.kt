package io.github.diodoarrahman.tilawatime.shared.domain.progres

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca
import kotlin.test.Test
import kotlin.test.assertEquals

private const val HARI_INI = 100L
private const val JUMLAH_UNIT_UJI = 1810

private fun catat(
    unit: Int,
    hari: Long,
    mode: ModeBaca = ModeBaca.SUARA,
) = CatatanUnit(IdUnit(unit), mode, hari)

class ProgresTest {
    @Test
    fun persenMenujuKhatamDibulatkanKeBawahDanTerbatas0Sampai100() {
        assertEquals(0, persenMenujuKhatam(0, JUMLAH_UNIT_UJI))
        assertEquals(0, persenMenujuKhatam(17, JUMLAH_UNIT_UJI))
        assertEquals(1, persenMenujuKhatam(19, JUMLAH_UNIT_UJI))
        assertEquals(50, persenMenujuKhatam(905, JUMLAH_UNIT_UJI))
        assertEquals(100, persenMenujuKhatam(JUMLAH_UNIT_UJI + 5, JUMLAH_UNIT_UJI))
        assertEquals(0, persenMenujuKhatam(10, 0))
    }

    @Test
    fun br17BagianPerHariMenghitungSuaraDanTanpaSuaraDanHariKosongNol() {
        val catatan =
            listOf(
                catat(1, HARI_INI),
                catat(2, HARI_INI, ModeBaca.TANPA_SUARA),
                catat(3, HARI_INI - 2),
                catat(4, HARI_INI - 6),
                catat(5, HARI_INI - 7),
            )

        // Urutan: 6 hari lalu ... hari ini. Hari ke-7 mundur (HARI_INI - 7) berada di luar grafik.
        assertEquals(listOf(1, 0, 0, 0, 1, 0, 2), bagianPerHari(catatan, HARI_INI))
    }

    @Test
    fun bagianMingguIniMemakaiTujuhHariTerakhirTermasukHariIni() {
        val catatan = listOf(catat(1, HARI_INI), catat(2, HARI_INI - 6), catat(3, HARI_INI - 7))

        assertEquals(2, bagianMingguIni(catatan, HARI_INI))
    }

    @Test
    fun jedaDaruratMingguIniHanyaMenghitungTujuhHariTerakhir() {
        val jeda = listOf(HARI_INI, HARI_INI - 6, HARI_INI - 7, HARI_INI + 1)

        assertEquals(2, jedaDaruratMingguIni(jeda, HARI_INI))
    }

    @Test
    fun br17StreakTerpanjangMengambilDeretTerpanjangWalauSudahPutus() {
        val hari = setOf(10L, 11L, 12L, 13L, 14L, 20L, 21L, 40L)

        assertEquals(5, streakTerpanjang(hari))
        assertEquals(0, streakTerpanjang(emptySet()))
        assertEquals(1, streakTerpanjang(setOf(7L)))
    }

    @Test
    fun br23JuzSelesaiHanyaDariUnitBersuaraDanSemuaUnitJuzItu() {
        val unitPerJuz = listOf(setOf(1, 2), setOf(3, 4), emptySet())
        val catatan =
            listOf(
                catat(1, HARI_INI),
                catat(2, HARI_INI),
                catat(3, HARI_INI),
                catat(4, HARI_INI, ModeBaca.TANPA_SUARA),
            )

        // Juz 1 lengkap (suara). Juz 2: unit 4 hanya tanpa suara, jadi belum. Juz kosong tidak dihitung.
        assertEquals(1, juzSelesai(catatan, unitPerJuz))
    }
}
