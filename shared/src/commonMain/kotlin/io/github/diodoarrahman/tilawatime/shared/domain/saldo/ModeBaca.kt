package io.github.diodoarrahman.tilawatime.shared.domain.saldo

/** Cara pengguna membaca satu unit. */
enum class ModeBaca {
    /** Bacaan bersuara, diverifikasi (BR-06). */
    SUARA,

    /** Mode tanpa suara (BR-10, BR-11). */
    TANPA_SUARA,
}
