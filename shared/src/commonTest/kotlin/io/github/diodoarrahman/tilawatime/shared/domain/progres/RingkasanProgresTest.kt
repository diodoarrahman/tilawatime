package io.github.diodoarrahman.tilawatime.shared.domain.progres

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca
import kotlin.test.Test
import kotlin.test.assertEquals

private const val HARI_INI = 100L
private const val JUMLAH_UNIT_UJI = 10
private const val PENANDA_UJI = 4
private val PETA_UJI = PetaMushaf(JUMLAH_UNIT_UJI, emptyList())

class RingkasanProgresTest {
    @Test
    fun br17br23RingkasanMenyatukanStreakMingguJedaDanLencana() {
        val catatan =
            listOf(
                CatatanUnit(IdUnit(1), ModeBaca.SUARA, HARI_INI - 2),
                CatatanUnit(IdUnit(2), ModeBaca.SUARA, HARI_INI - 1),
                CatatanUnit(IdUnit(3), ModeBaca.TANPA_SUARA, HARI_INI),
            )

        val ringkasan = ringkasanProgres(catatan, listOf(HARI_INI), PENANDA_UJI, HARI_INI, PETA_UJI)

        assertEquals(30, ringkasan.persenKhatam)
        assertEquals(3, ringkasan.streakBerjalan)
        assertEquals(3, ringkasan.bagianMingguIni)
        assertEquals(1, ringkasan.jedaDaruratMingguIni)
        assertEquals(listOf(0, 0, 0, 0, 1, 1, 1), ringkasan.bagianPerHari)
        assertEquals(setOf<Lencana>(Lencana.Streak(3)), ringkasan.lencana)
    }

    @Test
    fun br22SetelahKhatamPenandaKembaliSatuDanPersenNol() {
        assertEquals(
            0,
            ringkasanProgres(emptyList(), emptyList(), 1, HARI_INI, PETA_UJI).persenKhatam,
        )
    }

    @Test
    fun hariDalamPekanKamisEpochDanSiklusTujuhHari() {
        assertEquals(3, hariDalamPekan(0L)) // 1 Januari 1970 = Kamis
        assertEquals(0, hariDalamPekan(4L)) // Senin
        assertEquals(6, hariDalamPekan(3L)) // Minggu (4 Januari 1970)
        assertEquals(hariDalamPekan(10L), hariDalamPekan(17L))
        assertEquals(2, hariDalamPekan(-1L)) // 31 Desember 1969 = Rabu
    }
}
