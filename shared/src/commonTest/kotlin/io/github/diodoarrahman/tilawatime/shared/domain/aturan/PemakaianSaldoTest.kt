package io.github.diodoarrahman.tilawatime.shared.domain.aturan

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Saldo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PemakaianSaldoTest {
    @Test
    fun br12DurasiDariJamMonotonikBukanJamDinding() {
        // jam dinding dimundurkan 1 jam di tengah sesi; pemakaian tetap 60 detik
        val mulai = Momen(dindingMs = 10_000_000, monotonikMs = 1_000)
        val selesai = Momen(dindingMs = 6_410_000, monotonikMs = 61_000)

        assertEquals(60L, detikPemakaian(mulai, selesai))
    }

    @Test
    fun br12JamDindingDimajukanTidakMenambahPemakaian() {
        val mulai = Momen(dindingMs = 0, monotonikMs = 0)
        val selesai = Momen(dindingMs = 86_400_000, monotonikMs = 5_000)

        assertEquals(5L, detikPemakaian(mulai, selesai))
    }

    @Test
    fun br12SesiYangMelintasiRestartTidakMengurangiSaldo() {
        val mulai = Momen(dindingMs = 0, monotonikMs = 900_000)
        val selesai = Momen(dindingMs = 600_000, monotonikMs = 30_000)

        assertEquals(0L, detikPemakaian(mulai, selesai))
    }

    @Test
    fun br07PemakaianSangatPendekDibulatkanKeDetikTerdekat() {
        val nol = Momen(0, 0)

        assertEquals(0L, detikPemakaian(nol, Momen(0, 499)))
        assertEquals(1L, detikPemakaian(nol, Momen(0, 500)))
        assertEquals(0L, detikPemakaian(nol, nol))
    }

    @Test
    fun br07PemakaianSangatPanjangTidakMeluap() {
        val hasil = detikPemakaian(Momen(0, 0), Momen(0, 30L * 24 * 3_600_000))

        assertEquals(30L * 24 * 3_600, hasil)
        // pemanggil memotongnya ke saldo: tidak pernah negatif (BR-16)
        assertEquals(120L, hitungPengurangan(Saldo(120), hasil))
    }

    @Test
    fun br07PeringatanTampilSekaliSaatMelewatiSatuMenit() {
        assertTrue(perluPeringatan(Saldo(75), Saldo(55)))
        assertTrue(perluPeringatan(Saldo(61), Saldo(60)))
        assertFalse(perluPeringatan(Saldo(55), Saldo(45)))
        assertFalse(perluPeringatan(Saldo(60), Saldo(59)))
        assertFalse(perluPeringatan(Saldo(300), Saldo(290)))
    }
}
