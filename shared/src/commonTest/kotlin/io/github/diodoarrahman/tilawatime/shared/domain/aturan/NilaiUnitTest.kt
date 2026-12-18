package io.github.diodoarrahman.tilawatime.shared.domain.aturan

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NilaiUnitTest {
    private val hari = 100L

    @Test
    fun br01UnitBawaanMemberi10Menit() {
        assertEquals(600L, detikPerUnit(MenitPerUnit.Bawaan, ModeBaca.SUARA))
    }

    @Test
    fun br02NilaiDiLuar5Sampai15Ditolak() {
        assertNull(MenitPerUnit.atau(4))
        assertNull(MenitPerUnit.atau(16))
        assertEquals(5, MenitPerUnit.atau(5)?.menit)
        assertEquals(15, MenitPerUnit.atau(15)?.menit)
    }

    @Test
    fun br02PerubahanBaruBerlakuBesok() {
        val lima = checkNotNull(MenitPerUnit.atau(15))
        val pengaturan = PengaturanMenitPerUnit().diubah(lima, hariIni = hari)

        assertEquals(10, pengaturan.menitPada(hari).menit)
        assertEquals(15, pengaturan.menitPada(hari + 1).menit)
    }

    @Test
    fun br02PerubahanKeduaDiHariSamaMenggantikanYangPertama() {
        val a = checkNotNull(MenitPerUnit.atau(7))
        val b = checkNotNull(MenitPerUnit.atau(12))
        val pengaturan = PengaturanMenitPerUnit().diubah(a, hari).diubah(b, hari)

        assertEquals(10, pengaturan.menitPada(hari).menit)
        assertEquals(12, pengaturan.menitPada(hari + 1).menit)
    }

    @Test
    fun br02PerubahanBerikutnyaMemakaiNilaiYangSudahBerlakuSebagaiDasar() {
        val a = checkNotNull(MenitPerUnit.atau(7))
        val b = checkNotNull(MenitPerUnit.atau(12))
        val pengaturan = PengaturanMenitPerUnit().diubah(a, hari).diubah(b, hari + 1)

        assertEquals(7, pengaturan.menitPada(hari + 1).menit)
        assertEquals(12, pengaturan.menitPada(hari + 2).menit)
    }

    @Test
    fun br10TanpaSuaraMemberiSetengah() {
        assertEquals(300L, detikPerUnit(MenitPerUnit.Bawaan, ModeBaca.TANPA_SUARA))
    }

    @Test
    fun br10WaktuMinimalTanpaSuaraAdalah30Detik() {
        assertEquals(30_000L, WAKTU_MINIMAL_TANPA_SUARA_MS)
    }

    @Test
    fun br10SelesaiSebelumWaktuMinimalTidakDihitung() {
        assertFalse(memenuhiWaktuMinimal(durasiMs = 9_999, waktuMinimalMs = 10_000))
        assertTrue(memenuhiWaktuMinimal(durasiMs = 10_000, waktuMinimalMs = 10_000))
    }
}
