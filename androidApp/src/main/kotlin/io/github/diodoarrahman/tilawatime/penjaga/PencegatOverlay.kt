package io.github.diodoarrahman.tilawatime.penjaga

import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.view.WindowManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import io.github.diodoarrahman.tilawatime.MainActivity
import io.github.diodoarrahman.tilawatime.ui.pencegat.PencegatScreen
import io.github.diodoarrahman.tilawatime.ui.theme.TilawaTheme
import kotlin.time.Duration

/**
 * Layar pencegat sebagai jendela overlay (ADR-0015): `WindowManager` menempelkan tampilan Compose di atas
 * aplikasi apa pun. Dipilih daripada Activity karena sejak Android 10 layanan latar tidak boleh membuka
 * Activity sembarangan, sedangkan jendela overlay (izin "tampil di atas aplikasi lain") boleh.
 *
 * Harus dipanggil dari thread utama.
 */
class PencegatOverlay(
    private val context: Context,
    private val saatJedaSelesai: (paket: String) -> Unit,
) {
    private val windowManager = context.getSystemService(WindowManager::class.java)
    private var tampilan: ComposeView? = null
    private var pemilik: PemilikSiklusOverlay? = null
    private var lamaHitungMundur by mutableStateOf<Duration?>(null)
    private var namaAplikasi by mutableStateOf("")
    private var paketSaatIni: String? = null

    val sedangTampil: Boolean get() = tampilan != null

    fun tampilkan(
        paket: String,
        nama: String,
    ) {
        paketSaatIni = paket
        namaAplikasi = nama
        lamaHitungMundur = null
        if (tampilan != null) return
        val pemilikBaru = PemilikSiklusOverlay().also { pemilik = it }
        val view =
            ComposeView(context).apply {
                setViewTreeLifecycleOwner(pemilikBaru)
                setViewTreeSavedStateRegistryOwner(pemilikBaru)
                setContent {
                    TilawaTheme {
                        PencegatScreen(
                            namaAplikasi = namaAplikasi,
                            lamaHitungMundur = lamaHitungMundur,
                            onBacaSekarang = ::bacaSekarang,
                            onJedaSelesai = ::jedaSelesai,
                        )
                    }
                }
            }
        windowManager.addView(view, parameterJendela())
        tampilan = view
    }

    /** Mengisi lama hitung mundur setelah dimuat dari `JedaDarurat` (BR-08). */
    fun isiHitungMundur(lama: Duration) {
        lamaHitungMundur = lama
    }

    fun sembunyikan() {
        tampilan?.let { windowManager.removeView(it) }
        tampilan = null
        pemilik?.hancurkan()
        pemilik = null
        paketSaatIni = null
    }

    private fun bacaSekarang() {
        // Buka tab Mushaf dulu selagi overlay masih terlihat (syarat Android untuk membuka Activity), baru lepas.
        context.startActivity(
            Intent(context, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_TAB, MainActivity.TAB_MUSHAF)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        )
        sembunyikan()
    }

    private fun jedaSelesai() {
        val paket = paketSaatIni ?: return
        saatJedaSelesai(paket)
        sembunyikan()
    }

    private fun parameterJendela() =
        WindowManager
            .LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                // Tidak mencuri fokus papan ketik; tetap menangkap sentuhan agar aplikasi di bawahnya terkunci.
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.OPAQUE,
            )
}

/** Compose butuh "pemilik siklus hidup" untuk jendela yang bukan Activity; ini yang paling sederhana. */
private class PemilikSiklusOverlay :
    LifecycleOwner,
    SavedStateRegistryOwner {
    private val registri = LifecycleRegistry(this)
    private val kontrolSimpanan = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = registri
    override val savedStateRegistry: SavedStateRegistry get() = kontrolSimpanan.savedStateRegistry

    init {
        kontrolSimpanan.performAttach()
        kontrolSimpanan.performRestore(null)
        registri.currentState = Lifecycle.State.RESUMED
    }

    fun hancurkan() {
        registri.currentState = Lifecycle.State.DESTROYED
    }
}
