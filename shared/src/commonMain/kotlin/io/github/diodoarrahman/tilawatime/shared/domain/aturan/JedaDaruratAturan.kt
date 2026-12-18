package io.github.diodoarrahman.tilawatime.shared.domain.aturan

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** Hitung mundur untuk jeda darurat pertama hari itu, dalam detik (BR-08). */
const val HITUNG_MUNDUR_AWAL_DETIK = 30L

/** Lama jeda darurat berlaku setelah hitung mundur selesai, dalam detik: 5 menit (BR-08, F-001). */
const val LAMA_JEDA_DARURAT_DETIK = 5 * DETIK_PER_MENIT

/**
 * Pagar teknis agar penggandaan tidak meluap di tipe angka. BUKAN aturan main:
 * 30 detik x 2^20 sudah lebih dari setahun, jadi BR-08 ("tanpa batas") tetap berlaku di praktik.
 */
private const val MAKS_PANGKAT_PENGGANDAAN = 20

/**
 * Hitung mundur sebelum jeda aktif bila hari ini sudah ada [jumlahJedaHariIni] pemakaian (BR-08):
 * 30 d, 1 m, 2 m, 4 m, ... Setiap pemakaian berikutnya dua kali lipat.
 */
fun hitungMundurJeda(jumlahJedaHariIni: Int): Duration {
    val pangkat = jumlahJedaHariIni.coerceIn(0, MAKS_PANGKAT_PENGGANDAAN)
    return (HITUNG_MUNDUR_AWAL_DETIK shl pangkat).seconds
}

/**
 * Berapa jeda yang sudah dipakai di hari lokal yang sama dengan [sekarangDindingMs] (BR-08).
 * Hitungan kembali ke awal pada pukul 00.00 lokal.
 */
fun jumlahJedaHariIni(
    waktuJedaDindingMs: List<Long>,
    sekarangDindingMs: Long,
    zona: ZonaWaktu,
): Int {
    val hariIni = hariLokal(sekarangDindingMs, zona)
    return waktuJedaDindingMs.count { hariLokal(it, zona) == hariIni }
}
