package io.github.diodoarrahman.tilawatime.shared.domain.progres

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private const val JUMLAH_UNIT_UJI = 10

private fun catat(
    unit: Int,
    hari: Long,
    mode: ModeBaca = ModeBaca.SUARA,
) = CatatanUnit(IdUnit(unit), mode, hari)

class LencanaTest {
    @Test
    fun br23StreakTujuhLaluPutusTetapMemegangLencanaTigaDanTujuh() {
        // 7 hari berturut-turut (hari 1..7), lalu putus, lalu hanya 1 hari.
        val catatan = (1..7).map { catat(1, it.toLong()) } + catat(1, 20L)

        val lencana = lencanaTercapai(catatan, emptyList(), JUMLAH_UNIT_UJI)

        assertTrue(Lencana.Streak(3) in lencana)
        assertTrue(Lencana.Streak(7) in lencana)
        assertFalse(Lencana.Streak(30) in lencana)
    }

    @Test
    fun br17StreakMenghitungHariTanpaSuaraTetapiTidakMenambahJuzAtauKhatam() {
        val catatan = (1..3).map { catat(JUMLAH_UNIT_UJI, it.toLong(), ModeBaca.TANPA_SUARA) }

        val lencana = lencanaTercapai(catatan, listOf(setOf(JUMLAH_UNIT_UJI)), JUMLAH_UNIT_UJI)

        assertTrue(Lencana.Streak(3) in lencana)
        assertFalse(Lencana.Juz(1) in lencana)
        assertFalse(Lencana.Khatam in lencana)
    }

    @Test
    fun br23SatuJuzSelesaiBersuaraMemberiLencanaJuz1TetapiBelumJuz5() {
        val unitPerJuz = listOf(setOf(1, 2), setOf(3))
        val catatan = listOf(catat(1, 1L), catat(2, 1L))

        val lencana = lencanaTercapai(catatan, unitPerJuz, JUMLAH_UNIT_UJI)

        assertTrue(Lencana.Juz(1) in lencana)
        assertFalse(Lencana.Juz(5) in lencana)
    }

    @Test
    fun br22br23UnitTerakhirBersuaraMemberiLencanaKhatam() {
        val lencana = lencanaTercapai(listOf(catat(JUMLAH_UNIT_UJI, 1L)), emptyList(), JUMLAH_UNIT_UJI)

        assertTrue(Lencana.Khatam in lencana)
    }

    @Test
    fun br23TanpaBacaanTidakAdaLencana() {
        assertEquals(emptySet(), lencanaTercapai(emptyList(), emptyList(), JUMLAH_UNIT_UJI))
    }

    @Test
    fun br23LencanaBaruHanyaYangBelumAdaSebelumnya() {
        val sebelum = setOf<Lencana>(Lencana.Streak(3))
        val sesudah = setOf<Lencana>(Lencana.Streak(3), Lencana.Streak(7), Lencana.Khatam)

        assertEquals(listOf(Lencana.Streak(7), Lencana.Khatam), lencanaBaru(sebelum, sesudah))
        assertEquals(emptyList(), lencanaBaru(sesudah, sesudah))
    }
}
