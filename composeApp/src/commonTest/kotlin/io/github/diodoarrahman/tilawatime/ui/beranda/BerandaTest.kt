package io.github.diodoarrahman.tilawatime.ui.beranda

import kotlin.test.Test
import kotlin.test.assertEquals

private const val HARI_INI = 50L

class BerandaTest {
    @Test
    fun br17BarisTujuhHariMenandaiHariDenganBagianSelesaiDariTerlamaKeHariIni() {
        val hari = setOf(HARI_INI, HARI_INI - 1, HARI_INI - 3, HARI_INI - 7)

        assertEquals(
            listOf(false, false, false, true, false, true, true),
            tujuhHariSelesai(hari, HARI_INI),
        )
    }

    @Test
    fun br17TanpaRiwayatSemuaHariKosong() {
        assertEquals(List(7) { false }, tujuhHariSelesai(emptySet(), HARI_INI))
    }

    @Test
    fun br10MenitTeksMenampilkanSetengahMenitDenganKoma() {
        assertEquals("5", menitTeks(300L))
        assertEquals("2,5", menitTeks(150L))
        assertEquals("7,5", menitTeks(450L))
    }

    @Test
    fun teksBerandaTanpaNamaPenggunaDanMenyebutBagian() {
        assertEquals("Siap baca 1 bagian hari ini?", TeksBeranda.AJAKAN)
        assertEquals("3 aplikasi dikunci", TeksBeranda.aplikasiDikunci(3))
        assertEquals("Bisa ditabung sampai 120", TeksBeranda.bisaDitabung(120))
    }
}
