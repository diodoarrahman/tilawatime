package io.github.diodoarrahman.tilawatime.shared.data.pengaturan

import io.github.diodoarrahman.tilawatime.shared.domain.aturan.MENIT_PER_UNIT_BAWAAN

/**
 * Pengaturan pengguna sebagaimana tampil di layar pada hari tertentu.
 * [menitTertunda] hanya terisi bila ada perubahan yang belum berlaku ("Berlaku mulai besok: N mnt", BR-02).
 */
data class PengaturanPengguna(
    val menitBerlaku: Int = MENIT_PER_UNIT_BAWAAN, // BR-01
    val menitTertunda: Int? = null,
    val onboardingSelesai: Boolean = false,
    val analitikSetuju: Boolean = false, // BR-19: bawaan mati
    val crashSetuju: Boolean = false, // BR-19: bawaan mati
)
