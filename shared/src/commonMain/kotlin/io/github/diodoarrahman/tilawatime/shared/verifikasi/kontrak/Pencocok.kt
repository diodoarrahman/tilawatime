package io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak

/** Hasil pencocokan semua potongan yang sudah didengar untuk satu permintaan. [unitLulus] = BR-04. */
data class HasilCocok(
    val ayatTerverifikasi: Set<Int>,
    val unitLulus: Boolean,
)

/**
 * Otak pencocokan: membandingkan teks yang didengar dengan ayat yang diminta. Fungsi murni, dipanggil ulang tiap ada
 * potongan baru dengan SEMUA teks yang sudah didengar (huruf gundul dari model, satu string per potongan suara).
 * Analogi: guru yang mencocokkan ucapan murid dengan teks di buku, tanpa tahu cara mikrofon bekerja.
 */
fun interface Pencocok {
    fun cocokkan(
        permintaan: PermintaanPeriksa,
        potonganDidengar: List<String>,
    ): HasilCocok
}
