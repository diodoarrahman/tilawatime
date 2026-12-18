package io.github.diodoarrahman.tilawatime.shared.domain.saldo

import kotlinx.coroutines.flow.Flow

/** Sumber saldo untuk layar dan penjaga blokir. */
interface SumberSaldo {
    /** Jumlah seluruh baris buku kas, dibatasi BR-03 (BR-16, ADR-0006). */
    val saldo: Flow<Saldo>
}
