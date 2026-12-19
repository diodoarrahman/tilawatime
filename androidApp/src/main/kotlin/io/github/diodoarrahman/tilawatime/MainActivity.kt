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
import io.github.diodoarrahman.tilawatime.ui.beranda.LocalSumberBeranda
import io.github.diodoarrahman.tilawatime.ui.mushaf.SumberBaca
import io.github.diodoarrahman.tilawatime.ui.navigasi.PermintaanTab
import io.github.diodoarrahman.tilawatime.ui.navigasi.Tab
import io.github.diodoarrahman.tilawatime.ui.onboarding.LocalPengendaliIzin
import io.github.diodoarrahman.tilawatime.ui.onboarding.LocalSumberOnboarding
import io.github.diodoarrahman.tilawatime.ui.pengaturan.LocalSumberPengaturan
import io.github.diodoarrahman.tilawatime.ui.pilihapp.LocalPengendaliPenjaga
import io.github.diodoarrahman.tilawatime.ui.progres.LocalSumberProgres
import io.github.diodoarrahman.tilawatime.ui.tanpasuara.LocalSumberTanpaSuara
import io.github.diodoarrahman.tilawatime.verifikasi.PengendaliMikrofonAndroid

class MainActivity : ComponentActivity() {
    private var permintaanTab by mutableStateOf<PermintaanTab?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val tilawa = application as TilawaApplication
        val pengendali = PengendaliPenjagaAndroid(tilawa)
        // Layar mushaf memakai saldo yang SAMA dengan penjaga (buku kas Room), bukan tiruan di memori.
        val mikrofon = PengendaliMikrofonAndroid(this)
        val sumberBaca =
            SumberBaca(tilawa.sumberPenanda, tilawa.pencatatSaldo, tilawa.jam, tilawa.pemeriksa, mikrofon)
        permintaanTab = bacaPermintaan(intent)
        setContent {
            CompositionLocalProvider(
                LocalPengendaliPenjaga provides pengendali,
                LocalSumberPengaturan provides buatSumberPengaturan(tilawa),
                LocalSumberProgres provides buatSumberProgres(tilawa),
                LocalSumberTanpaSuara provides buatSumberTanpaSuara(tilawa),
                LocalSumberBeranda provides buatSumberBeranda(tilawa),
                LocalSumberOnboarding provides buatSumberOnboarding(tilawa),
                LocalPengendaliIzin provides buatPengendaliIzin(tilawa),
            ) {
                App(permintaanTab, sumberBaca)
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
