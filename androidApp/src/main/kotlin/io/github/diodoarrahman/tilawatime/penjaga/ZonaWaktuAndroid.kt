package io.github.diodoarrahman.tilawatime.penjaga

import io.github.diodoarrahman.tilawatime.shared.domain.aturan.ZonaWaktu
import java.util.TimeZone

/**
 * Zona waktu perangkat untuk aturan "hari lokal" (BR-02, BR-08, BR-17). Dibaca ulang tiap dipakai,
 * jadi mengikuti perubahan zona atau musim (DST) tanpa memulai ulang aplikasi.
 */
object ZonaWaktuAndroid : ZonaWaktu {
    override fun offsetMs(dindingMs: Long): Long = TimeZone.getDefault().getOffset(dindingMs).toLong()
}
