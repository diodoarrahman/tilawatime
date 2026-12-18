package io.github.diodoarrahman.tilawatime.ui.navigasi

import io.github.diodoarrahman.tilawatime.ui.res.Res
import io.github.diodoarrahman.tilawatime.ui.res.ic_beranda
import io.github.diodoarrahman.tilawatime.ui.res.ic_mushaf
import io.github.diodoarrahman.tilawatime.ui.res.ic_progres
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.DrawableResource

/**
 * Rute bertipe: alamat layar berupa objek Kotlin, bukan teks, jadi salah ketik ketahuan saat
 * kompilasi (bukan saat aplikasi berjalan).
 */
@Serializable
data object BerandaRute

@Serializable
data object MushafRute

@Serializable
data object ProgresRute

/** Layar pilih aplikasi yang dikunci (M6). Bukan tab: dibuka dari Beranda. */
@Serializable
data object PilihAppRute

/** Alur onboarding (M7): graf bersarang, langkah-langkahnya ada di dalamnya. Bukan tab. */
@Serializable
data object OnboardingRute

/** Langkah 1 di dalam graf [OnboardingRute]: sambutan. */
@Serializable
data object OnboardingSambutanRute

/** Langkah 2: tiga izin penjaga dan panduan penghemat baterai. */
@Serializable
data object OnboardingIzinRute

/** Langkah 3: pilih aplikasi yang dikunci (layar M6 dipakai ulang). */
@Serializable
data object OnboardingAppRute

/** Langkah 4: uji baca bagian pertama (BR-15), boleh dilewati. */
@Serializable
data object OnboardingUjiRute

/** Langkah 5: persetujuan analitik dan laporan crash, keduanya mati (BR-19). */
@Serializable
data object OnboardingPersetujuanRute

/** Layar Pengaturan (M7). Bukan tab: dibuka dari ikon di pojok Beranda. */
@Serializable
data object PengaturanRute

/** Layar Tentang (M7): sumber teks, lisensi, status tashih. Dibuka dari Pengaturan. */
@Serializable
data object TentangRute

/** Layar mode tanpa suara / dzikir (M7). Dibuka dari kartu di Beranda. */
@Serializable
data object TanpaSuaraRute

/**
 * Permintaan pindah tab dari luar Compose. Dibungkus kelas supaya permintaan yang sama dua kali
 * (mis. tekan "Baca sekarang" lagi) tetap dianggap permintaan baru.
 */
class PermintaanTab(
    val tab: Tab,
)

/** Tiga tab navbar: alamat, label, dan ikonnya. */
enum class Tab(
    val rute: Any,
    val label: String,
    val ikon: DrawableResource,
) {
    BERANDA(BerandaRute, "Beranda", Res.drawable.ic_beranda),
    MUSHAF(MushafRute, "Mushaf", Res.drawable.ic_mushaf),
    PROGRES(ProgresRute, "Progres", Res.drawable.ic_progres),
}
