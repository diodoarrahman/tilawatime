package io.github.diodoarrahman.tilawatime.shared.domain.aturan

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Saldo

/** Peringatan muncul saat saldo tersisa 1 menit (BR-07). */
const val AMBANG_PERINGATAN_DETIK = DETIK_PER_MENIT

private const val MS_PER_DETIK = 1_000L
private const val SETENGAH_DETIK_MS = 500L

/**
 * Detik pemakaian dari selisih jam monotonik, bukan jam dinding (BR-12, BR-07).
 *
 * - Dibulatkan ke detik terdekat, supaya pemanggilan berkala (M6) tidak selalu rugi/untung pecahan detik.
 * - Bila [selesai] lebih kecil dari [mulai], HP restart di tengah sesi: sesi ditutup tanpa
 *   mengurangi saldo (ADR-0006). Pengguna tidak dihukum atas sesuatu yang tidak bisa diukur.
 */
fun detikPemakaian(
    mulai: Momen,
    selesai: Momen,
): Long {
    val selisihMs = selesai.monotonikMs - mulai.monotonikMs
    return if (selisihMs <= 0L) 0L else (selisihMs + SETENGAH_DETIK_MS) / MS_PER_DETIK
}

/**
 * True tepat saat saldo melewati ambang 1 menit ke bawah (BR-07).
 * Karena berbasis lintasan [sebelum] -> [sesudah], peringatan tampil sekali per penurunan,
 * bukan terus-menerus selama saldo di bawah ambang.
 */
fun perluPeringatan(
    sebelum: Saldo,
    sesudah: Saldo,
): Boolean = sebelum.detik > AMBANG_PERINGATAN_DETIK && sesudah.detik <= AMBANG_PERINGATAN_DETIK
