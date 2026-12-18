package io.github.diodoarrahman.tilawatime.penjaga

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import io.github.diodoarrahman.tilawatime.TilawaApplication
import io.github.diodoarrahman.tilawatime.shared.data.db.KejadianPerlindunganEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

private const val ID_JOB = 2001

/** Android membatasi tugas berkala minimal 15 menit. */
private const val SELANG_PERIODIK_MENIT = 15L
private const val JENIS_DIAM_DIAM = "LAYANAN_TIDAK_BERDETAK"

/** Jadwal pemeriksaan berkala. */
object PengawasPenjaga {
    fun jadwalkan(context: Context) {
        val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
        val job =
            JobInfo
                .Builder(ID_JOB, ComponentName(context, PengawasJobService::class.java))
                .setPeriodic(TimeUnit.MINUTES.toMillis(SELANG_PERIODIK_MENIT))
                .setPersisted(true)
                .build()
        scheduler.schedule(job)
    }
}

/**
 * Pengawas (BR-14): bila penjaga seharusnya menyala tetapi tidak berdetak (mis. dibunuh penghemat baterai),
 * tampilkan "Perlindungan nonaktif" dan catat. Jaring pengaman kedua setelah pemeriksaan di dalam layanan.
 *
 * BATAS YANG DIKETAHUI: periodenya ±15 menit, jadi "dalam 1 menit" (BR-14) hanya tercapai untuk izin yang dicabut
 * (dideteksi layanan tiap detik), TIDAK untuk layanan yang dibunuh sistem.
 */
class PengawasJobService : JobService() {
    override fun onStartJob(params: JobParameters): Boolean {
        val app = application as TilawaApplication
        val status = StatusPenjaga(this)
        val sekarang = app.jam.sekarang().dindingMs
        val mati = status.diinginkan && sekarang - status.detakTerakhirMs > StatusPenjaga.BATAS_MATI_MS
        if (!mati) return false
        NotifikasiPenjaga.tampilkanNonaktif(this)
        CoroutineScope(Dispatchers.IO).launch {
            val entri = KejadianPerlindunganEntity(jenis = JENIS_DIAM_DIAM, waktuDindingMs = sekarang)
            app.database.kejadianPerlindunganDao().tambah(entri)
            jobFinished(params, false)
        }
        // Menyalakan ulang layanan dari latar dilarang Android 12+; pengguna diarahkan lewat notifikasi.
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean = false
}
