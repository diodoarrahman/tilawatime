package io.github.diodoarrahman.tilawatime.shared.domain.saldo

import kotlin.jvm.JvmInline

/**
 * Nomor urut unit 5 baris di seluruh mushaf, mulai dari 1 (BR-01, ADR-0009).
 *
 * Pemetaan halaman/baris ke [IdUnit] dimiliki data mushaf (M3).
 */
@JvmInline
value class IdUnit(
    val urutan: Int,
)
