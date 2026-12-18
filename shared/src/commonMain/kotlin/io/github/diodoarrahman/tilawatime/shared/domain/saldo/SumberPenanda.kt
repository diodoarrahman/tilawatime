package io.github.diodoarrahman.tilawatime.shared.domain.saldo

import kotlinx.coroutines.flow.Flow

/** Posisi penanda baca. Dua penanda terpisah (BR-11). */
interface SumberPenanda {
    /** Unit berikutnya yang harus dibaca dengan suara (BR-06). */
    val penandaTilawah: Flow<IdUnit>

    /** Posisi di mode tanpa suara; tidak menggeser [penandaTilawah] (BR-11). */
    val penandaTanpaSuara: Flow<IdUnit>
}
