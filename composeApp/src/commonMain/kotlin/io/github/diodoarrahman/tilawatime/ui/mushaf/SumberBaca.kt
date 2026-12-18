package io.github.diodoarrahman.tilawatime.ui.mushaf

import io.github.diodoarrahman.tilawatime.shared.data.sementara.SaldoDiMemori
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Jam
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.PencatatSaldo
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.SumberPenanda
import kotlin.time.Clock
import kotlin.time.TimeSource

/** Yang dibutuhkan layar mushaf dari kontrak saldo (ADR-0012): penanda, pencatat unit selesai, dan jam. */
class SumberBaca(
    val penanda: SumberPenanda,
    val pencatat: PencatatSaldo,
    val jam: Jam,
)

/**
 * Jam multiplatform: dinding dari `Clock.System`, monotonik dari `TimeSource.Monotonic` (BR-12).
 * Android bisa menggantinya dengan `elapsedRealtime` lewat parameter layar (M2/M6).
 */
internal object JamBawaan : Jam {
    private val dasar = TimeSource.Monotonic.markNow()

    override fun sekarang(): Momen =
        Momen(
            dindingMs = Clock.System.now().toEpochMilliseconds(),
            monotonikMs = dasar.elapsedNow().inWholeMilliseconds,
        )
}

/**
 * Sampai M4 mengisi kontrak ("SELESAI M4-kontrak-terisi"), layar memakai `SaldoDiMemori` bersama (ADR-0012).
 * Satu objek untuk seluruh proses supaya penanda tidak hilang saat pindah tab.
 * Saat aplikasi menyambungkan saldo asli, berikan [SumberBaca] lewat parameter `MushafScreen`.
 */
internal object SumberBacaSementara {
    private val saldo = SaldoDiMemori()
    val nilai: SumberBaca = SumberBaca(penanda = saldo, pencatat = saldo, jam = JamBawaan)
}
