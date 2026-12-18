package io.github.diodoarrahman.tilawatime.penjaga

import android.os.SystemClock
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Jam
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen

/**
 * Jam Android untuk kontrak saldo (ADR-0012, BR-12): jam dinding untuk tampilan dan pergantian hari,
 * `elapsedRealtime` (tidak bisa dimundurkan pengguna) untuk durasi.
 */
object JamAndroid : Jam {
    override fun sekarang(): Momen =
        Momen(dindingMs = System.currentTimeMillis(), monotonikMs = SystemClock.elapsedRealtime())
}
