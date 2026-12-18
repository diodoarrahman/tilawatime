package io.github.diodoarrahman.tilawatime.ui.beranda

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.diodoarrahman.tilawatime.ui.komponen.LayarSementara
import io.github.diodoarrahman.tilawatime.ui.navigasi.RUANG_NAVBAR_DP

/** Beranda sementara (M2) + pintu ke layar pilih aplikasi (M6) sampai onboarding M7 menggantikannya. */
@Composable
fun BerandaScreen(onKelolaAplikasi: () -> Unit = {}) {
    Box {
        LayarSementara(judul = "Beranda")
        Column(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = (RUANG_NAVBAR_DP + 24).dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(onClick = onKelolaAplikasi) { Text("Aplikasi yang dikunci") }
        }
    }
}
