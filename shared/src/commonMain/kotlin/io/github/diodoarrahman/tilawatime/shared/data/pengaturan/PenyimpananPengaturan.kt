package io.github.diodoarrahman.tilawatime.shared.data.pengaturan

import io.github.diodoarrahman.tilawatime.shared.data.saldo.SumberMenitPerUnit
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.MENIT_PER_UNIT_BAWAAN
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.MenitPerUnit
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.PengaturanMenitPerUnit
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.ZonaWaktu
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.hariLokal
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Jam
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val SELISIH_HARI_BERIKUTNYA = 1L

/**
 * Menyimpan dan membaca pengaturan pengguna di Room (ADR-0016), sekaligus menjadi [SumberMenitPerUnit]
 * untuk saldo: dengan begitu buku kas memakai menit per bagian dari pengaturan tanpa diubah (F-009).
 *
 * Aturan "perubahan berlaku mulai besok" (BR-02) dihitung oleh [PengaturanMenitPerUnit] di otak aturan;
 * kelas ini hanya menyimpan angkanya.
 */
class PenyimpananPengaturan(
    private val dao: PengaturanDao,
    private val jam: Jam,
    private val zona: ZonaWaktu,
) : SumberMenitPerUnit {
    override suspend fun menitPada(hari: Long): MenitPerUnit = aturan(dao.ambil()).menitPada(hari)

    /** Pengaturan terkini; bila belum pernah disimpan, nilai bawaan (BR-01, BR-19). */
    suspend fun muat(): PengaturanPengguna = tampilan(dao.ambil())

    /** Sama dengan [muat] tetapi menyala ulang tiap pengaturan berubah, juga saat hari berganti dipanggil ulang. */
    fun amati(): Flow<PengaturanPengguna> = dao.amati().map { tampilan(it) }

    /**
     * Mengubah menit per bagian. Mengembalikan false (tanpa mengubah apa pun) bila [menit] di luar 5..15 (BR-02).
     * Nilai baru berlaku mulai pukul 00.00 hari berikutnya; unit hari ini tetap memakai nilai lama.
     */
    suspend fun ubahMenitPerUnit(menit: Int): Boolean {
        val baru = MenitPerUnit.atau(menit) ?: return false
        val lama = dao.ambil() ?: bawaan()
        val hariIni = hariIni()
        val hasil = aturan(lama).diubah(baru, hariIni)
        dao.simpan(
            lama.copy(
                menitBerlaku = hasil.menitPada(hariIni).menit,
                menitTertunda = hasil.menitPada(hariIni + SELISIH_HARI_BERIKUTNYA).menit,
                hariTertundaBerlaku = hariIni + SELISIH_HARI_BERIKUTNYA,
            ),
        )
        return true
    }

    suspend fun tandaiOnboardingSelesai() = perbarui { it.copy(onboardingSelesai = true) }

    /** Persetujuan analitik anonim (BR-19). Hanya menyimpan pilihan; belum ada kode jaringan (L-04). */
    suspend fun setAnalitikSetuju(setuju: Boolean) = perbarui { it.copy(analitikSetuju = setuju) }

    /** Persetujuan laporan crash (BR-19). Hanya menyimpan pilihan; belum ada kode jaringan (L-04). */
    suspend fun setCrashSetuju(setuju: Boolean) = perbarui { it.copy(crashSetuju = setuju) }

    private suspend fun perbarui(ubah: (PengaturanEntity) -> PengaturanEntity) {
        dao.simpan(ubah(dao.ambil() ?: bawaan()))
    }

    private fun hariIni(): Long = hariLokal(jam.sekarang().dindingMs, zona)

    private fun tampilan(entitas: PengaturanEntity?): PengaturanPengguna {
        val baris = entitas ?: return PengaturanPengguna()
        val hari = hariIni()
        val tertundaBelumBerlaku = baris.menitTertunda != null && hari < baris.hariTertundaBerlaku
        return PengaturanPengguna(
            menitBerlaku = aturan(baris).menitPada(hari).menit,
            menitTertunda = if (tertundaBelumBerlaku) baris.menitTertunda else null,
            onboardingSelesai = baris.onboardingSelesai,
            analitikSetuju = baris.analitikSetuju,
            crashSetuju = baris.crashSetuju,
        )
    }
}

private fun aturan(baris: PengaturanEntity?): PengaturanMenitPerUnit {
    if (baris == null) return PengaturanMenitPerUnit()
    // Nilai tersimpan yang tidak sah (mustahil lewat jalur resmi) jatuh ke bawaan, bukan membuat aplikasi macet.
    val berlaku = MenitPerUnit.atau(baris.menitBerlaku) ?: MenitPerUnit.Bawaan
    val tertunda = baris.menitTertunda?.let { MenitPerUnit.atau(it) }
    return PengaturanMenitPerUnit(berlaku, tertunda, baris.hariTertundaBerlaku)
}

private fun bawaan() =
    PengaturanEntity(
        menitBerlaku = MENIT_PER_UNIT_BAWAAN, // BR-01
        menitTertunda = null,
        hariTertundaBerlaku = 0,
        onboardingSelesai = false,
        analitikSetuju = false, // BR-19
        crashSetuju = false, // BR-19
    )
