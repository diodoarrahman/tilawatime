package io.github.diodoarrahman.tilawatime.shared.domain.aturan

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.HasilUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen

/** Jendela anti-ulang dalam jam (BR-05). */
const val JENDELA_ULANG_JAM = 24L

private const val MS_PER_JAM = 3_600_000L

/** Jendela anti-ulang dalam milidetik (BR-05). */
const val JENDELA_ULANG_MS = JENDELA_ULANG_JAM * MS_PER_JAM

/** Satu bacaan unit yang baru selesai. */
data class BacaanUnit(
    val unit: IdUnit,
    val mode: ModeBaca,
    val mulai: Momen,
    val selesai: Momen,
)

/**
 * Keadaan yang diperlukan untuk memutuskan:
 * [penandaTilawah] posisi penanda suara (BR-06), [selesaiTerakhir] kapan unit yang sama
 * (dengan mode yang sama) terakhir menambah menit, atau null bila belum pernah (BR-05).
 */
data class KeadaanBaca(
    val penandaTilawah: IdUnit,
    val selesaiTerakhir: Momen?,
)

/** Nomor unit pertama di mushaf (BR-22: tujuan penanda setelah khatam). */
const val URUTAN_UNIT_PERTAMA = 1

/**
 * Unit yang menjadi penanda tilawah setelah [unit] selesai. Bila [unit] adalah unit terakhir
 * ([jumlahUnit]), penanda kembali ke unit pertama (BR-22). [jumlahUnit] null = tidak ada batas.
 */
fun unitSetelah(
    unit: IdUnit,
    jumlahUnit: Int?,
): IdUnit =
    if (jumlahUnit != null && unit.urutan >= jumlahUnit) {
        IdUnit(URUTAN_UNIT_PERTAMA)
    } else {
        IdUnit(unit.urutan + 1)
    }

/**
 * True bila bacaan bersuara [unit] adalah unit terakhir mushaf, yaitu khatam (BR-22).
 * Layar apresiasi memakai ini; mode tanpa suara tidak membaca mushaf, jadi tidak pernah khatam.
 */
fun khatam(
    unit: IdUnit,
    mode: ModeBaca,
    jumlahUnit: Int,
): Boolean = mode == ModeBaca.SUARA && unit.urutan == jumlahUnit

/** Dua penanda yang terpisah (BR-11). */
data class PenandaBaca(
    val tilawah: IdUnit,
    val tanpaSuara: IdUnit,
) {
    /**
     * Penanda setelah [unit] selesai dibaca di [mode]: hanya penanda mode itu yang maju (BR-11).
     * Penanda tilawah kembali ke unit pertama setelah unit terakhir ([jumlahUnit], BR-22).
     */
    fun setelahSelesai(
        unit: IdUnit,
        mode: ModeBaca,
        jumlahUnit: Int? = null,
    ): PenandaBaca =
        when (mode) {
            ModeBaca.SUARA -> copy(tilawah = unitSetelah(unit, jumlahUnit))
            ModeBaca.TANPA_SUARA -> copy(tanpaSuara = IdUnit(unit.urutan + 1))
        }
}

/**
 * Apakah [sekarang] sudah 24 jam atau lebih setelah [terakhir] (BR-05).
 *
 * Normalnya selisih jam monotonik (BR-12: memundurkan jam HP tidak membuka ulang).
 * Bila jam monotonik sekarang lebih kecil dari yang tercatat, HP pasti restart sejak itu;
 * hanya pada kasus ini jam dinding dipakai (F-002). Selisih dinding negatif = belum lewat.
 */
fun sudahLewat24Jam(
    terakhir: Momen,
    sekarang: Momen,
): Boolean {
    val restart = sekarang.monotonikMs < terakhir.monotonikMs
    val selisihMs =
        if (restart) {
            sekarang.dindingMs - terakhir.dindingMs
        } else {
            sekarang.monotonikMs - terakhir.monotonikMs
        }
    return selisihMs >= JENDELA_ULANG_MS
}

/**
 * Mengembalikan alasan unit TIDAK menambah menit, atau null bila boleh (BR-05, BR-06, BR-10).
 * Urutan cek: waktu minimal (BR-10, hanya tanpa suara), ulang 24 jam (BR-05), penanda (BR-06, hanya suara).
 * Durasi dari jam monotonik (BR-12).
 */
fun alasanTidakBertambah(
    bacaan: BacaanUnit,
    keadaan: KeadaanBaca,
    waktuMinimalTanpaSuaraMs: Long,
): HasilUnit? {
    val durasiMs = bacaan.selesai.monotonikMs - bacaan.mulai.monotonikMs
    val terlaluCepat =
        bacaan.mode == ModeBaca.TANPA_SUARA && !memenuhiWaktuMinimal(durasiMs, waktuMinimalTanpaSuaraMs)
    val terakhir = keadaan.selesaiTerakhir
    val terlaluSering = terakhir != null && !sudahLewat24Jam(terakhir, bacaan.selesai)
    val diluarPenanda = bacaan.mode == ModeBaca.SUARA && bacaan.unit != keadaan.penandaTilawah
    return when {
        terlaluCepat -> HasilUnit.BelumMencapaiWaktuMinimal
        terlaluSering -> HasilUnit.SudahDibacaDalam24Jam
        diluarPenanda -> HasilUnit.BukanUnitDiPenanda
        else -> null
    }
}
