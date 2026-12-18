package io.github.diodoarrahman.tilawatime.ui.mushaf

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.diodoarrahman.tilawatime.ui.theme.TilawaColors

private const val SUDUT_KARTU_KHATAM_DP = 28

/**
 * Teks layar apresiasi khatam (BR-22). USULAN: menunggu persetujuan Diodo (teks ke pengguna = keputusan produk).
 */
object TeksKhatam {
    const val JUDUL = "Alhamdulillah, khatam!"
    const val ISI = "Kamu sudah menyelesaikan seluruh mushaf. Bacaan berikutnya dimulai lagi dari awal."
    const val TOMBOL = "Lanjut"
}

/** Layar apresiasi saat unit terakhir mushaf selesai dibaca. Setelah ditutup, penanda kembali ke unit pertama. */
@Composable
fun LayarKhatam(onTutup: () -> Unit) {
    Dialog(onDismissRequest = onTutup) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(TilawaColors.Forest, RoundedCornerShape(SUDUT_KARTU_KHATAM_DP.dp))
                    .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                TeksKhatam.JUDUL,
                style = MaterialTheme.typography.headlineSmall,
                color = TilawaColors.Lemon,
                textAlign = TextAlign.Center,
            )
            Text(
                TeksKhatam.ISI,
                style = MaterialTheme.typography.bodyLarge,
                color = TilawaColors.Leaf,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onTutup,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = TilawaColors.Lemon,
                        contentColor = TilawaColors.ForestDeep,
                    ),
            ) { Text(TeksKhatam.TOMBOL) }
        }
    }
}
