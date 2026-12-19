package io.github.diodoarrahman.tilawatime.shared.data.pengaturan

import io.github.diodoarrahman.tilawatime.shared.domain.aturan.MENIT_PER_UNIT_BAWAAN
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.ZonaWaktu
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val MS_PER_HARI = 86_400_000L
private const val HARI_UJI = 100L
private const val MENIT_BARU = 15
private const val MENIT_DI_LUAR_BATAS_ATAS = 16
private const val MENIT_DI_LUAR_BATAS_BAWAH = 4

/** Laci pengaturan palsu di memori. */
private class PengaturanPalsu : PengaturanDao {
    val baris = MutableStateFlow<PengaturanEntity?>(null)

    override suspend fun ambil(): PengaturanEntity? = baris.value

    override fun amati(): Flow<PengaturanEntity?> = baris

    override suspend fun simpan(pengaturan: PengaturanEntity) {
        baris.value = pengaturan
    }
}

class PenyimpananPengaturanTest {
    private val dao = PengaturanPalsu()
    private var sekarangMs = HARI_UJI * MS_PER_HARI + MS_PER_HARI / 2
    private val simpanan = PenyimpananPengaturan(dao, { Momen(sekarangMs, 0L) }, ZonaWaktu { 0L })

    @Test
    fun br02BelumPernahDisimpanMemakaiBawaan10Menit() =
        runTest {
            assertEquals(MENIT_PER_UNIT_BAWAAN, simpanan.muat().menitBerlaku)
            assertEquals(MENIT_PER_UNIT_BAWAAN, simpanan.menitPada(HARI_UJI).menit)
        }

    @Test
    fun br02PerubahanHariIniBaruBerlakuBesok() =
        runTest {
            assertTrue(simpanan.ubahMenitPerUnit(MENIT_BARU))

            assertEquals(MENIT_PER_UNIT_BAWAAN, simpanan.menitPada(HARI_UJI).menit)
            assertEquals(MENIT_BARU, simpanan.menitPada(HARI_UJI + 1).menit)
            val tampil = simpanan.muat()
            assertEquals(MENIT_PER_UNIT_BAWAAN, tampil.menitBerlaku)
            assertEquals(MENIT_BARU, tampil.menitTertunda)
        }

    @Test
    fun br02PerubahanBertahanSetelahDibacaUlangDariLaci() =
        runTest {
            simpanan.ubahMenitPerUnit(MENIT_BARU)

            val bacaUlang = PenyimpananPengaturan(dao, { Momen(sekarangMs, 0L) }, ZonaWaktu { 0L })

            assertEquals(MENIT_BARU, bacaUlang.menitPada(HARI_UJI + 1).menit)
        }

    @Test
    fun br02HariBerikutnyaMenitBaruSudahBerlakuDanTidakLagiTertunda() =
        runTest {
            simpanan.ubahMenitPerUnit(MENIT_BARU)
            sekarangMs += MS_PER_HARI

            val tampil = simpanan.muat()

            assertEquals(MENIT_BARU, tampil.menitBerlaku)
            assertNull(tampil.menitTertunda)
        }

    @Test
    fun br02DuaPerubahanDalamSehariMemakaiYangTerakhirBesokDanLamaHariIni() =
        runTest {
            simpanan.ubahMenitPerUnit(MENIT_BARU)
            simpanan.ubahMenitPerUnit(MENIT_PER_UNIT_BAWAAN + 1)

            assertEquals(MENIT_PER_UNIT_BAWAAN, simpanan.menitPada(HARI_UJI).menit)
            assertEquals(MENIT_PER_UNIT_BAWAAN + 1, simpanan.menitPada(HARI_UJI + 1).menit)
        }

    @Test
    fun br02NilaiDiLuarLimaSampaiLimaBelasDitolakDanTidakMengubahApaPun() =
        runTest {
            assertFalse(simpanan.ubahMenitPerUnit(MENIT_DI_LUAR_BATAS_ATAS))
            assertFalse(simpanan.ubahMenitPerUnit(MENIT_DI_LUAR_BATAS_BAWAH))

            assertNull(dao.baris.value)
            assertEquals(MENIT_PER_UNIT_BAWAAN, simpanan.menitPada(HARI_UJI + 1).menit)
        }

    @Test
    fun br19PersetujuanAnalitikDanCrashBawaanMati() =
        runTest {
            val awal = simpanan.muat()
            assertFalse(awal.analitikSetuju)
            assertFalse(awal.crashSetuju)
            assertFalse(awal.onboardingSelesai)

            simpanan.tandaiOnboardingSelesai()

            val sesudah = simpanan.muat()
            assertFalse(sesudah.analitikSetuju)
            assertFalse(sesudah.crashSetuju)
            assertTrue(sesudah.onboardingSelesai)
        }

    @Test
    fun br19PersetujuanTersimpanTerpisahDanBisaDicabut() =
        runTest {
            simpanan.setAnalitikSetuju(true)
            assertTrue(simpanan.muat().analitikSetuju)
            assertFalse(simpanan.muat().crashSetuju)

            simpanan.setCrashSetuju(true)
            simpanan.setAnalitikSetuju(false)

            val tampil = simpanan.amati().first()
            assertFalse(tampil.analitikSetuju)
            assertTrue(tampil.crashSetuju)
        }

    @Test
    fun br02NilaiTersimpanYangRusakJatuhKeBawaanBukanMacet() =
        runTest {
            dao.baris.value =
                PengaturanEntity(
                    menitBerlaku = 99,
                    menitTertunda = 0,
                    hariTertundaBerlaku = HARI_UJI,
                    onboardingSelesai = true,
                    analitikSetuju = false,
                    crashSetuju = false,
                )

            assertEquals(MENIT_PER_UNIT_BAWAAN, simpanan.menitPada(HARI_UJI + 1).menit)
        }
}
