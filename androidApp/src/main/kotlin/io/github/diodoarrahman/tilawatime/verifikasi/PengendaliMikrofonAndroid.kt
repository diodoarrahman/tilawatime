package io.github.diodoarrahman.tilawatime.verifikasi

import android.Manifest
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.HasilIzinMikrofon
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PengendaliMikrofon
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Pengendali mikrofon untuk layar: dialog izin sistem, halaman pengaturan, dan layar tetap menyala.
 * HARUS dibuat di `onCreate` Activity (sebelum STARTED), karena pendaftaran peluncur izin tidak boleh terlambat.
 */
class PengendaliMikrofonAndroid(
    private val activity: ComponentActivity,
) : PengendaliMikrofon {
    private var menunggu: CancellableContinuation<HasilIzinMikrofon>? = null

    private val peluncur =
        activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { diizinkan ->
            val perluPenjelasan = activity.shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO)
            menunggu?.resume(hasilMintaIzin(diizinkan, perluPenjelasan))
            menunggu = null
        }

    override fun izinDiberikan(): Boolean = izinMikrofonDiberikan(activity)

    override suspend fun mintaIzin(): HasilIzinMikrofon =
        suspendCancellableCoroutine { lanjut ->
            menunggu = lanjut
            lanjut.invokeOnCancellation { menunggu = null }
            peluncur.launch(Manifest.permission.RECORD_AUDIO)
        }

    override fun bukaPengaturan() = activity.startActivity(intentPengaturanAplikasi(activity))

    override fun layarTetapMenyala(aktif: Boolean) {
        val bendera = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        activity.runOnUiThread {
            if (aktif) activity.window.addFlags(bendera) else activity.window.clearFlags(bendera)
        }
    }
}
