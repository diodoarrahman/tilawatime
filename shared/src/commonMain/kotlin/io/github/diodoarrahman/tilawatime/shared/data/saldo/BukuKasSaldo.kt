package io.github.diodoarrahman.tilawatime.shared.data.saldo

import io.github.diodoarrahman.tilawatime.shared.data.db.BukuKasDao
import io.github.diodoarrahman.tilawatime.shared.data.db.EntriBukuKasEntity
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.BacaanUnit
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.KeadaanBaca
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.MenitPerUnit
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.URUTAN_UNIT_PERTAMA
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.WAKTU_MINIMAL_TANPA_SUARA_MS
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.ZonaWaktu
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.alasanTidakBertambah
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.detikPemakaian
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.detikPerUnit
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.hariLokal
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.hitungMundurJeda
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.hitungPenambahan
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.hitungPengurangan
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.jumlahJedaHariIni
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.saldoDari
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.streakBerjalan
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.unitSetelah
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.HasilUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Jam
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.JedaDarurat
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.PencatatSaldo
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Saldo
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.SumberPenanda
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.SumberSaldo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration

/** Kode alasan baris buku kas. Tetap selamanya: data lama merujuk teks ini. */
internal const val ALASAN_UNIT_SUARA = "UNIT_SELESAI_SUARA"
internal const val ALASAN_UNIT_TANPA_SUARA = "UNIT_SELESAI_TANPA_SUARA"
internal const val ALASAN_PAKAI_APP = "PAKAI_APP"
internal const val ALASAN_JEDA_DARURAT = "JEDA_DARURAT"

private const val AWAL_RUJUKAN_UNIT = "unit:"

/** Sumber menit per unit untuk hari lokal tertentu (BR-02). Penyimpanan pengaturan menyusul. */
fun interface SumberMenitPerUnit {
    suspend fun menitPada(hari: Long): MenitPerUnit
}

/**
 * Pengisi kontrak saldo di atas buku kas Room (ADR-0006, ADR-0012). Semua keadaan diturunkan dari
 * buku kas yang append-only (BR-16): saldo = jumlah baris, penanda = unit selesai terakhir + 1,
 * "sudah dibaca dalam 24 jam" = baris terakhir untuk unit itu, jeda dan streak = baris menurut alasan.
 * Jadi tidak ada angka kedua yang bisa berselisih dengan buku kas, dan tidak ada skema baru.
 *
 * Penulisan diserialkan [kunci] agar dua pemanggil tidak membaca saldo yang sama lalu sama-sama menulis.
 */
class BukuKasSaldo(
    private val dao: BukuKasDao,
    private val jam: Jam,
    private val zona: ZonaWaktu,
    private val menitPerUnit: SumberMenitPerUnit = SumberMenitPerUnit { MenitPerUnit.Bawaan },
    private val jumlahUnit: Int? = null,
) : PencatatSaldo,
    SumberSaldo,
    SumberPenanda,
    JedaDarurat {
    private val kunci = Mutex()

    override val saldo: Flow<Saldo> = dao.jumlahMengalir().map { saldoDari(listOf(it)) }
    override val penandaTilawah: Flow<IdUnit> =
        dao.terakhirMengalir(ALASAN_UNIT_SUARA).map { it.unitBerikutnya(jumlahUnit) }
    override val penandaTanpaSuara: Flow<IdUnit> =
        dao.terakhirMengalir(ALASAN_UNIT_TANPA_SUARA).map { it.unitBerikutnya(null) }

    override suspend fun catatUnitSelesai(
        unit: IdUnit,
        mode: ModeBaca,
        mulai: Momen,
        selesai: Momen,
    ): HasilUnit =
        kunci.withLock {
            val alasan = alasanUnit(mode)
            val rujukan = rujukanUnit(unit)
            val sebelumnya = dao.terakhir(alasan, rujukan)?.let { Momen(it.waktuDindingMs, it.waktuMonotonikMs) }
            val tilawah = dao.terakhirDenganAlasan(ALASAN_UNIT_SUARA).unitBerikutnya(jumlahUnit)
            val tolak =
                alasanTidakBertambah(
                    bacaan = BacaanUnit(unit, mode, mulai, selesai),
                    keadaan = KeadaanBaca(tilawah, sebelumnya),
                    waktuMinimalTanpaSuaraMs = WAKTU_MINIMAL_TANPA_SUARA_MS,
                )
            if (tolak != null) return@withLock tolak

            val hari = hariLokal(selesai.dindingMs, zona)
            val penuh = detikPerUnit(menitPerUnit.menitPada(hari), mode)
            val penambahan = hitungPenambahan(saldoSekarang(), penuh)
            // Baris 0 detik tetap ditulis: unit sah selesai (BR-05, BR-06, BR-17), hanya menitnya terpotong (BR-03).
            dao.tambah(baris(penambahan.detikDicatat, alasan, rujukan, selesai))
            HasilUnit.Bertambah(penambahan.detikDicatat, penambahan.terpotong)
        }

    override suspend fun catatPemakaian(
        paket: String,
        mulai: Momen,
        selesai: Momen,
    ) {
        kunci.withLock {
            val kurang = hitungPengurangan(saldoSekarang(), detikPemakaian(mulai, selesai))
            if (kurang > 0L) dao.tambah(baris(-kurang, ALASAN_PAKAI_APP, paket, selesai))
        }
    }

    override suspend fun hitungMundurBerikutnya(): Duration {
        val waktu = dao.waktuDinding(ALASAN_JEDA_DARURAT)
        return hitungMundurJeda(jumlahJedaHariIni(waktu, jam.sekarang().dindingMs, zona))
    }

    override suspend fun catatJeda(paket: String) {
        kunci.withLock { dao.tambah(baris(0L, ALASAN_JEDA_DARURAT, paket, jam.sekarang())) }
    }

    /** Streak berjalan hari ini (BR-17), dari baris unit selesai suara maupun tanpa suara. */
    suspend fun streak(): Int {
        val waktu = dao.waktuDinding(ALASAN_UNIT_SUARA) + dao.waktuDinding(ALASAN_UNIT_TANPA_SUARA)
        val hari = waktu.map { hariLokal(it, zona) }.toSet()
        return streakBerjalan(hari, hariLokal(jam.sekarang().dindingMs, zona))
    }

    private suspend fun saldoSekarang(): Saldo = saldoDari(listOf(dao.jumlah()))

    private fun alasanUnit(mode: ModeBaca) = if (mode == ModeBaca.SUARA) ALASAN_UNIT_SUARA else ALASAN_UNIT_TANPA_SUARA

    private fun baris(
        detik: Long,
        alasan: String,
        rujukan: String,
        waktu: Momen,
    ) = EntriBukuKasEntity(
        jumlahDetik = detik,
        alasan = alasan,
        rujukan = rujukan,
        waktuDindingMs = waktu.dindingMs,
        waktuMonotonikMs = waktu.monotonikMs,
    )
}

private fun rujukanUnit(unit: IdUnit) = "$AWAL_RUJUKAN_UNIT${unit.urutan}"

/**
 * Unit setelah baris terakhir; unit pertama bila belum ada bacaan atau rujukan tak terbaca.
 * Setelah unit terakhir ([jumlahUnit]) kembali ke unit pertama (BR-22).
 */
private fun EntriBukuKasEntity?.unitBerikutnya(jumlahUnit: Int?): IdUnit {
    val urutan = this?.rujukan?.removePrefix(AWAL_RUJUKAN_UNIT)?.toIntOrNull()
    return if (urutan == null) IdUnit(URUTAN_UNIT_PERTAMA) else unitSetelah(IdUnit(urutan), jumlahUnit)
}
