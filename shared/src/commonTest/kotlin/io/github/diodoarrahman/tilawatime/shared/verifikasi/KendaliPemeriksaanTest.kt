package io.github.diodoarrahman.tilawatime.shared.verifikasi

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.AyatDiperiksa
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.HasilIzinMikrofon
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.KeadaanPeriksa
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.Kesiapan
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PemeriksaBacaan
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PengendaliMikrofon
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PermintaanPeriksa
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class PemeriksaPalsu(
    var kesiapan: Kesiapan = Kesiapan.SIAP,
) : PemeriksaBacaan {
    var aliran = Channel<KeadaanPeriksa>(Channel.UNLIMITED)
    var jumlahBerhenti = 0

    override suspend fun kesiapan() = kesiapan

    override fun periksa(permintaan: PermintaanPeriksa): Flow<KeadaanPeriksa> = aliran.receiveAsFlow()

    override suspend fun berhenti() {
        jumlahBerhenti++
        aliran.close()
    }
}

private class MikrofonPalsu(
    var hasilIzin: HasilIzinMikrofon = HasilIzinMikrofon.DIIZINKAN,
) : PengendaliMikrofon {
    var layarMenyala = false
    var jumlahBukaPengaturan = 0

    override fun izinDiberikan() = true

    override suspend fun mintaIzin() = hasilIzin

    override fun bukaPengaturan() {
        jumlahBukaPengaturan++
    }

    override fun layarTetapMenyala(aktif: Boolean) {
        layarMenyala = aktif
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class KendaliPemeriksaanTest {
    private val permintaan = PermintaanPeriksa(IdUnit(1), listOf(AyatDiperiksa(2, 1, listOf("a"))))
    private val pemeriksa = PemeriksaPalsu()
    private val mikrofon = MikrofonPalsu()
    private var jumlahSelesai = 0

    private fun kendali(scope: kotlinx.coroutines.CoroutineScope) =
        KendaliPemeriksaan(pemeriksa, mikrofon, permintaan, scope) { jumlahSelesai++ }

    private fun keadaan(
        jumlah: Int,
        boleh: Boolean = false,
    ) = KeadaanPeriksa(ayatTerverifikasi = (0 until jumlah).toSet(), jumlahAyat = 5, bolehSelesai = boleh)

    @Test
    fun tekanMikrofonMulaiMerekamDanLayarTetapMenyala() =
        runTest(UnconfinedTestDispatcher()) {
            val k = kendali(backgroundScope)
            k.tekanMikrofon()
            assertEquals(FaseBaca.MEREKAM, k.tampilan.value.fase)
            assertTrue(mikrofon.layarMenyala)
        }

    @Test
    fun ayatTercentangMengalirKeTampilan() =
        runTest(UnconfinedTestDispatcher()) {
            val k = kendali(backgroundScope)
            k.tekanMikrofon()
            pemeriksa.aliran.send(keadaan(2))
            assertEquals(
                setOf(0, 1),
                k.tampilan.value.keadaan
                    ?.ayatTerverifikasi,
            )
        }

    @Test
    fun tanpaIzinTampilkanPenjelasanLaluMintaIzinDanMulaiMerekam() =
        runTest(UnconfinedTestDispatcher()) {
            pemeriksa.kesiapan = Kesiapan.BUTUH_IZIN_MIKROFON
            val k = kendali(backgroundScope)
            k.tekanMikrofon()
            assertEquals(FaseBaca.MINTA_IZIN, k.tampilan.value.fase)
            pemeriksa.kesiapan = Kesiapan.SIAP
            k.setujuiPenjelasanIzin()
            assertEquals(FaseBaca.MEREKAM, k.tampilan.value.fase)
        }

    @Test
    fun izinDitolakBiasaMenampilkanPesanDanBisaDitutup() =
        runTest(UnconfinedTestDispatcher()) {
            pemeriksa.kesiapan = Kesiapan.BUTUH_IZIN_MIKROFON
            mikrofon.hasilIzin = HasilIzinMikrofon.DITOLAK
            val k = kendali(backgroundScope)
            k.tekanMikrofon()
            k.setujuiPenjelasanIzin()
            assertEquals(FaseBaca.IZIN_DITOLAK, k.tampilan.value.fase)
            k.tutupPesan()
            assertEquals(FaseBaca.SIAP, k.tampilan.value.fase)
        }

    @Test
    fun izinDitolakPermanenMenawarkanPengaturan() =
        runTest(UnconfinedTestDispatcher()) {
            pemeriksa.kesiapan = Kesiapan.BUTUH_IZIN_MIKROFON
            mikrofon.hasilIzin = HasilIzinMikrofon.DITOLAK_PERMANEN
            val k = kendali(backgroundScope)
            k.tekanMikrofon()
            k.setujuiPenjelasanIzin()
            assertEquals(FaseBaca.IZIN_DITOLAK_PERMANEN, k.tampilan.value.fase)
            k.bukaPengaturan()
            assertEquals(1, mikrofon.jumlahBukaPengaturan)
        }

    @Test
    fun hpTidakDidukungMenawarkanModeTanpaSuara() =
        runTest(UnconfinedTestDispatcher()) {
            pemeriksa.kesiapan = Kesiapan.TIDAK_DIDUKUNG
            val k = kendali(backgroundScope)
            k.tekanMikrofon()
            assertEquals(FaseBaca.TIDAK_DIDUKUNG, k.tampilan.value.fase)
            assertFalse(mikrofon.layarMenyala)
        }

    @Test
    fun berhentiOlehPenggunaTidakMenyelesaikanUnitWalauSudahBolehSelesai() =
        runTest(UnconfinedTestDispatcher()) {
            val k = kendali(backgroundScope)
            k.tekanMikrofon()
            pemeriksa.aliran.send(keadaan(4, boleh = true))
            k.tekanMikrofon() // tekan lagi = berhenti
            assertEquals(FaseBaca.SIAP, k.tampilan.value.fase)
            assertEquals(0, jumlahSelesai)
            assertFalse(mikrofon.layarMenyala)
        }

    @Test
    fun pemeriksaBerhentiSendiriSetelahLulusMenyelesaikanUnitSekali() =
        runTest(UnconfinedTestDispatcher()) {
            val k = kendali(backgroundScope)
            k.tekanMikrofon()
            pemeriksa.aliran.send(keadaan(4, boleh = true))
            pemeriksa.aliran.close()
            assertEquals(1, jumlahSelesai)
            assertEquals(FaseBaca.SIAP, k.tampilan.value.fase)
        }

    @Test
    fun alirBerakhirTanpaLulusTidakMenyelesaikanUnit() =
        runTest(UnconfinedTestDispatcher()) {
            val k = kendali(backgroundScope)
            k.tekanMikrofon()
            pemeriksa.aliran.send(keadaan(1))
            pemeriksa.aliran.close()
            assertEquals(0, jumlahSelesai)
        }

    @Test
    fun tombolSelesaiMenghentikanPemeriksaDanMencatatUnitSekali() =
        runTest(UnconfinedTestDispatcher()) {
            val k = kendali(backgroundScope)
            k.tekanMikrofon()
            pemeriksa.aliran.send(keadaan(4, boleh = true))
            k.selesai()
            assertEquals(1, jumlahSelesai)
            assertEquals(1, pemeriksa.jumlahBerhenti)
        }

    @Test
    fun layarDitinggalkanMelepasMikrofon() =
        runTest(UnconfinedTestDispatcher()) {
            val k = kendali(backgroundScope)
            k.tekanMikrofon()
            k.batal()
            assertFalse(mikrofon.layarMenyala)
            assertEquals(1, pemeriksa.jumlahBerhenti)
            assertEquals(0, jumlahSelesai)
        }
}
