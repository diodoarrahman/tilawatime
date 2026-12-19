package io.github.diodoarrahman.tilawatime.ui.navigasi

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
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
import io.github.diodoarrahman.tilawatime.ui.komponen.LatarBercak
import io.github.diodoarrahman.tilawatime.ui.mushaf.MushafScreen
import io.github.diodoarrahman.tilawatime.ui.mushaf.SumberBaca
import io.github.diodoarrahman.tilawatime.ui.onboarding.IzinRoute
import io.github.diodoarrahman.tilawatime.ui.onboarding.LangkahPilihApp
import io.github.diodoarrahman.tilawatime.ui.onboarding.LocalPengendaliIzin
import io.github.diodoarrahman.tilawatime.ui.onboarding.LocalSumberOnboarding
import io.github.diodoarrahman.tilawatime.ui.onboarding.PersetujuanRoute
import io.github.diodoarrahman.tilawatime.ui.onboarding.SambutanScreen
import io.github.diodoarrahman.tilawatime.ui.onboarding.UjiBacaScreen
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
    // Aplikasi mulai di onboarding selama belum selesai (BR-15); tanpa sumber (pratinjau) langsung ke Beranda.
    val sumber = LocalSumberOnboarding.current
    var onboardingSelesai by remember(sumber) { mutableStateOf<Boolean?>(if (sumber == null) true else null) }
    LaunchedEffect(sumber) { sumber?.let { onboardingSelesai = it.penyimpanan.muat().onboardingSelesai } }
    val selesai = onboardingSelesai
    if (selesai == null) {
        LatarBercak {}
    } else {
        NavHostUtama(permintaanTab, sumberBaca, if (selesai) BerandaRute else OnboardingRute)
    }
}

@Composable
private fun NavHostUtama(
    permintaanTab: PermintaanTab?,
    sumberBaca: SumberBaca?,
    awal: Any,
) {
    val nav = rememberNavController()
    val hazeState = rememberHazeState()
    val sumberDenganTanpaSuara = rememberSumberDenganTanpaSuara(sumberBaca, nav)
    val entri by nav.currentBackStackEntryAsState()
    val tabAktif =
        Tab.entries.firstOrNull { tab ->
            entri?.destination?.hierarchy?.any { it.hasRoute(tab.rute::class) } == true
        } ?: Tab.BERANDA

    val dalamOnboarding = entri?.destination?.hierarchy?.any { it.hasRoute(OnboardingRute::class) } == true

    // Permintaan dari luar layar (mis. tombol "Baca sekarang" di pencegat): pindah ke tab yang diminta.
    LaunchedEffect(permintaanTab) {
        permintaanTab?.let { nav.navigate(it.tab.rute) { launchSingleTop = true } }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = nav,
            startDestination = awal,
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
            composable<MushafRute> { sumberDenganTanpaSuara?.let { MushafScreen(it) } }
            composable<ProgresRute> { ProgresScreen() }
            composable<PilihAppRute> { PilihAppRoute(LocalPengendaliPenjaga.current) }
            grafOnboarding(nav, sumberDenganTanpaSuara)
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
        if (!dalamOnboarding) {
            NavbarKaca(
                tabAktif = tabAktif,
                hazeState = hazeState,
                onPilih = { tab -> nav.pindahTab(tab) },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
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

/** Lima langkah onboarding sebagai satu graf bersarang; Back di langkah pertama keluar aplikasi. */
private fun NavGraphBuilder.grafOnboarding(
    nav: NavHostController,
    sumberBaca: SumberBaca?,
) {
    navigation<OnboardingRute>(startDestination = OnboardingSambutanRute) {
        composable<OnboardingSambutanRute> { SambutanScreen { nav.navigate(OnboardingIzinRute) } }
        composable<OnboardingIzinRute> {
            IzinRoute(LocalPengendaliIzin.current) { nav.navigate(OnboardingAppRute) }
        }
        composable<OnboardingAppRute> { LangkahPilihApp(onLanjut = { nav.navigate(OnboardingUjiRute) }) }
        composable<OnboardingUjiRute> {
            UjiBacaScreen(sumberBaca = sumberBaca, onLanjut = { nav.navigate(OnboardingPersetujuanRute) })
        }
        composable<OnboardingPersetujuanRute> {
            val izin = LocalPengendaliIzin.current
            PersetujuanRoute(LocalSumberOnboarding.current) {
                // Penjaga baru menyala setelah izin lengkap, aplikasi terpilih, dan onboarding selesai.
                izin?.mulaiPenjaga()
                nav.navigate(BerandaRute) { popUpTo<OnboardingRute> { inclusive = true } }
            }
        }
    }
}

/** Kartu membaca M5 menawarkan mode tanpa suara bila HP tidak didukung atau izin mikrofon ditolak (BR-10). */
@Composable
private fun rememberSumberDenganTanpaSuara(
    sumberBaca: SumberBaca?,
    nav: NavHostController,
): SumberBaca? =
    remember(sumberBaca) {
        sumberBaca?.let {
            SumberBaca(it.penanda, it.pencatat, it.jam, it.pemeriksa, it.mikrofon) { nav.navigate(TanpaSuaraRute) }
        }
    }
