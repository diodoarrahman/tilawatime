package io.github.diodoarrahman.tilawatime.shared.data.sementara

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.HasilUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.JedaDarurat
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.PencatatSaldo
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Saldo
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.SumberPenanda
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.SumberSaldo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

// sementara, BUKAN BR
private const val DETIK_PER_UNIT_SEMENTARA = 600L

// sementara, BUKAN BR
private const val HITUNG_MUNDUR_SEMENTARA_DETIK = 30

// sementara, BUKAN BR
private const val UNIT_PERTAMA_SEMENTARA = 1

private const val MS_PER_DETIK = 1_000L

/**
 * Hanya agar M3/M6 bisa dijalankan dan dites sebelum M4 selesai.
 * Diganti implementasi M4 lalu dihapus.
 *
 * Tanpa aturan main: tidak ada batas saldo, tidak ada cek 24 jam, tidak ada cek penanda.
 */
class SaldoDiMemori :
    PencatatSaldo,
    SumberSaldo,
    SumberPenanda,
    JedaDarurat {
    private val detikSaldo = MutableStateFlow(0L)
    private val unitTilawah = MutableStateFlow(IdUnit(UNIT_PERTAMA_SEMENTARA))
    private val unitTanpaSuara = MutableStateFlow(IdUnit(UNIT_PERTAMA_SEMENTARA))
    private val paketJeda = MutableStateFlow<List<String>>(emptyList())

    override val saldo: Flow<Saldo> = detikSaldo.map { Saldo(it) }
    override val penandaTilawah: Flow<IdUnit> = unitTilawah
    override val penandaTanpaSuara: Flow<IdUnit> = unitTanpaSuara

    /** Paket yang pernah memakai jeda darurat, berurutan. Untuk pemeriksaan di test. */
    val jedaTercatat: List<String> get() = paketJeda.value

    override suspend fun catatUnitSelesai(
        unit: IdUnit,
        mode: ModeBaca,
        mulai: Momen,
        selesai: Momen,
    ): HasilUnit {
        detikSaldo.update { it + DETIK_PER_UNIT_SEMENTARA }
        val penanda = if (mode == ModeBaca.SUARA) unitTilawah else unitTanpaSuara
        penanda.update { IdUnit(maxOf(it.urutan, unit.urutan + 1)) }
        return HasilUnit.Bertambah(DETIK_PER_UNIT_SEMENTARA, terpotongBatas = false)
    }

    override suspend fun catatPemakaian(
        paket: String,
        mulai: Momen,
        selesai: Momen,
    ) {
        val terpakai = (selesai.monotonikMs - mulai.monotonikMs) / MS_PER_DETIK
        detikSaldo.update { (it - terpakai).coerceAtLeast(0L) }
    }

    override suspend fun hitungMundurBerikutnya(): Duration = HITUNG_MUNDUR_SEMENTARA_DETIK.seconds

    override suspend fun catatJeda(paket: String) {
        paketJeda.update { it + paket }
    }
}
