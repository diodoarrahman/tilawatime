package io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import kotlinx.coroutines.flow.Flow

/** Satu ayat yang harus dibaca: nomor + kata-kata dari data bundel (L-07, tidak diketik ulang). */
data class AyatDiperiksa(
    val surat: Int,
    val nomor: Int,
    val kata: List<String>,
)

/** Bahan satu sesi pemeriksaan: unit di penanda tilawah (BR-06). */
data class PermintaanPeriksa(
    val unit: IdUnit,
    val ayat: List<AyatDiperiksa>,
)

/** Apakah pemeriksa siap dipakai sekarang. */
enum class Kesiapan {
    SIAP,

    /** Izin mikrofon belum diberikan; layar meminta izin lalu mencoba lagi. */
    BUTUH_IZIN_MIKROFON,

    /** HP atau mesin tidak sanggup; layar menawarkan mode tanpa suara (BR-10). */
    TIDAK_DIDUKUNG,
}

/** Kendala yang terjadi selama memeriksa; layar menampilkannya sebagai pesan. */
enum class MasalahPeriksa {
    SUARA_TIDAK_TERDENGAR,
    MESIN_GAGAL,

    /** Mikrofon tidak bisa dibuka: dipakai aplikasi lain, izin dicabut saat merekam, atau mikrofon rusak. */
    MIKROFON_TIDAK_TERSEDIA,
}

/**
 * Keadaan terbaru pemeriksaan, dialirkan selama pengguna membaca.
 *
 * @property ayatTerverifikasi indeks ayat (di [PermintaanPeriksa.ayat]) yang sudah dianggap terbaca
 * @property jumlahAyat banyak ayat dalam unit
 * @property bolehSelesai suara: terverifikasi sudah memenuhi BR-04; sementara: waktu minimal sudah lewat
 * @property sisaTungguMs hanya verifikator sementara: sisa waktu sebelum [bolehSelesai]
 * @property totalTungguMs hanya verifikator sementara: lama tunggu penuh (untuk bilah hitung mundur)
 */
data class KeadaanPeriksa(
    val ayatTerverifikasi: Set<Int>,
    val jumlahAyat: Int,
    val bolehSelesai: Boolean,
    val sisaTungguMs: Long = 0,
    val totalTungguMs: Long = 0,
    val masalah: MasalahPeriksa? = null,
)

/**
 * Colokan verifikasi bacaan (ADR-0017, ADR-0005). Mushaf dan onboarding hanya mengenal antarmuka ini,
 * jadi verifikator sementara bisa diganti pemeriksa suara tanpa mengubah layar.
 * Analogi: bentuk stopkontak; yang dicolokkan (penghitung waktu atau pendengar suara) bisa berganti.
 */
interface PemeriksaBacaan {
    suspend fun kesiapan(): Kesiapan

    /** Mulai memeriksa; Flow berjalan sampai [berhenti] dipanggil atau pengumpulnya dibatalkan. */
    fun periksa(permintaan: PermintaanPeriksa): Flow<KeadaanPeriksa>

    /** Pengguna menekan "Selesai" atau berhenti merekam. */
    suspend fun berhenti()
}
