package io.github.diodoarrahman.tilawatime.shared.data.pengaturan

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/** Nomor satu-satunya baris pengaturan: tabel ini sengaja hanya berisi satu baris bertipe (ADR-0016). */
const val ID_BARIS_PENGATURAN = 1

/**
 * Pengaturan pengguna dalam satu baris, seperti satu formulir isian yang ditimpa tiap ada perubahan (ADR-0016).
 * Berbeda dari buku kas saldo yang append-only: pengaturan memang nilai "terkini", bukan riwayat.
 */
@Entity(tableName = "pengaturan")
data class PengaturanEntity(
    @PrimaryKey val id: Int = ID_BARIS_PENGATURAN,
    /** Menit per bagian yang berlaku sekarang (BR-02). */
    val menitBerlaku: Int,
    /** Menit per bagian yang menunggu hari berikutnya, atau null bila tidak ada perubahan tertunda (BR-02). */
    val menitTertunda: Int?,
    /** Nomor hari lokal (epoch day) mulai berlakunya [menitTertunda]; diabaikan bila [menitTertunda] null. */
    val hariTertundaBerlaku: Long,
    /** Onboarding sudah selesai (BR-15, BR-18: hapus data mengembalikannya ke belum). */
    val onboardingSelesai: Boolean,
    /** Persetujuan analitik anonim, bawaan mati (BR-19). */
    val analitikSetuju: Boolean,
    /** Persetujuan laporan crash, bawaan mati (BR-19). */
    val crashSetuju: Boolean,
)
