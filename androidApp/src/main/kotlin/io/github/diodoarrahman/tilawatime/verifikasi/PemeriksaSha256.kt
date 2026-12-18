package io.github.diodoarrahman.tilawatime.verifikasi

import java.io.InputStream
import java.security.MessageDigest

private const val BUFFER_BACA_BYTE = 1 shl 16

/**
 * Menghitung sidik jari sha256 isi [masuk] (huruf kecil heksadesimal). Berkas yang berubah satu bita saja
 * menghasilkan sidik jari yang sama sekali berbeda; dipakai untuk memastikan model tidak rusak atau tertukar
 * (ADR-0005). Aliran [masuk] dibaca sampai habis dan ditutup.
 */
fun hitungSha256(masuk: InputStream): String {
    val ringkasan = MessageDigest.getInstance("SHA-256")
    masuk.use {
        val buffer = ByteArray(BUFFER_BACA_BYTE)
        while (true) {
            val terbaca = it.read(buffer)
            if (terbaca < 0) break
            ringkasan.update(buffer, 0, terbaca)
        }
    }
    return ringkasan.digest().joinToString("") { "%02x".format(it) }
}

/** `true` bila sha256 isi [masuk] sama dengan [harapan] (huruf besar atau kecil sama saja). */
fun cocokSha256(
    masuk: InputStream,
    harapan: String,
): Boolean = hitungSha256(masuk).equals(harapan, ignoreCase = true)
