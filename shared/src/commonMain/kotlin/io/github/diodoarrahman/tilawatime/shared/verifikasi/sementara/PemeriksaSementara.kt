package io.github.diodoarrahman.tilawatime.shared.verifikasi.sementara

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Jam
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.KeadaanPeriksa
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.Kesiapan
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PemeriksaBacaan
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PermintaanPeriksa
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

// Bukan aturan main (BR): waktu minimal verifikator sementara, sampai M5 selesai. Diputuskan Diodo 2026-12-18.
const val MS_MINIMAL_PER_KATA = 500L
const val MS_MINIMAL_TERKECIL = 10_000L

private const val DETAK_MS = 250L

/** Lama tombol "Selesai" terkunci untuk [permintaan]. Hanya untuk verifikator sementara. */
fun waktuMinimalMs(permintaan: PermintaanPeriksa): Long =
    maxOf(MS_MINIMAL_TERKECIL, permintaan.ayat.sumOf { it.kata.size } * MS_MINIMAL_PER_KATA)

/**
 * Verifikator sementara: tidak mendengar apa pun, hanya menunggu waktu minimal lalu mengizinkan "Selesai".
 * Dihapus saat pemeriksa suara terpasang (F-007). Waktu dihitung dari jam monotonik (BR-12).
 */
class PemeriksaSementara(
    private val jam: Jam,
) : PemeriksaBacaan {
    override suspend fun kesiapan(): Kesiapan = Kesiapan.SIAP

    override fun periksa(permintaan: PermintaanPeriksa): Flow<KeadaanPeriksa> =
        flow {
            val total = waktuMinimalMs(permintaan)
            val awal = jam.sekarang().monotonikMs
            while (true) {
                val sisa = total - (jam.sekarang().monotonikMs - awal)
                if (sisa <= 0) break
                emit(keadaan(permintaan, sisa, total))
                delay(DETAK_MS)
            }
            emit(keadaan(permintaan, sisaMs = 0, total = total))
        }

    override suspend fun berhenti() = Unit

    private fun keadaan(
        permintaan: PermintaanPeriksa,
        sisaMs: Long,
        total: Long,
    ) = KeadaanPeriksa(
        ayatTerverifikasi = emptySet(),
        jumlahAyat = permintaan.ayat.size,
        bolehSelesai = sisaMs <= 0,
        sisaTungguMs = sisaMs,
        totalTungguMs = total,
    )
}
