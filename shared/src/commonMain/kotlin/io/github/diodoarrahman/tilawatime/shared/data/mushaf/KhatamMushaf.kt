package io.github.diodoarrahman.tilawatime.shared.data.mushaf

import io.github.diodoarrahman.tilawatime.shared.domain.aturan.khatam
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.HasilUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca

/**
 * True bila [unit] yang baru dicatat selesai ([hasil]) adalah unit terakhir mushaf: layar apresiasi tampil (BR-22).
 * Hanya bacaan bersuara yang menambah menit yang dihitung; unit yang ditolak (mis. sudah dibaca dalam 24 jam)
 * tidak memicu khatam. Penanda tilawah kembali ke unit 1 dikerjakan buku kas (jumlah unit diisi di pemasangan).
 */
fun membuatKhatam(
    unit: UnitBaca,
    hasil: HasilUnit,
    jumlahUnit: Int,
): Boolean = hasil is HasilUnit.Bertambah && khatam(unit.id, ModeBaca.SUARA, jumlahUnit)
