package io.github.diodoarrahman.tilawatime.ui.komponen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.diodoarrahman.tilawatime.ui.navigasi.RUANG_NAVBAR_DP

/** Layar kosong untuk M2: latar bercak + judul. Diganti layar sungguhan di milestone berikutnya. */
@Composable
fun LayarSementara(
    judul: String,
    modifier: Modifier = Modifier,
) {
    LatarBercak(modifier = modifier) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    // Sisakan ruang di bawah supaya isi tidak tertutup navbar yang melayang.
                    .padding(bottom = RUANG_NAVBAR_DP.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = judul,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}
