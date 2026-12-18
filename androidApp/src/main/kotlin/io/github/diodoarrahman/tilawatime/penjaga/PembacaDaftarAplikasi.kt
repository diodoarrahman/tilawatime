package io.github.diodoarrahman.tilawatime.penjaga

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

/**
 * Mengambil aplikasi yang punya ikon peluncur lewat query intent MAIN/LAUNCHER (ADR-0003).
 * Hanya butuh elemen `<queries>` di manifest, TANPA izin `QUERY_ALL_PACKAGES` (SPEC L-05).
 */
class PembacaDaftarAplikasi(
    private val context: Context,
    private val pembacaTerlindungi: PembacaPaketTerlindungi = PembacaPaketTerlindungi(context),
) {
    /** Aplikasi yang boleh dipilih untuk diblokir: sudah disaring BR-09 dan diurutkan. */
    fun bacaYangBisaDipilih(): List<AplikasiPeluncur> =
        PenyaringAplikasi.yangBisaDipilih(
            semua = bacaSemuaBerikonPeluncur(),
            terlindungi = pembacaTerlindungi.baca(),
            paketSendiri = context.packageName,
        )

    private fun bacaSemuaBerikonPeluncur(): List<AplikasiPeluncur> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val hasil =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
        return hasil.map { AplikasiPeluncur(it.activityInfo.packageName, it.loadLabel(pm).toString()) }
    }
}
