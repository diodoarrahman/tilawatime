package io.github.diodoarrahman.tilawatime.ui.tentang

/**
 * Alamat email proyek untuk laporan kesalahan teks (BR-20). Masih kosong: alamatnya belum dibuat (PERLU-DIODO).
 * Selama kosong, tombol "Laporkan kesalahan teks" disembunyikan.
 */
const val KONTAK_LAPOR = ""

private const val SUBJEK_LAPOR = "Kesalahan teks TilawaTime"
private const val BATAS_ASCII_AMAN = 0x80
private const val MASKER_BYTE = 0xFF
private const val BASIS_HEKS = 16
private const val AKHIR_ANGKA_DESIMAL = 10

/**
 * Tautan `mailto:` untuk melapor. [konteks] (mis. "Halaman 2, Al-Baqarah:5") masuk ke isi email bila
 * laporan dibuka dari sebuah ayat; dari Pengaturan kosong. Null bila [alamat] kosong (tombol disembunyikan).
 */
fun tautanLapor(
    konteks: String? = null,
    alamat: String = KONTAK_LAPOR,
): String? {
    if (alamat.isBlank()) return null
    val isi = konteks?.takeIf { it.isNotBlank() } ?: ""
    return "mailto:$alamat?subject=${enkodeUri(SUBJEK_LAPOR)}&body=${enkodeUri(isi)}"
}

/** Percent-encoding UTF-8: huruf, angka, dan `-_.~` apa adanya, selain itu `%XX` (RFC 3986). */
internal fun enkodeUri(teks: String): String =
    buildString {
        for (byte in teks.encodeToByteArray()) {
            val nilai = byte.toInt() and MASKER_BYTE
            val char = nilai.toChar()
            if (nilai < BATAS_ASCII_AMAN && (char.isLetterOrDigit() || char in "-_.~")) {
                append(char)
            } else {
                append('%')
                append(heks(nilai / BASIS_HEKS))
                append(heks(nilai % BASIS_HEKS))
            }
        }
    }

private fun heks(nilai: Int): Char =
    if (nilai <
        AKHIR_ANGKA_DESIMAL
    ) {
        '0' + nilai
    } else {
        'A' + (nilai - AKHIR_ANGKA_DESIMAL)
    }
