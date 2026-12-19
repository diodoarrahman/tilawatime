package io.github.diodoarrahman.tilawatime.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.diodoarrahman.tilawatime.ui.komponen.LatarBercak

/** Kerangka satu langkah onboarding: judul, isi yang bisa digulir, dan tombol utama di bawah (tanpa navbar). */
@Composable
fun KerangkaOnboarding(
    judul: String,
    tombol: String,
    tombolAktif: Boolean = true,
    onTombol: () -> Unit,
    isi: @Composable ColumnScope.() -> Unit,
) {
    LatarBercak {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(judul, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = isi,
            )
            Button(modifier = Modifier.fillMaxWidth(), enabled = tombolAktif, onClick = onTombol) { Text(tombol) }
        }
    }
}
