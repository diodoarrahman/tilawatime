package io.github.diodoarrahman.tilawatime.shared.domain.saldo

import kotlin.time.Duration

/** Jeda darurat (BR-08): selalu tersedia, hitung mundur makin panjang, setiap pemakaian dicatat. */
interface JedaDarurat {
    /** Lama hitung mundur sebelum jeda aktif untuk pemakaian berikutnya (BR-08). */
    suspend fun hitungMundurBerikutnya(): Duration

    /** Mencatat satu pemakaian jeda darurat untuk aplikasi [paket] (BR-08). */
    suspend fun catatJeda(paket: String)
}
