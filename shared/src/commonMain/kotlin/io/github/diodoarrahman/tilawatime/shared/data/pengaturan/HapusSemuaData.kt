package io.github.diodoarrahman.tilawatime.shared.data.pengaturan

import io.github.diodoarrahman.tilawatime.shared.data.db.TilawaDatabase

/**
 * "Hapus semua data saya" (BR-18): mengosongkan seluruh database lokal sekaligus (buku kas, daftar blokir,
 * kejadian perlindungan, dan pengaturan). Karena status onboarding juga tersimpan di database,
 * aplikasi otomatis kembali ke keadaan baru-dipasang.
 *
 * Penjaga dihentikan lebih dulu (lewat [hentikanPenjaga], bagian Android) supaya tidak menulis ke database
 * yang sedang dikosongkan. Analogi: cabut kunci pintu dulu, baru kosongkan lemari.
 */
class HapusSemuaData(
    private val database: TilawaDatabase,
    private val hentikanPenjaga: suspend () -> Unit,
) {
    suspend fun jalankan() {
        hentikanPenjaga()
        database.clearAllTables()
    }
}
