package io.github.diodoarrahman.tilawatime.penjaga

/** Jenis kejadian dari Usage Access yang dipakai penjaga. Kejadian lain diabaikan saat dibaca. */
enum class JenisPeristiwa {
    /** Sebuah layar aplikasi tampil di depan. */
    KE_DEPAN,

    /** Sebuah layar aplikasi tidak lagi di depan. */
    KE_LATAR,

    /** Layar HP menyala. */
    LAYAR_MENYALA,

    /** Layar HP mati. */
    LAYAR_MATI,

    /** Layar kunci (keyguard) tampil: aplikasi apa pun tertutup. */
    KUNCI_TAMPIL,

    /** Layar kunci dibuka. */
    KUNCI_HILANG,
}

/**
 * Satu kejadian dari Usage Access. [waktuDindingMs] hanya untuk mengurutkan kejadian; durasi pemakaian
 * TIDAK dihitung dari sini melainkan dari jam monotonik penjaga (BR-12).
 */
data class PeristiwaPemakaian(
    val jenis: JenisPeristiwa,
    val paket: String?,
    val waktuDindingMs: Long,
)
