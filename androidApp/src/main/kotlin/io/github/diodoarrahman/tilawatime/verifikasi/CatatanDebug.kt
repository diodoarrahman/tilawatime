package io.github.diodoarrahman.tilawatime.verifikasi

import io.github.diodoarrahman.tilawatime.BuildConfig

/**
 * Tempat bersama catatan skor untuk build debug. Build rilis memakai [CatatanSkor.Kosong], jadi tidak ada yang
 * dicatat sama sekali. Isinya hanya angka (lihat [BarisSkor]); layar "Uji kecepatan" membagikannya sebagai CSV.
 */
object CatatanDebug {
    val memori = CatatanSkorMemori()

    /** Catatan yang dipasang ke [PemeriksaSuara]: memori di debug, kosong di rilis. */
    fun untukPemeriksa(): CatatanSkor = if (BuildConfig.DEBUG) memori else CatatanSkor.Kosong
}
