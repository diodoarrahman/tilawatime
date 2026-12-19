package io.github.diodoarrahman.tilawatime.shared.verifikasi

import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.HasilIzinMikrofon
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.KeadaanPeriksa
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.Kesiapan
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PemeriksaBacaan
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PengendaliMikrofon
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PermintaanPeriksa
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Tahap kartu membaca di layar mushaf. */
enum class FaseBaca {
    /** Belum mulai atau sudah berhenti; tombol mikrofon siap ditekan. */
    SIAP,

    /** Menyiapkan mesin (muat model), sebentar. */
    MEMUAT,
    MEREKAM,

    /** Menjelaskan kenapa mikrofon dibutuhkan, sebelum dialog izin sistem. */
    MINTA_IZIN,
    IZIN_DITOLAK,
    IZIN_DITOLAK_PERMANEN,

    /** HP atau mesin tidak sanggup: tawarkan mode tanpa suara (BR-10). */
    TIDAK_DIDUKUNG,
}

/** Yang digambar kartu membaca: tahap + keadaan pemeriksaan terakhir (bila ada). */
data class TampilanBaca(
    val fase: FaseBaca,
    val keadaan: KeadaanPeriksa? = null,
)

/**
 * Mesin keadaan kartu membaca: tombol mikrofon -> cek kesiapan -> izin -> merekam -> centang ayat -> selesai.
 * Dipisah dari layar supaya jalurnya bisa dites tanpa HP; layar hanya menggambar [tampilan] dan meneruskan klik.
 *
 * @param saatSelesai dipanggil bila unit boleh dicatat selesai: pengguna menekan "Selesai" ([selesai]) atau
 *   pemeriksa berhenti sendiri karena BR-04 terpenuhi dan pengguna diam.
 */
class KendaliPemeriksaan(
    private val pemeriksa: PemeriksaBacaan,
    private val mikrofon: PengendaliMikrofon,
    private val permintaan: PermintaanPeriksa,
    private val scope: CoroutineScope,
    private val saatSelesai: () -> Unit,
) {
    private val keadaanTampilan = MutableStateFlow(TampilanBaca(FaseBaca.SIAP))
    val tampilan: StateFlow<TampilanBaca> = keadaanTampilan.asStateFlow()

    private var pekerjaanRekam: Job? = null
    private var penggunaBerhenti = false

    /** Tombol mikrofon: mulai membaca, atau berhenti bila sedang merekam. */
    fun tekanMikrofon() {
        when (keadaanTampilan.value.fase) {
            FaseBaca.MEREKAM -> berhenti()
            FaseBaca.MEMUAT, FaseBaca.MINTA_IZIN -> Unit
            else -> mulai()
        }
    }

    /** Pengguna setuju dengan penjelasan lalu dialog izin sistem dimunculkan. */
    fun setujuiPenjelasanIzin() {
        scope.launch {
            when (mikrofon.mintaIzin()) {
                HasilIzinMikrofon.DIIZINKAN -> mulai()
                HasilIzinMikrofon.DITOLAK -> ubahFase(FaseBaca.IZIN_DITOLAK)
                HasilIzinMikrofon.DITOLAK_PERMANEN -> ubahFase(FaseBaca.IZIN_DITOLAK_PERMANEN)
            }
        }
    }

    /** Pengguna memilih "nanti saja" pada penjelasan atau pesan izin ditolak. */
    fun tutupPesan() = ubahFase(FaseBaca.SIAP)

    fun bukaPengaturan() = mikrofon.bukaPengaturan()

    /** Berhenti merekam tanpa menyelesaikan unit. */
    fun berhenti() {
        penggunaBerhenti = true
        scope.launch { pemeriksa.berhenti() }
    }

    /** Tombol "Selesai baca": berhenti merekam lalu minta unit dicatat. */
    fun selesai() {
        penggunaBerhenti = true
        scope.launch {
            pemeriksa.berhenti()
            saatSelesai()
        }
    }

    /** Layar ditinggalkan: lepaskan mikrofon. */
    fun batal() {
        penggunaBerhenti = true
        pekerjaanRekam?.cancel()
        mikrofon.layarTetapMenyala(false)
        scope.launch { pemeriksa.berhenti() }
    }

    private fun mulai() {
        scope.launch {
            ubahFase(FaseBaca.MEMUAT)
            when (pemeriksa.kesiapan()) {
                Kesiapan.SIAP -> rekam()
                Kesiapan.BUTUH_IZIN_MIKROFON -> ubahFase(FaseBaca.MINTA_IZIN)
                Kesiapan.TIDAK_DIDUKUNG -> ubahFase(FaseBaca.TIDAK_DIDUKUNG)
            }
        }
    }

    private fun rekam() {
        penggunaBerhenti = false
        ubahFase(FaseBaca.MEREKAM)
        mikrofon.layarTetapMenyala(true)
        pekerjaanRekam =
            scope.launch {
                try {
                    pemeriksa.periksa(permintaan).collect { baru ->
                        keadaanTampilan.update { it.copy(keadaan = baru) }
                    }
                } finally {
                    mikrofon.layarTetapMenyala(false)
                }
                ubahFase(FaseBaca.SIAP)
                if (!penggunaBerhenti && keadaanTampilan.value.keadaan?.bolehSelesai == true) saatSelesai()
            }
    }

    private fun ubahFase(fase: FaseBaca) = keadaanTampilan.update { it.copy(fase = fase) }
}
