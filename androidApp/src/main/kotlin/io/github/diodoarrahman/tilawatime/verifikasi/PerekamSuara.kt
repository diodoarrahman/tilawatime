package io.github.diodoarrahman.tilawatime.verifikasi

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive

/** Panjang satu potong suara yang dialirkan: 100 milidetik. Cukup kecil agar pemotong suara tidak terlambat. */
private const val POTONG_MS = 100
private const val MS_PER_DETIK = 1_000
private const val SAMPEL_PER_POTONG = LAJU_SAMPEL_HZ * POTONG_MS / MS_PER_DETIK

/** Buffer sistem dibuat sebesar empat potong supaya pembacaan yang telat sebentar tidak menghilangkan suara. */
private const val POTONG_PER_BUFFER = 4
private const val BITA_PER_SAMPEL = 2

/** Pembagi untuk mengubah sampel 16 bit (-32768..32767) menjadi pecahan -1..1. */
private const val SKALA_PCM16 = 32_768f

/** Mikrofon tidak bisa dipakai: izin dicabut, dipakai aplikasi lain, atau HP tidak punya mikrofon. */
class MikrofonTidakTersedia(
    pesan: String,
    penyebab: Throwable? = null,
) : Exception(pesan, penyebab)

/**
 * Mengubah [jumlah] sampel pertama dari [buffer] (16 bit bertanda, format bawaan mikrofon) menjadi pecahan
 * -1..1 yang diminta [MesinAsr]. Fungsi murni supaya mudah dites tanpa HP.
 */
fun konversiPcm16KeFloat(
    buffer: ShortArray,
    jumlah: Int,
): FloatArray = FloatArray(jumlah) { buffer[it] / SKALA_PCM16 }

/** Sumber potongan suara 16 kHz mono. Dipisah dari [PerekamSuara] agar pemeriksa bisa dites tanpa mikrofon. */
fun interface SumberSuara {
    fun rekam(): Flow<FloatArray>
}

/**
 * Merekam suara dari mikrofon sebagai aliran potongan 100 ms, 16 kHz mono (format yang diminta model).
 *
 * Privasi (SPEC L-03): suara hanya hidup di memori. Tidak ada MediaRecorder, tidak ada berkas, tidak ada
 * log isi suara; setiap potongan hilang setelah dipakai pengumpul alirannya.
 *
 * Mikrofon dilepas begitu pengumpul alirannya berhenti atau dibatalkan.
 * Analogi: keran yang otomatis menutup begitu gelasnya diambil.
 */
class PerekamSuara : SumberSuara {
    /**
     * Mulai merekam saat dikumpulkan. Izin RECORD_AUDIO harus sudah diberikan (lihat [izinMikrofonDiberikan]).
     * Kegagalan membuka mikrofon dilempar ke pengumpul sebagai [MikrofonTidakTersedia].
     */
    override fun rekam(): Flow<FloatArray> =
        flow {
            val perekam = bukaPerekam()
            try {
                perekam.startRecording()
                if (perekam.recordingState != AudioRecord.RECORDSTATE_RECORDING) {
                    throw MikrofonTidakTersedia("Mikrofon tidak mau mulai merekam (mungkin dipakai aplikasi lain)")
                }
                val buffer = ShortArray(SAMPEL_PER_POTONG)
                while (currentCoroutineContext().isActive) {
                    val terbaca = perekam.read(buffer, 0, buffer.size)
                    if (terbaca < 0) throw MikrofonTidakTersedia("Pembacaan mikrofon gagal (kode $terbaca)")
                    if (terbaca > 0) emit(konversiPcm16KeFloat(buffer, terbaca))
                }
            } finally {
                perekam.release()
            }
        }.flowOn(Dispatchers.IO)

    // Izin dicek pemanggil lewat izinMikrofonDiberikan; SecurityException tetap ditangkap sebagai jaring pengaman.
    @SuppressLint("MissingPermission")
    private fun bukaPerekam(): AudioRecord {
        val ukuranMinimum =
            AudioRecord.getMinBufferSize(
                LAJU_SAMPEL_HZ,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
        if (ukuranMinimum <= 0) gagal("HP ini tidak mendukung rekaman 16 kHz mono")
        val perekam =
            try {
                AudioRecord(
                    MediaRecorder.AudioSource.VOICE_RECOGNITION,
                    LAJU_SAMPEL_HZ,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    maxOf(ukuranMinimum, SAMPEL_PER_POTONG * POTONG_PER_BUFFER * BITA_PER_SAMPEL),
                )
            } catch (galat: SecurityException) {
                gagal("Izin mikrofon belum diberikan", galat)
            }
        if (perekam.state != AudioRecord.STATE_INITIALIZED) {
            perekam.release()
            gagal("Mikrofon tidak bisa dibuka (mungkin dipakai aplikasi lain)")
        }
        return perekam
    }

    private fun gagal(
        pesan: String,
        penyebab: Throwable? = null,
    ): Nothing = throw MikrofonTidakTersedia(pesan, penyebab)
}
