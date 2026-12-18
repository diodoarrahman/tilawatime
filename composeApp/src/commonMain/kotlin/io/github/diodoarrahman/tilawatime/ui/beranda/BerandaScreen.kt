package io.github.diodoarrahman.tilawatime.ui.beranda

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.diodoarrahman.tilawatime.ui.komponen.LayarSementara
import io.github.diodoarrahman.tilawatime.ui.navigasi.RUANG_NAVBAR_DP
import io.github.diodoarrahman.tilawatime.ui.res.Res
import io.github.diodoarrahman.tilawatime.ui.res.ic_pengaturan
import org.jetbrains.compose.resources.painterResource

/**
 * Beranda sementara (M2) + pintu ke layar pilih aplikasi (M6) dan Pengaturan (M7).
 * Isi sungguhan menyusul di PR Beranda M7; ikon Pengaturan di pojok kanan atas sudah final.
 */
@Composable
fun BerandaScreen(
    onKelolaAplikasi: () -> Unit = {},
    onBukaPengaturan: () -> Unit = {},
) {
    Box {
        LayarSementara(judul = "Beranda")
        IconButton(
            onClick = onBukaPengaturan,
            modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(end = 8.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_pengaturan),
                contentDescription = "Pengaturan",
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
        Column(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = (RUANG_NAVBAR_DP + 24).dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(onClick = onKelolaAplikasi) { Text("Aplikasi yang dikunci") }
        }
    }
}
