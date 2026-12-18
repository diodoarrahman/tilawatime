package io.github.diodoarrahman.tilawatime.penjaga

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import io.github.diodoarrahman.tilawatime.MainActivity

/** Draf teks notifikasi. Teks ke pengguna = keputusan produk (PERLU-DIODO), dikumpulkan di sini. */
object TeksNotifikasi {
    const val KANAL_TETAP = "Penjaga aktif"
    const val KANAL_PERINGATAN = "Peringatan penjaga"
    const val TETAP_JUDUL = "TilawaTime menjaga waktu layarmu"
    const val TETAP_ISI = "Aplikasi yang kamu kunci akan tertutup saat waktu layar habis."
    const val SATU_MENIT_JUDUL = "Waktu layar tinggal 1 menit"
    const val SATU_MENIT_ISI = "Baca 1 bagian untuk menambah waktu."
    const val NONAKTIF_JUDUL = "Perlindungan nonaktif"
    const val NONAKTIF_ISI = "Penjaga TilawaTime berhenti atau izinnya dicabut. Ketuk untuk memperbaikinya."
}

/** Membuat kanal dan notifikasi penjaga. Hanya bagian tipis di atas Android. */
object NotifikasiPenjaga {
    const val ID_TETAP = 1001
    const val ID_SATU_MENIT = 1002
    const val ID_NONAKTIF = 1003

    private const val KANAL_TETAP = "penjaga_tetap"
    private const val KANAL_PERINGATAN = "penjaga_peringatan"

    fun siapkanKanal(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        nm.createNotificationChannel(
            NotificationChannel(KANAL_TETAP, TeksNotifikasi.KANAL_TETAP, NotificationManager.IMPORTANCE_LOW),
        )
        nm.createNotificationChannel(
            NotificationChannel(KANAL_PERINGATAN, TeksNotifikasi.KANAL_PERINGATAN, NotificationManager.IMPORTANCE_HIGH),
        )
    }

    fun tetap(context: Context): Notification =
        Notification
            .Builder(context, KANAL_TETAP)
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentTitle(TeksNotifikasi.TETAP_JUDUL)
            .setContentText(TeksNotifikasi.TETAP_ISI)
            .setOngoing(true)
            .setContentIntent(bukaAplikasi(context))
            .build()

    fun tampilkanSatuMenit(context: Context) =
        tampilkan(context, ID_SATU_MENIT, TeksNotifikasi.SATU_MENIT_JUDUL, TeksNotifikasi.SATU_MENIT_ISI)

    fun tampilkanNonaktif(context: Context) =
        tampilkan(context, ID_NONAKTIF, TeksNotifikasi.NONAKTIF_JUDUL, TeksNotifikasi.NONAKTIF_ISI)

    fun hapusNonaktif(context: Context) {
        context.getSystemService(NotificationManager::class.java)?.cancel(ID_NONAKTIF)
    }

    private fun tampilkan(
        context: Context,
        id: Int,
        judul: String,
        isi: String,
    ) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        siapkanKanal(context)
        val notifikasi =
            Notification
                .Builder(context, KANAL_PERINGATAN)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle(judul)
                .setContentText(isi)
                .setAutoCancel(true)
                .setContentIntent(bukaAplikasi(context))
                .build()
        // Tanpa izin notifikasi, sistem diam-diam membuang ini; pemblokiran tetap berjalan.
        nm.notify(id, notifikasi)
    }

    private fun bukaAplikasi(context: Context): PendingIntent =
        PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
}
