package io.github.diodoarrahman.tilawatime.shared.domain.aturan

import kotlin.test.Test
import kotlin.test.assertEquals

class StreakTest {
    private val hariIni = 100L

    @Test
    fun br17TanpaUnitSamaSekaliStreakNol() {
        assertEquals(0, streakBerjalan(emptySet(), hariIni))
    }

    @Test
    fun br17SatuUnitHariIniMembuatStreakSatu() {
        assertEquals(1, streakBerjalan(setOf(100L), hariIni))
    }

    @Test
    fun br17HariBerturutBertambah() {
        assertEquals(3, streakBerjalan(setOf(98L, 99L, 100L), hariIni))
    }

    @Test
    fun br17HariIniBelumMembacaBelumMemutusStreak() {
        assertEquals(2, streakBerjalan(setOf(98L, 99L), hariIni))
    }

    @Test
    fun br17HariTanpaUnitMemutusStreak() {
        assertEquals(1, streakBerjalan(setOf(97L, 98L, 100L), hariIni))
        assertEquals(0, streakBerjalan(setOf(97L, 98L), hariIni))
    }

    @Test
    fun br17HariDiMasaDepanDiabaikan() {
        assertEquals(1, streakBerjalan(setOf(100L, 101L, 102L), hariIni))
        assertEquals(0, streakBerjalan(setOf(101L), hariIni))
    }

    @Test
    fun br17StreakPanjangSetahunTidakMeluap() {
        val hari = (1L..365L).toSet()
        assertEquals(365, streakBerjalan(hari, 365L))
    }
}
