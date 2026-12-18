package io.github.diodoarrahman.tilawatime.shared.domain.saldo

/** Hasil pencatatan satu unit yang selesai dibaca. Ditampilkan ke pengguna ("+10 menit" atau alasan +0). */
sealed interface HasilUnit {
    /**
     * Saldo bertambah [detik] (BR-01, BR-02, BR-10).
     * [terpotongBatas] true bila sebagian terbuang karena batas saldo (BR-03).
     */
    data class Bertambah(
        val detik: Long,
        val terpotongBatas: Boolean,
    ) : HasilUnit

    /** Unit yang sama sudah dibaca dalam 24 jam terakhir, +0 (BR-05). */
    data object SudahDibacaDalam24Jam : HasilUnit

    /** Bacaan bersuara bukan di unit penanda tilawah, +0 (BR-06). */
    data object BukanUnitDiPenanda : HasilUnit

    /** Mode tanpa suara selesai sebelum waktu minimal di layar, +0 (BR-10). */
    data object BelumMencapaiWaktuMinimal : HasilUnit
}
