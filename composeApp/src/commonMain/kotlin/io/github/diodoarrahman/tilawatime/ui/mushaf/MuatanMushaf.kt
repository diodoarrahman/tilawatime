package io.github.diodoarrahman.tilawatime.ui.mushaf

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.BundelMushafRusak
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.DaftarIsi
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.DaftarUnit
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.Mushaf
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.PembacaBundelMushaf
import io.github.diodoarrahman.tilawatime.ui.res.Res
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.MissingResourceException

/** Mushaf yang sudah dibaca dari bundel, siap ditampilkan. */
class MuatanMushaf(
    val mushaf: Mushaf,
    val daftarUnit: DaftarUnit,
    val daftarIsi: DaftarIsi,
)

sealed interface StatusMuatan {
    data object Memuat : StatusMuatan

    data class Siap(
        val muatan: MuatanMushaf,
    ) : StatusMuatan

    data class Gagal(
        val pesan: String,
    ) : StatusMuatan
}

/** Disimpan selama proses hidup supaya pindah tab tidak membaca ulang 1,4 MB. */
private object CacheMuatan {
    var muatan: MuatanMushaf? = null
}

private const val BERKAS_MUSHAF = "files/mushaf/mushaf.json"
private const val BERKAS_DAFTAR = "files/mushaf/daftar.json"

private suspend fun bacaMuatan(): MuatanMushaf =
    withContext(Dispatchers.Default) {
        val mushaf = PembacaBundelMushaf.baca(Res.readBytes(BERKAS_MUSHAF).decodeToString())
        val daftarIsi = DaftarIsi.baca(Res.readBytes(BERKAS_DAFTAR).decodeToString())
        MuatanMushaf(mushaf, DaftarUnit(mushaf), daftarIsi)
    }

@Composable
fun rememberStatusMuatan(): StatusMuatan {
    var status by remember {
        mutableStateOf(CacheMuatan.muatan?.let { StatusMuatan.Siap(it) } ?: StatusMuatan.Memuat)
    }
    LaunchedEffect(Unit) {
        if (status is StatusMuatan.Memuat) {
            status =
                try {
                    val muatan = bacaMuatan().also { CacheMuatan.muatan = it }
                    StatusMuatan.Siap(muatan)
                } catch (e: BundelMushafRusak) {
                    StatusMuatan.Gagal("Data mushaf rusak: ${e.message}")
                } catch (e: MissingResourceException) {
                    StatusMuatan.Gagal("Data mushaf tidak ditemukan: ${e.message}")
                }
        }
    }
    return status
}
