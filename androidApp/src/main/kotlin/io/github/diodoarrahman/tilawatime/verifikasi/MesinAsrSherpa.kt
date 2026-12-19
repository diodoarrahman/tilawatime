package io.github.diodoarrahman.tilawatime.verifikasi

import android.content.Context
import android.content.res.AssetManager
import com.k2fsa.sherpa.onnx.OfflineModelConfig
import com.k2fsa.sherpa.onnx.OfflineRecognizer
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig
import com.k2fsa.sherpa.onnx.OfflineZipformerCtcModelConfig
import io.github.diodoarrahman.tilawatime.BuildConfig

private const val FOLDER_ASET = "verifikasi"
internal const val ASET_MODEL = "$FOLDER_ASET/model.int8.onnx"
internal const val ASET_TOKENS = "$FOLDER_ASET/tokens.txt"
internal const val ASET_PEMOTONG_SUARA = "$FOLDER_ASET/silero_vad.onnx"

/** Jumlah utas hitung untuk model. Dua cukup untuk HP kelas Rp2 juta tanpa membuat HP panas; ukur ulang di PR 7. */
private const val JUMLAH_UTAS_MODEL = 2

/**
 * Mesin pengenal bacaan memakai sherpa-onnx dan model Conformer-CTC `quran-asr-tiny` (ADR-0005).
 * Satu objek dipakai bergiliran: [ubahKeTeks] aman dipanggil dari beberapa utas, tetapi diproses satu per satu.
 */
class MesinAsrSherpa private constructor(
    private val pengenal: OfflineRecognizer,
) : MesinAsr {
    @Synchronized
    override fun ubahKeTeks(sampel: FloatArray): String {
        val aliran = pengenal.createStream()
        try {
            aliran.acceptWaveform(sampel, LAJU_SAMPEL_HZ)
            pengenal.decode(aliran)
            return pengenal.getResult(aliran).text
        } finally {
            aliran.release()
        }
    }

    @Synchronized
    override fun close() = pengenal.release()

    companion object {
        /**
         * Memuat model dari aset. BERAT (memeriksa sha256 ±19 MB lalu membaca model): panggil dari thread latar.
         *
         * @throws MesinGagalDimuat bila berkas hilang, sha256 tidak cocok, atau pustaka native gagal dimuat.
         */
        fun muat(context: Context): MesinAsrSherpa {
            val aset = context.applicationContext.assets
            periksaAset(aset, ASET_MODEL, BuildConfig.SHA256_MODEL_VERIFIKASI)
            periksaAset(aset, ASET_TOKENS, BuildConfig.SHA256_DAFTAR_HURUF)
            return try {
                val model =
                    OfflineModelConfig(
                        zipformerCtc = OfflineZipformerCtcModelConfig(model = ASET_MODEL),
                        tokens = ASET_TOKENS,
                        numThreads = JUMLAH_UTAS_MODEL,
                    )
                MesinAsrSherpa(OfflineRecognizer(aset, OfflineRecognizerConfig(modelConfig = model)))
                // Galat native bisa berjenis apa saja; artinya satu: mesin tidak siap.
            } catch (
                @Suppress("TooGenericExceptionCaught") galat: Exception,
            ) {
                throw MesinGagalDimuat("Model verifikasi gagal dimuat", galat)
            } catch (galat: UnsatisfiedLinkError) {
                throw MesinGagalDimuat("Pustaka native sherpa-onnx tidak cocok dengan HP ini", galat)
            }
        }

        internal fun periksaAset(
            aset: AssetManager,
            nama: String,
            sha256Harapan: String,
        ) {
            val cocok =
                try {
                    cocokSha256(aset.open(nama), sha256Harapan)
                } catch (galat: java.io.IOException) {
                    throw MesinGagalDimuat("Berkas $nama tidak ada di aplikasi", galat)
                }
            if (!cocok) throw MesinGagalDimuat("Berkas $nama rusak: sha256 tidak cocok")
        }
    }
}
