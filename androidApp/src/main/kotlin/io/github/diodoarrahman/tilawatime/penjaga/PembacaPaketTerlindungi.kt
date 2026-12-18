package io.github.diodoarrahman.tilawatime.penjaga

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.provider.Telephony
import android.telecom.TelecomManager

/**
 * Mencari paket yang tidak boleh diblokir (BR-09: telepon, SMS, Pengaturan, peluncur) dari peran bawaan HP,
 * bukan dari daftar nama yang diketik tangan:
 * nama paket telepon/SMS/Pengaturan berbeda di tiap merek (Samsung, Xiaomi, dst.).
 *
 * Analogi: bukan menghafal nama tiap petugas, tapi bertanya ke HP "siapa yang sekarang bertugas
 * sebagai aplikasi telepon, SMS, dan pengaturan?".
 */
class PembacaPaketTerlindungi(
    private val context: Context,
) {
    fun baca(): Set<String> =
        buildSet {
            context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage?.let(::add)
            Telephony.Sms.getDefaultSmsPackage(context)?.let(::add)
            addAll(paketPenanganPengaturan())
            paketPeluncurBawaan()?.let(::add)
        }

    // Peluncur (layar utama) bawaan: bila terkunci, tombol Home pun tertutup pencegat (BR-09, F-005).
    private fun paketPeluncurBawaan(): String? {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val hasil =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.resolveActivity(intent, 0)
            }
        return hasil?.activityInfo?.packageName
    }

    // Pengaturan: semua aplikasi yang menjawab intent "buka Pengaturan". Butuh elemen <queries> di manifest.
    private fun paketPenanganPengaturan(): List<String> {
        val intent = Intent(Settings.ACTION_SETTINGS)
        val hasil =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.queryIntentActivities(intent, 0)
            }
        return hasil.map { it.activityInfo.packageName }
    }
}
