package io.github.diodoarrahman.tilawatime.verifikasi

import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.KeadaanPeriksa
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.MasalahPeriksa
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.Pencocok
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PermintaanPeriksa
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicInteger

private const val MS_PER_DETIK = 1_000L

/** SEMENTARA (ADR-0018): diam selama ini sesudah BR-04 terpenuhi = pengguna dianggap sudah selesai membaca. */
internal const val JEDA_SELESAI_OTOMATIS_MS = 2_000L

/** SEMENTARA: tidak ada ucapan terdeteksi selama ini sejak merekam mulai = tampilkan "suara tidak terdengar". */
internal const val BATAS_TIDAK_TERDENGAR_MS = 8_000L

/** Alat yang dipakai satu sesi pemeriksaan. Dikelompokkan supaya konstruktor [SesiPeriksa] tetap ringkas. */
internal class PeralatanPeriksa(
    val mesin: MesinAsr,
    val pemotong: PemotongSuara,
    val pencocok: Pencocok,
    val catatan: CatatanSkor,
    val ukurMs: () -> Long,
    val dispatcherKerja: CoroutineDispatcher,
)

/**
 * Satu sesi pemeriksaan: mikrofon merekam terus, sementara potongan ucapan yang sudah selesai diproses mesin di
 * latar. Hasilnya dialirkan ke [keluar] sebagai [KeadaanPeriksa].
 *
 * Alurnya seperti dapur restoran: pelayan (perekam) menaruh pesanan (potongan ucapan) di meja antrean, koki
 * (mesin + pencocok) mengerjakannya satu per satu, dan pelayan tidak berhenti menerima pesanan baru.
 */
internal class SesiPeriksa(
    private val permintaan: PermintaanPeriksa,
    private val alat: PeralatanPeriksa,
    private val keluar: SendChannel<KeadaanPeriksa>,
) {
    private val kunciKeadaan = Mutex()
    private var keadaan =
        KeadaanPeriksa(ayatTerverifikasi = emptySet(), jumlahAyat = permintaan.ayat.size, bolehSelesai = false)
    private val teksDidengar = mutableListOf<String>()
    private val antrean = AtomicInteger(0)

    @Volatile private var lulus = false

    @Volatile private var mesinGagal = false

    @Volatile private var sunyiMs = 0L

    @Volatile private var pekerjaanRekam: Job? = null
    private var nomorPotongan = 0

    /** Menjalankan sesi sampai [berhenti] selesai, mikrofon bermasalah, atau selesai otomatis. */
    suspend fun jalankan(
        sumber: SumberSuara,
        berhenti: CompletableDeferred<Unit>,
    ) {
        kirim { it }
        val segmen = Channel<FloatArray>(Channel.UNLIMITED)
        coroutineScope {
            val pekerja = launch(alat.dispatcherKerja) { for (potongan in segmen) proses(potongan) }
            val perekam = launch { rekam(sumber, segmen) }
            pekerjaanRekam = perekam
            val penunggu =
                launch {
                    berhenti.await()
                    perekam.cancel()
                }
            perekam.join()
            penunggu.cancel()
            alat.pemotong.selesai().forEach {
                antrean.incrementAndGet()
                segmen.send(it)
            }
            segmen.close()
            pekerja.join()
        }
    }

    private suspend fun rekam(
        sumber: SumberSuara,
        segmen: Channel<FloatArray>,
    ) {
        var audioMs = 0L
        var adaUcapan = false
        try {
            sumber.rekam().collect { potongan ->
                val durasiMs = potongan.size * MS_PER_DETIK / LAJU_SAMPEL_HZ
                audioMs += durasiMs
                val selesaiDipotong = alat.pemotong.masukkan(potongan)
                selesaiDipotong.forEach {
                    antrean.incrementAndGet()
                    segmen.send(it)
                }
                if (selesaiDipotong.isNotEmpty()) adaUcapan = true
                sunyiMs = if (alat.pemotong.sedangBicara || selesaiDipotong.isNotEmpty()) 0L else sunyiMs + durasiMs
                if (!adaUcapan &&
                    audioMs >= BATAS_TIDAK_TERDENGAR_MS
                ) {
                    kirim { it.copy(masalah = MasalahPeriksa.SUARA_TIDAK_TERDENGAR) }
                }
                periksaSelesaiOtomatis()
            }
        } catch (_: MikrofonTidakTersedia) {
            kirim { it.copy(masalah = MasalahPeriksa.MIKROFON_TIDAK_TERSEDIA) }
        }
    }

    // Galat mesin berjenis apa saja; artinya satu: mesin tidak bisa dipakai lagi di sesi ini.
    @Suppress("TooGenericExceptionCaught")
    private suspend fun proses(potongan: FloatArray) {
        try {
            if (mesinGagal) return
            val mulai = alat.ukurMs()
            val teks = alat.mesin.ubahKeTeks(potongan)
            val prosesMs = alat.ukurMs() - mulai
            if (teks.isNotBlank()) teksDidengar += teks
            val hasil = alat.pencocok.cocokkan(permintaan, teksDidengar.toList())
            lulus = hasil.unitLulus
            kirim {
                it.copy(
                    ayatTerverifikasi = hasil.ayatTerverifikasi,
                    bolehSelesai = hasil.unitLulus,
                    masalah = null,
                )
            }
            catat(potongan, prosesMs, teks, hasil.ayatTerverifikasi.size, hasil.unitLulus)
        } catch (galat: CancellationException) {
            throw galat
        } catch (_: Exception) {
            mesinGagal = true
            kirim { it.copy(masalah = MasalahPeriksa.MESIN_GAGAL) }
        } finally {
            antrean.decrementAndGet()
            periksaSelesaiOtomatis()
        }
    }

    /** BR-04 terpenuhi, semua ucapan sudah diproses, dan pengguna diam cukup lama: berhenti merekam sendiri. */
    private fun periksaSelesaiOtomatis() {
        if (lulus && antrean.get() == 0 && sunyiMs >= JEDA_SELESAI_OTOMATIS_MS) pekerjaanRekam?.cancel()
    }

    private fun catat(
        potongan: FloatArray,
        prosesMs: Long,
        teks: String,
        terverifikasi: Int,
        lulusSekarang: Boolean,
    ) {
        nomorPotongan++
        alat.catatan.catat(
            BarisSkor(
                urutan = nomorPotongan,
                durasiAudioMs = potongan.size * MS_PER_DETIK / LAJU_SAMPEL_HZ,
                prosesMs = prosesMs,
                jumlahKataDidengar = teks.split(' ').count { it.isNotEmpty() },
                ayatTerverifikasi = terverifikasi,
                jumlahAyat = permintaan.ayat.size,
                unitLulus = lulusSekarang,
            ),
        )
    }

    private suspend fun kirim(ubah: (KeadaanPeriksa) -> KeadaanPeriksa) {
        kunciKeadaan.withLock {
            keadaan = ubah(keadaan)
            keluar.send(keadaan)
        }
    }
}
