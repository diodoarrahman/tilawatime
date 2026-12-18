package io.github.diodoarrahman.tilawatime.penjaga

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings

/**
 * Status izin Usage Access (`PACKAGE_USAGE_STATS`) dan jalan ke layar pengaturan sistemnya.
 * Izin ini TIDAK bisa diminta lewat dialog biasa: pengguna harus menyalakannya sendiri di Pengaturan.
 */
class IzinUsageAccess(
    private val context: Context,
) {
    fun diberikan(): Boolean {
        val ops = context.getSystemService(AppOpsManager::class.java) ?: return false
        val mode =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ops.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
            } else {
                @Suppress("DEPRECATION")
                ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
            }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    /** Membuka layar "Akses data penggunaan"; sebagian merek langsung menyorot TilawaTime. */
    fun intentPengaturan(): Intent =
        Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            .setData(Uri.parse("package:${context.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
