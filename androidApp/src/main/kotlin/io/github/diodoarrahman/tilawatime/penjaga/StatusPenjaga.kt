package io.github.diodoarrahman.tilawatime.penjaga

import android.content.Context

/**
 * Catatan kecil di penyimpanan HP: "penjaga seharusnya menyala?" dan "kapan terakhir berdetak?".
 * Dipakai pengawas (BR-14) untuk mendeteksi layanan yang mati diam-diam.
 * Analogi: papan "petugas jaga" yang diparaf tiap beberapa detik; pengawas memeriksa parafnya.
 */
class StatusPenjaga(
    context: Context,
) {
    private val prefs = context.getSharedPreferences(NAMA_BERKAS, Context.MODE_PRIVATE)

    var diinginkan: Boolean
        get() = prefs.getBoolean(KUNCI_DIINGINKAN, false)
        set(nilai) = prefs.edit().putBoolean(KUNCI_DIINGINKAN, nilai).apply()

    /** Jam dinding detak terakhir; hanya untuk membandingkan dengan jam dinding juga (bukan durasi saldo). */
    var detakTerakhirMs: Long
        get() = prefs.getLong(KUNCI_DETAK, 0L)
        set(nilai) = prefs.edit().putLong(KUNCI_DETAK, nilai).apply()

    companion object {
        /** Detak lebih tua dari ini = layanan dianggap mati (pemeriksa berkala ±15 menit). */
        const val BATAS_MATI_MS = 120_000L

        private const val NAMA_BERKAS = "status_penjaga"
        private const val KUNCI_DIINGINKAN = "diinginkan"
        private const val KUNCI_DETAK = "detak_terakhir_ms"
    }
}
