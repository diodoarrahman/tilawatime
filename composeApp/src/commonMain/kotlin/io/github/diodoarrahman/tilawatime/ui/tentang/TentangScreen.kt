package io.github.diodoarrahman.tilawatime.ui.tentang

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.diodoarrahman.tilawatime.ui.komponen.KartuKaca
import io.github.diodoarrahman.tilawatime.ui.komponen.LatarBercak
import io.github.diodoarrahman.tilawatime.ui.navigasi.RUANG_NAVBAR_DP
import io.github.diodoarrahman.tilawatime.ui.res.Res

private const val BERKAS_NOTICE = "files/mushaf/NOTICE.txt"
private const val BERKAS_OFL_OUTFIT = "font/OFL.txt"

/** Layar Tentang (BR-20): sumber dan lisensi teks mushaf, font, pustaka, status tashih, dan tombol lapor. */
@Composable
fun TentangScreen(versiAplikasi: String) {
    val notice = bacaBerkas(BERKAS_NOTICE)
    val oflOutfit = bacaBerkas(BERKAS_OFL_OUTFIT)
    val uri = LocalUriHandler.current
    LatarBercak {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .padding(bottom = RUANG_NAVBAR_DP.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(TeksTentang.JUDUL, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            Text(TeksTentang.versi(versiAplikasi), color = MaterialTheme.colorScheme.onSurfaceVariant)
            KartuSumberTeks(onBukaTanzil = { uri.openUri(TeksTentang.TAUTAN_TANZIL) })
            tautanLapor()?.let { tautan ->
                OutlinedButton(onClick = { uri.openUri(tautan) }) { Text(TeksTentang.LAPOR) }
            }
            KartuBerkas(TeksTentang.PEMBERITAHUAN, notice)
            KartuBerkas(TeksTentang.LISENSI_FONT_OUTFIT, oflOutfit)
            KartuPustaka()
        }
    }
}

@Composable
private fun KartuSumberTeks(onBukaTanzil: () -> Unit) {
    KartuKaca {
        Text(TeksTentang.SUMBER_TEKS, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text(TeksTentang.STATUS_TASHIH, fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        Text(TeksTentang.TANDA_WAQAF, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Text(
            text = TeksTentang.TAUTAN_TANZIL,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.clickable(onClick = onBukaTanzil).padding(vertical = 8.dp),
        )
    }
}

/** Isi berkas bundel ditampilkan apa adanya (hak cipta dan lisensi tidak boleh diringkas atau diubah). */
@Composable
private fun KartuBerkas(
    judul: String,
    isi: String?,
) {
    KartuKaca {
        Text(judul, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text(
            text = isi ?: TeksTentang.MEMUAT,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun KartuPustaka() {
    KartuKaca {
        Text(TeksTentang.PUSTAKA, fontWeight = FontWeight.SemiBold)
        DAFTAR_PUSTAKA.forEach { pustaka ->
            Spacer(Modifier.height(8.dp))
            Text(pustaka.nama, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(
                "${pustaka.pemilik} · ${pustaka.lisensi} · ${pustaka.tautan}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Membaca berkas teks dari bundel; null selama memuat, teks pesan gagal bila berkas tidak ada. */
@Composable
private fun bacaBerkas(jalur: String): String? {
    var isi by remember(jalur) { mutableStateOf<String?>(null) }
    LaunchedEffect(jalur) {
        isi = runCatching { Res.readBytes(jalur).decodeToString() }.getOrElse { TeksTentang.GAGAL_MEMUAT }
    }
    return isi
}
