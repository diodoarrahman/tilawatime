package io.github.diodoarrahman.tilawatime.penjaga

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings

/**
 * Tiga izin yang dibutuhkan penjaga. Semuanya dinyalakan pengguna di layar pengaturan sistem:
 * 1. Usage Access: tahu aplikasi apa yang terbuka (ADR-0003).
 * 2. Tampil di atas aplikasi lain: menutup aplikasi yang diblokir dengan layar pencegat.
 * 3. Notifikasi (Android 13+): peringatan 1 menit dan "Perlindungan nonaktif" (BR-07, BR-14).
 */
class IzinPenjaga(
    private val context: Context,
) {
    private val usage = IzinUsageAccess(context)

    fun usageDiberikan(): Boolean = usage.diberikan()

    fun overlayDiberikan(): Boolean = Settings.canDrawOverlays(context)

    fun notifikasiDiberikan(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    /** Izin yang wajib agar pemblokiran bekerja (notifikasi tidak termasuk; tanpanya pemblokiran tetap jalan). */
    fun intiLengkap(): Boolean = usageDiberikan() && overlayDiberikan()

    fun lengkap(): Boolean = intiLengkap() && notifikasiDiberikan()

    /** Layar pengaturan untuk izin pertama yang masih kurang, atau null bila lengkap. */
    fun intentBerikutnya(): Intent? =
        when {
            !usageDiberikan() -> usage.intentPengaturan()
            !overlayDiberikan() -> intentBaru(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, withPackage = true)
            !notifikasiDiberikan() -> intentBaru(Settings.ACTION_APP_NOTIFICATION_SETTINGS, withPackage = false)
            else -> null
        }

    private fun intentBaru(
        aksi: String,
        withPackage: Boolean,
    ): Intent =
        Intent(aksi)
            .apply {
                if (withPackage) {
                    data = Uri.parse("package:${context.packageName}")
                } else {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                }
            }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
