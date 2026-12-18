package io.github.diodoarrahman.tilawatime.shared.domain.aturan

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca
import kotlin.jvm.JvmInline

/** Detik dalam satu menit. */
const val DETIK_PER_MENIT = 60L

/** Baris dalam satu unit (BR-01). */
const val BARIS_PER_UNIT = 5

/** Menit per unit bawaan (BR-01). */
const val MENIT_PER_UNIT_BAWAAN = 10

/** Batas bawah pengaturan menit per unit (BR-02). */
const val MENIT_PER_UNIT_MIN = 5

/** Batas atas pengaturan menit per unit (BR-02). */
const val MENIT_PER_UNIT_MAKS = 15

/** Mode tanpa suara memberi 1/2 menit bacaan bersuara (BR-10). */
const val PEMBAGI_TANPA_SUARA = 2L

/** Waktu minimal di layar agar unit tanpa suara dihitung, dalam detik (BR-10). */
const val WAKTU_MINIMAL_TANPA_SUARA_DETIK = 30L

/** Waktu minimal tanpa suara dalam milidetik (BR-10). */
const val WAKTU_MINIMAL_TANPA_SUARA_MS = WAKTU_MINIMAL_TANPA_SUARA_DETIK * 1_000L

/** Menit per unit yang sah: 5..15 (BR-02). Nilai di luar rentang ditolak lewat [atau]. */
@JvmInline
value class MenitPerUnit private constructor(
    val menit: Int,
) {
    companion object {
        val Bawaan = MenitPerUnit(MENIT_PER_UNIT_BAWAAN) // BR-01

        /** Mengembalikan null bila [menit] di luar 5..15 (BR-02). */
        fun atau(menit: Int): MenitPerUnit? =
            if (menit in MENIT_PER_UNIT_MIN..MENIT_PER_UNIT_MAKS) MenitPerUnit(menit) else null
    }
}

/**
 * Pengaturan menit per unit dengan perubahan yang tertunda (BR-02).
 * Perubahan yang dibuat pada hari H baru berlaku mulai hari H+1 (pukul 00.00 lokal).
 *
 * "Hari" = nomor hari lokal (epoch day), dihitung pemanggil dari jam dinding + zona waktu.
 */
data class PengaturanMenitPerUnit(
    private val berlaku: MenitPerUnit = MenitPerUnit.Bawaan,
    private val tertunda: MenitPerUnit? = null,
    private val hariTertundaBerlaku: Long = 0,
) {
    /** Menit per unit yang dipakai pada [hari]. */
    fun menitPada(hari: Long): MenitPerUnit = if (tertunda != null && hari >= hariTertundaBerlaku) tertunda else berlaku

    /** Mengubah pengaturan pada [hariIni]; baru berlaku mulai [hariIni] + 1 (BR-02). */
    fun diubah(
        baru: MenitPerUnit,
        hariIni: Long,
    ): PengaturanMenitPerUnit =
        PengaturanMenitPerUnit(
            berlaku = menitPada(hariIni),
            tertunda = baru,
            hariTertundaBerlaku = hariIni + 1,
        )
}

/**
 * Detik yang diberikan satu unit selesai (BR-01, BR-10).
 * Mode suara = penuh; mode tanpa suara = setengahnya.
 */
fun detikPerUnit(
    menitPerUnit: MenitPerUnit,
    mode: ModeBaca,
): Long {
    val penuh = menitPerUnit.menit * DETIK_PER_MENIT
    return if (mode == ModeBaca.TANPA_SUARA) penuh / PEMBAGI_TANPA_SUARA else penuh
}

/**
 * Apakah mode tanpa suara sudah memenuhi waktu minimal di layar (BR-10).
 * Durasi dari jam monotonik (BR-12): selisih `monotonikMs`, bukan jam dinding.
 */
fun memenuhiWaktuMinimal(
    durasiMs: Long,
    waktuMinimalMs: Long,
): Boolean = durasiMs >= waktuMinimalMs
