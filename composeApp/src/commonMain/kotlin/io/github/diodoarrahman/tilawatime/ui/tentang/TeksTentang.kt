package io.github.diodoarrahman.tilawatime.ui.tentang

/**
 * Draf teks layar Tentang. Teks ke pengguna = keputusan produk (PERLU-DIODO); daftarkan di "Butuh keputusan saya".
 * Teks sumber dan lisensi tidak ada di sini: dibaca dari berkas bundel (`files/mushaf/NOTICE.txt`) apa adanya.
 */
object TeksTentang {
    const val JUDUL = "Tentang"
    const val SUMBER_TEKS = "Sumber teks mushaf"
    const val TAUTAN_TANZIL = "https://tanzil.net"
    const val BUKA_TANZIL = "Buka tanzil.net"
    const val STATUS_TASHIH =
        "Teks dari Tanzil (tanzil.net), belum ditashih Lajnah Pentashihan Mushaf Al-Qur'an (LPMQ). " +
            "Bila menemukan kesalahan, mohon laporkan."
    const val TANDA_WAQAF =
        "Tanda waqaf mengikuti teks Tanzil, sehingga tempatnya tidak selalu sama dengan mushaf cetak Madinah."
    const val LAPOR = "Laporkan kesalahan teks"
    const val PEMBERITAHUAN = "Pemberitahuan sumber dan lisensi"
    const val LISENSI_FONT_OUTFIT = "Font Outfit"
    const val PUSTAKA = "Pustaka pihak ketiga"
    const val MEMUAT = "Memuat..."
    const val GAGAL_MEMUAT = "Teks lisensi tidak bisa dibuka."

    fun versi(versi: String) = "TilawaTime versi $versi"
}
