package io.github.diodoarrahman.tilawatime.shared.verifikasi

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Jam
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.AyatDiperiksa
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.Kesiapan
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PermintaanPeriksa
import io.github.diodoarrahman.tilawatime.shared.verifikasi.sementara.MS_MINIMAL_PER_KATA
import io.github.diodoarrahman.tilawatime.shared.verifikasi.sementara.MS_MINIMAL_TERKECIL
import io.github.diodoarrahman.tilawatime.shared.verifikasi.sementara.PemeriksaSementara
import io.github.diodoarrahman.tilawatime.shared.verifikasi.sementara.waktuMinimalMs
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PemeriksaSementaraTest {
    private fun permintaan(jumlahKata: Int) =
        PermintaanPeriksa(IdUnit(1), listOf(AyatDiperiksa(1, 1, List(jumlahKata) { "k$it" })))

    private fun TestScope.jamPalsu() = Jam { Momen(dindingMs = currentTime, monotonikMs = currentTime) }

    @Test
    fun waktuMinimalTidakKurangDariBatasTerkecil() {
        assertEquals(MS_MINIMAL_TERKECIL, waktuMinimalMs(permintaan(jumlahKata = 3)))
    }

    @Test
    fun waktuMinimalBertambahPerKataUntukUnitPanjang() {
        val banyak = 100
        assertEquals(banyak * MS_MINIMAL_PER_KATA, waktuMinimalMs(permintaan(banyak)))
    }

    @Test
    fun kesiapanSelaluSiap() =
        runTest {
            assertEquals(Kesiapan.SIAP, PemeriksaSementara(jamPalsu()).kesiapan())
        }

    @Test
    fun belumBolehSelesaiSebelumWaktuMinimalLewat() =
        runTest {
            val pertama = PemeriksaSementara(jamPalsu()).periksa(permintaan(3)).first()
            assertFalse(pertama.bolehSelesai)
            assertEquals(MS_MINIMAL_TERKECIL, pertama.sisaTungguMs)
            assertEquals(MS_MINIMAL_TERKECIL, pertama.totalTungguMs)
        }

    @Test
    fun bolehSelesaiSetelahWaktuMinimalLewatDanFlowBerakhir() =
        runTest {
            val semua = PemeriksaSementara(jamPalsu()).periksa(permintaan(3)).toList()
            val akhir = semua.last()
            assertTrue(akhir.bolehSelesai)
            assertEquals(0L, akhir.sisaTungguMs)
            assertTrue(semua.dropLast(1).none { it.bolehSelesai })
            assertTrue(currentTime >= MS_MINIMAL_TERKECIL)
        }

    @Test
    fun sisaTungguMenurunMonoton() =
        runTest {
            val sisa = PemeriksaSementara(jamPalsu()).periksa(permintaan(3)).toList().map { it.sisaTungguMs }
            assertEquals(sisa.sortedDescending(), sisa)
        }

    @Test
    fun keadaanMelaporkanJumlahAyatDanTidakAdaAyatTerverifikasi() =
        runTest {
            val keadaan = PemeriksaSementara(jamPalsu()).periksa(permintaan(3)).first()
            assertEquals(1, keadaan.jumlahAyat)
            assertTrue(keadaan.ayatTerverifikasi.isEmpty())
        }
}
