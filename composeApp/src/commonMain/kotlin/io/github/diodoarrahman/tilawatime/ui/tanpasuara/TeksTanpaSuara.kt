package io.github.diodoarrahman.tilawatime.ui.tanpasuara

import io.github.diodoarrahman.tilawatime.shared.domain.aturan.DETIK_PER_MENIT
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.HasilUnit

/** Draf teks layar mode tanpa suara. Teks ke pengguna = keputusan produk (PERLU-DIODO). */
object TeksTanpaSuara {
    const val KETERANGAN =
        "Baca dalam hati sebanyak yang kamu mau. Mode ini tidak menampilkan teks Al-Qur'an " +
            "dan tidak menggeser penanda tilawahmu."
    const val SEBELUMNYA = "Sebelumnya"
    const val BERIKUTNYA = "Berikutnya"
    const val SELESAI = "Selesai"
    const val DZIKIR_LAGI = "Dzikir lagi"

    fun judul(detik: Long) = "Dzikir · +${menitTeks(detik)}"

    fun urutan(
        nomor: Int,
        dari: Int,
    ) = "DZIKIR $nomor DARI $dari"

    fun tunggu(detik: Long) = "Tunggu $detik detik"

    /** Ke pengguna: "+N menit" atau alasan +0. */
    fun hasil(hasil: HasilUnit): String =
        when (hasil) {
            is HasilUnit.Bertambah -> "+${menitTeks(hasil.detik)}" + if (hasil.terpotongBatas) " (saldo penuh)" else ""
            HasilUnit.SudahDibacaDalam24Jam -> "Bagian ini sudah dibaca dalam 24 jam, +0 menit"
            HasilUnit.BukanUnitDiPenanda -> "+0 menit"
            HasilUnit.BelumMencapaiWaktuMinimal -> "Terlalu cepat, +0 menit"
        }

    /** Detik ke teks menit: 300 -> "5 menit", 150 -> "2 menit 30 detik". */
    fun menitTeks(detik: Long): String {
        val menit = detik / DETIK_PER_MENIT
        val sisa = detik % DETIK_PER_MENIT
        return if (sisa == 0L) "$menit menit" else "$menit menit $sisa detik"
    }
}
