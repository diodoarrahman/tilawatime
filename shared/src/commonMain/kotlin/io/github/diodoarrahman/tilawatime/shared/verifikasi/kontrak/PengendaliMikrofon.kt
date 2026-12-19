package io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak

/** Hasil pengguna menjawab dialog izin mikrofon. */
enum class HasilIzinMikrofon {
    DIIZINKAN,

    /** Ditolak, tetapi dialog masih boleh muncul lagi: jelaskan dulu kenapa mikrofon dibutuhkan. */
    DITOLAK,

    /** Ditolak dengan "jangan tanya lagi": satu-satunya jalan lewat pengaturan HP, atau mode tanpa suara. */
    DITOLAK_PERMANEN,
}

/**
 * Hal-hal yang hanya bisa dilakukan sistem Android untuk layar membaca: meminta izin mikrofon, membuka
 * pengaturan, dan menjaga layar tetap menyala. Layar hanya mengenal antarmuka ini sehingga logikanya bisa
 * dites tanpa HP.
 */
interface PengendaliMikrofon {
    fun izinDiberikan(): Boolean

    /** Memunculkan dialog izin sistem dan menunggu jawaban pengguna. */
    suspend fun mintaIzin(): HasilIzinMikrofon

    /** Membuka halaman pengaturan aplikasi (untuk pengguna yang menolak permanen). */
    fun bukaPengaturan()

    /** Selama merekam layar tidak boleh mati sendiri; dipanggil `true` saat mulai dan `false` saat selesai. */
    fun layarTetapMenyala(aktif: Boolean)
}
