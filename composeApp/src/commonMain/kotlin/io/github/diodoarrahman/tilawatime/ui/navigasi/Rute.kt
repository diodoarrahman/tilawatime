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
