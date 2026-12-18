package io.github.diodoarrahman.tilawatime.shared.data.mushaf

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.HasilUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KhatamMushafTest {
    private val jumlah = 10

    private fun unit(urutan: Int) = UnitBaca(IdUnit(urutan), halaman = 1, ayat = emptyList())

    @Test
    fun br22UnitTerakhirYangBertambahMemicuKhatam() {
        assertTrue(membuatKhatam(unit(jumlah), HasilUnit.Bertambah(detik = 600, terpotongBatas = false), jumlah))
    }

    @Test
    fun br22UnitSelainTerakhirTidakMemicuKhatam() {
        assertFalse(membuatKhatam(unit(jumlah - 1), HasilUnit.Bertambah(detik = 600, terpotongBatas = false), jumlah))
    }

    @Test
    fun br22UnitTerakhirYangDitolakTidakMemicuKhatam() {
        assertFalse(membuatKhatam(unit(jumlah), HasilUnit.SudahDibacaDalam24Jam, jumlah))
        assertFalse(membuatKhatam(unit(jumlah), HasilUnit.BelumMencapaiWaktuMinimal, jumlah))
        assertFalse(membuatKhatam(unit(jumlah), HasilUnit.BukanUnitDiPenanda, jumlah))
    }
}
