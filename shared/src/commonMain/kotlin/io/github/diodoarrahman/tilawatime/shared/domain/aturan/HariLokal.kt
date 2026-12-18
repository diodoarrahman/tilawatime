package io.github.diodoarrahman.tilawatime.shared.domain.aturan

private const val MS_PER_HARI = 86_400_000L

/**
 * Zona waktu perangkat: selisih jam lokal terhadap UTC pada waktu tertentu (sudah termasuk
 * penyesuaian musim bila ada). Android mengisinya; test memakai nilai tetap.
 */
fun interface ZonaWaktu {
    fun offsetMs(dindingMs: Long): Long
}

/**
 * Nomor hari kalender lokal (epoch day) dari jam dinding. Pergantian hari pukul 00.00 lokal
 * untuk BR-02, BR-08, dan BR-17. Memakai `floorDiv` agar waktu sebelum 1970 tetap benar.
 */
fun hariLokal(
    dindingMs: Long,
    zona: ZonaWaktu,
): Long = (dindingMs + zona.offsetMs(dindingMs)).floorDiv(MS_PER_HARI)
