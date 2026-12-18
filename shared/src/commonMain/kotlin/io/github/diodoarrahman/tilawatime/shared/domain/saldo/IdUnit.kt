package io.github.diodoarrahman.tilawatime.shared.domain.saldo

import kotlin.jvm.JvmInline

/**
 * Nomor urut unit (bagian: sepertiga halaman menurut jumlah kata) di seluruh mushaf, mulai dari 1 (BR-01, ADR-0013).
 *
 * Pemetaan halaman/baris ke [IdUnit] dimiliki data mushaf (M3).
 */
@JvmInline
value class IdUnit(
    val urutan: Int,
)
