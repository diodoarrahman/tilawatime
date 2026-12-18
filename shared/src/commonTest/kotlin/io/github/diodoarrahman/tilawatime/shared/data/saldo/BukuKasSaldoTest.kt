package io.github.diodoarrahman.tilawatime.shared.data.saldo

import io.github.diodoarrahman.tilawatime.shared.data.db.BukuKasDao
import io.github.diodoarrahman.tilawatime.shared.data.db.EntriBukuKasEntity
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.MenitPerUnit
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.ZonaWaktu
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.HasilUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Jam
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Saldo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/** Buku kas palsu di memori: hanya bisa menambah, sama seperti DAO asli (BR-16). */
private class BukuKasPalsu : BukuKasDao {
    val baris = MutableStateFlow<List<EntriBukuKasEntity>>(emptyList())

    override suspend fun tambah(entri: EntriBukuKasEntity): Long {
        val id = baris.value.size + 1L
        baris.value = baris.value + entri.copy(id = id)
        return id
    }

    override fun semua(): Flow<List<EntriBukuKasEntity>> = baris

    override suspend fun jumlah(): Long = baris.value.sumOf { it.jumlahDetik }

    override fun jumlahMengalir(): Flow<Long> = baris.map { daftar -> daftar.sumOf { it.jumlahDetik } }

    override suspend fun terakhir(
        alasan: String,
        rujukan: String,
    ): EntriBukuKasEntity? = baris.value.lastOrNull { it.alasan == alasan && it.rujukan == rujukan }

    override fun terakhirMengalir(alasan: String): Flow<EntriBukuKasEntity?> =
        baris.map { daftar -> daftar.lastOrNull { it.alasan == alasan } }

    override suspend fun terakhirDenganAlasan(alasan: String): EntriBukuKasEntity? =
        baris.value.lastOrNull { it.alasan == alasan }

    override suspend fun waktuDinding(alasan: String): List<Long> =
        baris.value.filter { it.alasan == alasan }.map { it.waktuDindingMs }
}

class BukuKasSaldoTest {
    private val jamMs = 3_600_000L
    private val hariMs = 24 * jamMs
    private val dao = BukuKasPalsu()
    private var sekarang = Momen(dindingMs = 100 * hariMs + 8 * jamMs, monotonikMs = 8 * jamMs)
    private val saldoApp = BukuKasSaldo(dao, { sekarang }, ZonaWaktu { 0L })

    private fun maju(ms: Long) {
        sekarang = Momen(sekarang.dindingMs + ms, sekarang.monotonikMs + ms)
    }

    /** Membaca satu unit selama [durasiMs], selesai di [sekarang]. */
    private suspend fun baca(
        unit: Int,
        mode: ModeBaca = ModeBaca.SUARA,
        durasiMs: Long = 60_000,
    ): HasilUnit {
        val selesai = sekarang
        val mulai = selesai.copy(monotonikMs = selesai.monotonikMs - durasiMs)
        return saldoApp.catatUnitSelesai(IdUnit(unit), mode, mulai, selesai)
    }

    private suspend fun saldoDetik() = saldoApp.saldo.first().detik

    @Test
    fun br01UnitBawaanMenambah10MenitDanMenggeserPenandaTilawah() =
        runTest {
            assertEquals(HasilUnit.Bertambah(600, terpotongBatas = false), baca(1))
            assertEquals(600L, saldoDetik())
            assertEquals(IdUnit(2), saldoApp.penandaTilawah.first())
        }

    @Test
    fun br02MenitPerUnitDiambilDariPengaturanHariItu() =
        runTest {
            val lima = checkNotNull(MenitPerUnit.atau(15))
            val app = BukuKasSaldo(dao, { sekarang }, ZonaWaktu { 0L }, { lima })
            val selesai = sekarang

            val hasil = app.catatUnitSelesai(IdUnit(1), ModeBaca.SUARA, selesai, selesai)

            assertEquals(HasilUnit.Bertambah(900, terpotongBatas = false), hasil)
        }

    @Test
    fun br03SaldoTidakMelebihi120Menit() =
        runTest {
            for (unit in 1..11) baca(unit)
            assertEquals(6_600L, saldoDetik())

            val hasil = baca(12)

            assertEquals(HasilUnit.Bertambah(600, terpotongBatas = false), hasil)
            val terpotong = baca(13)
            assertEquals(HasilUnit.Bertambah(0, terpotongBatas = true), terpotong)
            assertEquals(Saldo(7_200), saldoApp.saldo.first())
        }

    @Test
    fun br05UlangUnitSamaDalam24JamTidakMenambah() =
        runTest {
            baca(1)
            maju(12 * jamMs)
            // penanda sudah maju ke unit 2, jadi geser dulu ke unit 1 lewat unit tanpa suara tidak relevan;
            // unit 1 diulang dengan mode suara: BR-05 dicek lebih dulu daripada BR-06
            assertEquals(HasilUnit.SudahDibacaDalam24Jam, baca(1))
            assertEquals(600L, saldoDetik())
        }

    @Test
    fun br06SuaraBukanDiUnitPenandaTidakMenambah() =
        runTest {
            assertEquals(HasilUnit.BukanUnitDiPenanda, baca(5))
            assertEquals(0L, saldoDetik())
            assertEquals(IdUnit(1), saldoApp.penandaTilawah.first())
        }

    @Test
    fun br10TanpaSuaraMemberiSetengahDanButuhWaktuMinimal() =
        runTest {
            assertEquals(HasilUnit.BelumMencapaiWaktuMinimal, baca(1, ModeBaca.TANPA_SUARA, durasiMs = 29_999))
            assertEquals(HasilUnit.Bertambah(300, terpotongBatas = false), baca(1, ModeBaca.TANPA_SUARA, 30_000))
        }

    @Test
    fun br11TanpaSuaraTidakMenggeserPenandaTilawah() =
        runTest {
            baca(1, ModeBaca.TANPA_SUARA, durasiMs = 60_000)

            assertEquals(IdUnit(1), saldoApp.penandaTilawah.first())
            assertEquals(IdUnit(2), saldoApp.penandaTanpaSuara.first())
        }

    @Test
    fun br07PemakaianMengurangiSaldoDariJamMonotonikDanTidakNegatif() =
        runTest {
            baca(1)
            val mulai = sekarang
            // jam dinding dimundurkan sehari; hanya jam monotonik yang dihitung (BR-12)
            val selesai = Momen(mulai.dindingMs - hariMs, mulai.monotonikMs + 90_000)

            saldoApp.catatPemakaian("com.contoh", mulai, selesai)
            assertEquals(510L, saldoDetik())

            saldoApp.catatPemakaian("com.contoh", mulai, mulai.copy(monotonikMs = mulai.monotonikMs + 100 * 60_000))
            assertEquals(0L, saldoDetik())
        }

    @Test
    fun br12PemakaianLintasRestartTidakMengurangiSaldo() =
        runTest {
            baca(1)
            val mulai = sekarang
            saldoApp.catatPemakaian("com.contoh", mulai, mulai.copy(monotonikMs = 5_000))

            assertEquals(600L, saldoDetik())
        }

    @Test
    fun br05LintasRestartMemakaiJamDinding() =
        runTest {
            baca(1)
            // restart: monotonik kembali kecil, dinding maju 12 jam
            sekarang = Momen(sekarang.dindingMs + 12 * jamMs, monotonikMs = 10 * 60_000L)
            assertEquals(HasilUnit.SudahDibacaDalam24Jam, baca(1))

            sekarang = Momen(sekarang.dindingMs + 13 * jamMs, monotonikMs = 14 * jamMs)
            // sudah 25 jam menurut jam dinding, tetapi monotonik sekarang > monotonik awal: jalur monotonik
            // (selisih 14j - 8j = 6j) tetap menolak. Restart yang tak terdeteksi condong menolak (F-002).
            assertEquals(HasilUnit.SudahDibacaDalam24Jam, baca(1))
        }

    @Test
    fun br08HitungMundurJedaMenggandaLaluKembaliBesok() =
        runTest {
            assertEquals(30.seconds, saldoApp.hitungMundurBerikutnya())
            saldoApp.catatJeda("a")
            assertEquals(1.minutes, saldoApp.hitungMundurBerikutnya())
            saldoApp.catatJeda("a")
            assertEquals(2.minutes, saldoApp.hitungMundurBerikutnya())

            maju(hariMs)
            assertEquals(30.seconds, saldoApp.hitungMundurBerikutnya())
            assertEquals(2, dao.baris.value.count { it.alasan == ALASAN_JEDA_DARURAT })
        }

    @Test
    fun br16BukuKasHanyaBertambahDanBarisLamaTidakBerubah() =
        runTest {
            baca(1)
            val awal = dao.baris.value.first()
            baca(2)
            saldoApp.catatPemakaian("x", sekarang, sekarang.copy(monotonikMs = sekarang.monotonikMs + 60_000))

            assertEquals(3, dao.baris.value.size)
            assertEquals(awal, dao.baris.value.first())
            assertEquals(listOf(600L, 600L, -60L), dao.baris.value.map { it.jumlahDetik })
        }

    @Test
    fun br17StreakBertambahPerHariDanPutusBilaHariKosong() =
        runTest {
            baca(1)
            maju(hariMs)
            baca(2)
            assertEquals(2, saldoApp.streak())

            maju(hariMs)
            assertEquals(2, saldoApp.streak())

            maju(hariMs)
            assertEquals(0, saldoApp.streak())
        }

    @Test
    fun br22SetelahUnitTerakhirPenandaTilawahKembaliKeUnitPertama() =
        runTest {
            val app = BukuKasSaldo(dao, { sekarang }, ZonaWaktu { 0L }, jumlahUnit = 2)
            val selesai = sekarang
            app.catatUnitSelesai(IdUnit(1), ModeBaca.SUARA, selesai, selesai)
            assertEquals(IdUnit(2), app.penandaTilawah.first())

            val hasil = app.catatUnitSelesai(IdUnit(2), ModeBaca.SUARA, selesai, selesai)

            assertEquals(HasilUnit.Bertambah(600, terpotongBatas = false), hasil)
            assertEquals(IdUnit(1), app.penandaTilawah.first())
        }
}
