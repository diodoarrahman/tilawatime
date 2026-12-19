package io.github.diodoarrahman.tilawatime.ui.navigasi

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.github.diodoarrahman.tilawatime.ui.beranda.AksiBeranda
import io.github.diodoarrahman.tilawatime.ui.beranda.BerandaScreen
import io.github.diodoarrahman.tilawatime.ui.komponen.LayarSementara
import io.github.diodoarrahman.tilawatime.ui.mushaf.MushafScreen
import io.github.diodoarrahman.tilawatime.ui.mushaf.SumberBaca
import io.github.diodoarrahman.tilawatime.ui.pengaturan.LocalSumberPengaturan
import io.github.diodoarrahman.tilawatime.ui.pengaturan.PengaturanRoute
import io.github.diodoarrahman.tilawatime.ui.pilihapp.LocalPengendaliPenjaga
import io.github.diodoarrahman.tilawatime.ui.pilihapp.PilihAppRoute
import io.github.diodoarrahman.tilawatime.ui.progres.PengamatLencana
import io.github.diodoarrahman.tilawatime.ui.progres.ProgresScreen
import io.github.diodoarrahman.tilawatime.ui.tanpasuara.LocalSumberTanpaSuara
import io.github.diodoarrahman.tilawatime.ui.tanpasuara.TanpaSuaraRoute
import io.github.diodoarrahman.tilawatime.ui.tentang.TentangScreen

/**
 * Denah aplikasi: `NavHost` = lorong yang menampilkan layar sesuai alamat (rute),
 * `NavbarKaca` = tombol lift untuk berpindah antar tab.
 */
@Composable
fun TilawaNavHost(
    permintaanTab: PermintaanTab? = null,
    sumberBaca: SumberBaca? = null,
) {
    val nav = rememberNavController()
    val hazeState = rememberHazeState()
    val entri by nav.currentBackStackEntryAsState()
    val tabAktif =
        Tab.entries.firstOrNull { tab ->
            entri?.destination?.hierarchy?.any { it.hasRoute(tab.rute::class) } == true
        } ?: Tab.BERANDA

    // Permintaan dari luar layar (mis. tombol "Baca sekarang" di pencegat): pindah ke tab yang diminta.
    LaunchedEffect(permintaanTab) {
        permintaanTab?.let { nav.navigate(it.tab.rute) { launchSingleTop = true } }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = nav,
            startDestination = BerandaRute,
            // Isi layar inilah yang "dilihat buram" oleh navbar di atasnya.
            modifier = Modifier.fillMaxSize().hazeSource(hazeState),
        ) {
            composable<BerandaRute> {
                BerandaScreen(
                    AksiBeranda(
                        onLanjutTilawah = { nav.pindahTab(Tab.MUSHAF) },
                        onTanpaSuara = { nav.navigate(TanpaSuaraRute) },
                        onKelolaAplikasi = { nav.navigate(PilihAppRute) },
                        onBukaPengaturan = { nav.navigate(PengaturanRute) },
                    ),
                )
            }
            composable<MushafRute> { sumberBaca?.let { MushafScreen(it) } }
            composable<ProgresRute> { ProgresScreen() }
            composable<PilihAppRute> { PilihAppRoute(LocalPengendaliPenjaga.current) }
            // Kerangka M7: isi layar menyusul di PR masing-masing, rutenya sudah tersedia.
            navigation<OnboardingRute>(startDestination = OnboardingSambutanRute) {
                composable<OnboardingSambutanRute> { LayarSementara("Selamat datang") }
            }
            composable<PengaturanRute> {
                PengaturanRoute(
                    sumber = LocalSumberPengaturan.current,
                    onBukaAplikasi = { nav.navigate(PilihAppRute) },
                    onBukaTentang = { nav.navigate(TentangRute) },
                    // BR-18: setelah semua data dihapus aplikasi kembali ke onboarding, tanpa jalan kembali.
                    onSelesaiHapus = {
                        nav.navigate(OnboardingRute) { popUpTo(nav.graph.id) { inclusive = true } }
                    },
                )
            }
            composable<TentangRute> { TentangScreen(LocalSumberPengaturan.current?.versiAplikasi.orEmpty()) }
            composable<TanpaSuaraRute> { TanpaSuaraRoute(LocalSumberTanpaSuara.current) }
        }
        // Pemberitahuan "Lencana baru" (BR-23): di tingkat navigasi, di luar layar baca.
        PengamatLencana()
        NavbarKaca(
            tabAktif = tabAktif,
            hazeState = hazeState,
            onPilih = { tab -> nav.pindahTab(tab) },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

/** Pindah tab tanpa menumpuk riwayat: Back dari tab mana pun kembali ke Beranda, lalu keluar. */
private fun NavHostController.pindahTab(tab: Tab) {
    navigate(tab.rute) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        // Posisi gulir tiap tab diingat saat kembali ke tab itu.
        restoreState = true
    }
}
