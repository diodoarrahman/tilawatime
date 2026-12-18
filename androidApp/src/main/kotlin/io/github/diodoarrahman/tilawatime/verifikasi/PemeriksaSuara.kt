package io.github.diodoarrahman.tilawatime.verifikasi

import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.KeadaanPeriksa
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.Kesiapan
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.MasalahPeriksa
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PemeriksaBacaan
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.Pencocok
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PermintaanPeriksa
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val DURASI_UJI_KECEPATAN_DETIK = 5

/** Batas ADR-0005: 10 detik audio harus selesai < 2 detik, jadi 5 detik audio < 1 detik. SEMENTARA sampai PR 7. */
internal const val BATAS_UJI_KECEPATAN_MS = 1_000L

/** Tiga bagian yang bergantung pada HP, dikelompokkan agar bisa diganti palsu di test. */
class PerangkatSuara(
    val sumberSuara: SumberSuara,
    val muatMesin: () -> MesinAsr,
    val buatPemotong: () -> PemotongSuara,
)

/**
 * Pemeriksa bacaan memakai suara (ADR-0005, ADR-0017): mikrofon -> pemotong suara -> mesin -> [Pencocok].
 * Menggantikan verifikator sementara di PR 6.
 *
 * Satu objek melayani satu sesi pada satu waktu. Mesin dimuat sekali (lambat, ±19 MB) lalu dipakai ulang.
 *
 * @param perangkat sumber suara, pemuat mesin, dan pembuat pemotong suara baru untuk tiap sesi. Mesin dimuat di
 *   [dispatcherKerja]; gagal dimuat berarti [Kesiapan.TIDAK_DIDUKUNG].
 * @param izinDiberikan apakah izin mikrofon sudah ada.
 */
class PemeriksaSuara(
    private val perangkat: PerangkatSuara,
    private val pencocok: Pencocok,
    private val izinDiberikan: () -> Boolean,
    private val catatan: CatatanSkor = CatatanSkor.Kosong,
    private val ukurMs: () -> Long = { System.nanoTime() / NANO_PER_MILI },
    private val dispatcherKerja: CoroutineDispatcher = Dispatchers.Default,
) : PemeriksaBacaan {
    private val kunciMesin = Mutex()
    private var mesin: MesinAsr? = null
    private var tidakDidukung = false

    @Volatile private var sinyalBerhenti = CompletableDeferred<Unit>()

    override suspend fun kesiapan(): Kesiapan =
        when {
            !izinDiberikan() -> Kesiapan.BUTUH_IZIN_MIKROFON
            siapkanMesin() == null -> Kesiapan.TIDAK_DIDUKUNG
            else -> Kesiapan.SIAP
        }

    /**
     * Mulai merekam dan memeriksa. Aliran selesai bila [berhenti] dipanggil, mikrofon bermasalah, atau pengguna
     * sudah memenuhi BR-04 lalu diam sebentar. Dikumpulkan satu pengumpul pada satu waktu.
     */
    override fun periksa(permintaan: PermintaanPeriksa): Flow<KeadaanPeriksa> =
        channelFlow {
            val awal =
                KeadaanPeriksa(ayatTerverifikasi = emptySet(), jumlahAyat = permintaan.ayat.size, bolehSelesai = false)
            val mesinSiap = if (izinDiberikan()) siapkanMesin() else null
            if (mesinSiap == null) {
                val masalah =
                    if (izinDiberikan()) MasalahPeriksa.MESIN_GAGAL else MasalahPeriksa.MIKROFON_TIDAK_TERSEDIA
                send(awal.copy(masalah = masalah))
            } else {
                sinyalBerhenti = CompletableDeferred()
                val pemotong = withContext(dispatcherKerja) { perangkat.buatPemotong() }
                try {
                    val alat = PeralatanPeriksa(mesinSiap, pemotong, pencocok, catatan, ukurMs, dispatcherKerja)
                    SesiPeriksa(permintaan, alat, channel).jalankan(perangkat.sumberSuara, sinyalBerhenti)
                } finally {
                    pemotong.lepas()
                }
            }
        }

    override suspend fun berhenti() {
        sinyalBerhenti.complete(Unit)
    }

    /** Memuat mesin sekali dan menguji kecepatannya. `null` bila gagal dimuat atau terlalu lambat. */
    private suspend fun siapkanMesin(): MesinAsr? =
        kunciMesin.withLock {
            if (mesin == null && !tidakDidukung) {
                mesin = withContext(dispatcherKerja) { muatDanUji() }
                tidakDidukung = mesin == null
            }
            mesin
        }

    private fun muatDanUji(): MesinAsr? {
        val dimuat =
            try {
                perangkat.muatMesin()
            } catch (_: MesinGagalDimuat) {
                return null
            }
        val mulai = ukurMs()
        dimuat.ubahKeTeks(FloatArray(DURASI_UJI_KECEPATAN_DETIK * LAJU_SAMPEL_HZ))
        val lama = ukurMs() - mulai
        return if (lama <= BATAS_UJI_KECEPATAN_MS) {
            dimuat
        } else {
            dimuat.close()
            null
        }
    }

    private companion object {
        const val NANO_PER_MILI = 1_000_000L
    }
}
