package io.github.diodoarrahman.tilawatime.shared.domain.aturan

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Saldo

/** Saldo maksimal dalam menit (BR-03). */
const val MAKS_SALDO_MENIT = 120

/** Saldo maksimal dalam detik (BR-03). */
const val MAKS_SALDO_DETIK = MAKS_SALDO_MENIT * DETIK_PER_MENIT

/**
 * Hasil menambah saldo: [detikDicatat] adalah yang benar-benar ditulis ke buku kas,
 * [terpotong] true bila sebagian dibuang karena batas (BR-03).
 */
data class PenambahanSaldo(
    val detikDicatat: Long,
    val terpotong: Boolean,
)

/**
 * Saldo = jumlah seluruh baris buku kas (BR-16), dijaga di 0..[MAKS_SALDO_DETIK] (BR-03).
 * Penjaga ini hanya jaring pengaman; batas utama diterapkan saat baris ditulis
 * ([hitungPenambahan], [hitungPengurangan]), jadi buku kas selalu mencerminkan saldo nyata.
 */
fun saldoDari(jumlahPerBaris: List<Long>): Saldo = Saldo(jumlahPerBaris.sum().coerceIn(0L, MAKS_SALDO_DETIK))

/** Berapa detik yang boleh dicatat bila [tambahan] ditambahkan ke [saldoSaatIni] (BR-03). */
fun hitungPenambahan(
    saldoSaatIni: Saldo,
    tambahan: Long,
): PenambahanSaldo {
    val ruang = (MAKS_SALDO_DETIK - saldoSaatIni.detik).coerceAtLeast(0L)
    val dicatat = minOf(tambahan, ruang)
    return PenambahanSaldo(detikDicatat = dicatat, terpotong = dicatat < tambahan)
}

/** Berapa detik yang boleh dikurangkan: tidak pernah membuat saldo negatif (BR-07, BR-16). */
fun hitungPengurangan(
    saldoSaatIni: Saldo,
    dipakai: Long,
): Long = dipakai.coerceIn(0L, saldoSaatIni.detik)
