package io.github.diodoarrahman.tilawatime.verifikasi

import android.content.Context
import com.k2fsa.sherpa.onnx.SileroVadModelConfig
import com.k2fsa.sherpa.onnx.Vad
import com.k2fsa.sherpa.onnx.VadModelConfig
import io.github.diodoarrahman.tilawatime.BuildConfig

/**
 * Pemotong suara (VAD, "voice activity detection"): memotong aliran mikrofon di jeda napas supaya mesin
 * mengenali satu kalimat demi satu kalimat, bukan menunggu pengguna selesai membaca. Analogi: penjaga pintu yang
 * hanya meneruskan orang yang sedang bicara dan membiarkan keheningan lewat.
 */
interface PemotongSuara {
    /** `true` selama potongan terakhir yang masuk masih berisi ucapan. */
    val sedangBicara: Boolean

    /** Memasukkan satu potongan mikrofon; mengembalikan potongan ucapan yang baru saja selesai (bisa kosong). */
    fun masukkan(potongan: FloatArray): List<FloatArray>

    /** Dipanggil saat merekam berhenti: mengeluarkan ucapan terakhir yang belum sempat terpotong. */
    fun selesai(): List<FloatArray>

    fun lepas()
}

private const val AMBANG_SUARA = 0.5f
private const val JEDA_MEMOTONG_DETIK = 0.5f
private const val UCAPAN_TERPENDEK_DETIK = 0.25f
private const val JENDELA_SILERO = 512

/** Satu potongan ucapan tidak boleh lebih panjang dari ini, supaya waktu proses mesin tetap terkendali. */
internal const val UCAPAN_TERPANJANG_DETIK = 15f
private const val UTAS_VAD = 1

/** Pemotong suara memakai model Silero VAD lewat sherpa-onnx. */
class PemotongSuaraSilero private constructor(
    private val vad: Vad,
) : PemotongSuara {
    override val sedangBicara: Boolean
        get() = vad.isSpeechDetected()

    override fun masukkan(potongan: FloatArray): List<FloatArray> {
        vad.acceptWaveform(potongan)
        return ambilSelesai()
    }

    override fun selesai(): List<FloatArray> {
        vad.flush()
        return ambilSelesai()
    }

    override fun lepas() = vad.release()

    private fun ambilSelesai(): List<FloatArray> {
        val hasil = mutableListOf<FloatArray>()
        while (!vad.empty()) {
            hasil += vad.front().samples
            vad.pop()
        }
        return hasil
    }

    companion object {
        /** Memuat model dari aset setelah cek sha256. BERAT sedikit: panggil dari thread latar. */
        fun muat(context: Context): PemotongSuaraSilero {
            val aset = context.applicationContext.assets
            MesinAsrSherpa.periksaAset(aset, ASET_PEMOTONG_SUARA, BuildConfig.SHA256_PEMOTONG_SUARA)
            return try {
                val silero =
                    SileroVadModelConfig(
                        model = ASET_PEMOTONG_SUARA,
                        threshold = AMBANG_SUARA,
                        minSilenceDuration = JEDA_MEMOTONG_DETIK,
                        minSpeechDuration = UCAPAN_TERPENDEK_DETIK,
                        windowSize = JENDELA_SILERO,
                        maxSpeechDuration = UCAPAN_TERPANJANG_DETIK,
                    )
                val konfigurasi =
                    VadModelConfig(sileroVadModelConfig = silero, sampleRate = LAJU_SAMPEL_HZ, numThreads = UTAS_VAD)
                PemotongSuaraSilero(Vad(aset, konfigurasi))
            } catch (galat: UnsatisfiedLinkError) {
                throw MesinGagalDimuat("Pustaka native sherpa-onnx tidak cocok dengan HP ini", galat)
            }
        }
    }
}
