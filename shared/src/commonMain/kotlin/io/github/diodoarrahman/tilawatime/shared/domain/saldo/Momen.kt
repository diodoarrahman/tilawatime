package io.github.diodoarrahman.tilawatime.shared.domain.saldo

/**
 * Satu titik waktu dari dua jam sekaligus (BR-12).
 *
 * - [dindingMs]: jam dinding, untuk tampilan dan pergantian hari. Bisa diubah pengguna.
 * - [monotonikMs]: jam monotonik (`elapsedRealtime`), untuk menghitung durasi. Tidak bisa dimundurkan.
 */
data class Momen(
    val dindingMs: Long,
    val monotonikMs: Long,
)
