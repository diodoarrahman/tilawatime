package io.github.diodoarrahman.tilawatime.shared.domain.saldo

/**
 * Sumber waktu (BR-12).
 *
 * Android mengisinya dengan `System.currentTimeMillis` + `SystemClock.elapsedRealtime` (M2/M6).
 * Test memakai jam palsu.
 */
fun interface Jam {
    fun sekarang(): Momen
}
