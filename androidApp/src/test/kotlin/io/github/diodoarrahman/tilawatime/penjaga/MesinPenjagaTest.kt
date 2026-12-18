package io.github.diodoarrahman.tilawatime.penjaga

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MesinPenjagaTest {
    private val ig = "com.instagram.android"
    private val tiktok = "com.tiktok"
    private val blokir = setOf(ig, tiktok)
    private val mesin = MesinPenjaga()

    private fun detik(d: Long) = Momen(dindingMs = 1_000_000 + d * 1000, monotonikMs = d * 1000)

    private fun tik(
        paket: String?,
        saldo: Long,
        d: Long,
        jeda: Set<String> = emptySet(),
    ) = mesin.tik(MasukanPenjaga(paket, blokir, jeda, saldo, detik(d)))

    @Test
    fun br07AplikasiBukanBlokirTidakMenghasilkanAksi() {
        assertTrue(tik("com.whatsapp", 600, 0).isEmpty())
        assertTrue(tik("com.whatsapp", 600, 10).isEmpty())
    }

    @Test
    fun br07PemakaianDicatatTiapLimaDetikDenganJamMonotonik() {
        tik(ig, 600, 0)
        assertTrue(tik(ig, 600, 4).isEmpty())
        val aksi = tik(ig, 600, 5)
        assertEquals(listOf(AksiPenjaga.CatatPemakaian(ig, detik(0), detik(5))), aksi)
    }

    @Test
    fun br07PotonganTerakhirDicatatSaatAplikasiDitinggalkan() {
        tik(ig, 600, 0)
        val aksi = tik(null, 600, 3)
        assertEquals(listOf(AksiPenjaga.CatatPemakaian(ig, detik(0), detik(3))), aksi)
    }

    @Test
    fun br07LayarMatiTidakMencatatSetelahnya() {
        tik(ig, 600, 0)
        tik(null, 600, 2)
        assertTrue(tik(null, 600, 100).isEmpty())
    }

    @Test
    fun br07BerpindahAntarAplikasiDiblokirMencatatYangLama() {
        tik(ig, 600, 0)
        val aksi = tik(tiktok, 600, 2)
        assertEquals(listOf(AksiPenjaga.CatatPemakaian(ig, detik(0), detik(2))), aksi)
    }

    @Test
    fun br07SaldoNolMenampilkanPencegatSekaliTanpaMencatat() {
        assertEquals(listOf(AksiPenjaga.TampilkanPencegat(ig)), tik(ig, 0, 0))
        assertTrue(tik(ig, 0, 1).isEmpty())
    }

    @Test
    fun br07PencegatDilepasSaatAplikasiDiblokirTidakTampil() {
        tik(ig, 0, 0)
        assertEquals(listOf(AksiPenjaga.SembunyikanPencegat), tik(null, 0, 1))
    }

    @Test
    fun br07PencegatUntukAplikasiLainTampilLagi() {
        tik(ig, 0, 0)
        assertEquals(listOf(AksiPenjaga.TampilkanPencegat(tiktok)), tik(tiktok, 0, 1))
    }

    @Test
    fun br07PeringatanMunculSekaliSaatSaldoSatuMenit() {
        tik(ig, 120, 0)
        assertEquals(listOf(AksiPenjaga.Peringatkan), tik(ig, 60, 1))
        assertTrue(tik(ig, 59, 2).isEmpty())
    }

    @Test
    fun br07PeringatanMunculLagiSetelahSaldoBertambahLaluTurun() {
        tik(ig, 60, 0)
        tik(null, 600, 1)
        tik(ig, 600, 2)
        assertTrue(AksiPenjaga.Peringatkan in tik(ig, 60, 3))
    }

    @Test
    fun br07SaldoHabisDiTengahPotonganMenampilkanPencegatDanMencatat() {
        tik(ig, 4, 0)
        val aksi = tik(ig, 4, 4)
        assertEquals(
            listOf(AksiPenjaga.CatatPemakaian(ig, detik(0), detik(4)), AksiPenjaga.TampilkanPencegat(ig)),
            aksi,
        )
    }

    @Test
    fun br08AplikasiDalamJedaTidakDihitungDanTidakDicegat() {
        assertTrue(tik(ig, 0, 0, jeda = setOf(ig)).isEmpty())
        assertTrue(tik(ig, 0, 10, jeda = setOf(ig)).isEmpty())
    }

    @Test
    fun br12PerubahanJamDindingTidakMemengaruhiDurasi() {
        mesin.tik(MasukanPenjaga(ig, blokir, emptySet(), 600, Momen(dindingMs = 5_000_000, monotonikMs = 0)))
        val aksi = mesin.tik(MasukanPenjaga(ig, blokir, emptySet(), 600, Momen(dindingMs = 1_000, monotonikMs = 5_000)))
        val catat = aksi.filterIsInstance<AksiPenjaga.CatatPemakaian>().single()
        assertEquals(5_000L, catat.selesai.monotonikMs - catat.mulai.monotonikMs)
    }
}
