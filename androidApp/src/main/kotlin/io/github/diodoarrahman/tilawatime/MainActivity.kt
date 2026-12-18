package io.github.diodoarrahman.tilawatime

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.diodoarrahman.tilawatime.penjaga.PengendaliPenjagaAndroid
import io.github.diodoarrahman.tilawatime.ui.App
import io.github.diodoarrahman.tilawatime.ui.navigasi.PermintaanTab
import io.github.diodoarrahman.tilawatime.ui.navigasi.Tab
import io.github.diodoarrahman.tilawatime.ui.pilihapp.LocalPengendaliPenjaga

class MainActivity : ComponentActivity() {
    private var permintaanTab by mutableStateOf<PermintaanTab?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val pengendali = PengendaliPenjagaAndroid(application as TilawaApplication)
        permintaanTab = bacaPermintaan(intent)
        setContent {
            CompositionLocalProvider(LocalPengendaliPenjaga provides pengendali) {
                App(permintaanTab)
            }
        }
    }

    // Activity sudah terbuka lalu pencegat menekan "Baca sekarang": maksud baru datang lewat sini.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        permintaanTab = bacaPermintaan(intent)
    }

    private fun bacaPermintaan(intent: Intent?): PermintaanTab? =
        if (intent?.getStringExtra(EXTRA_TAB) == TAB_MUSHAF) PermintaanTab(Tab.MUSHAF) else null

    companion object {
        const val EXTRA_TAB = "tilawatime.tab"
        const val TAB_MUSHAF = "mushaf"
    }
}
