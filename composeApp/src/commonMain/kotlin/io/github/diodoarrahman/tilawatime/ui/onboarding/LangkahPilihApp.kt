package io.github.diodoarrahman.tilawatime.ui.onboarding

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.diodoarrahman.tilawatime.ui.pilihapp.LocalPengendaliPenjaga
import io.github.diodoarrahman.tilawatime.ui.pilihapp.PilihAppRoute

/** Langkah 3: layar pilih aplikasi dari M6 dipakai ulang, dengan tombol "Lanjut" di bawahnya. */
@Composable
fun LangkahPilihApp(onLanjut: () -> Unit) {
    Column {
        Box(modifier = Modifier.weight(1f)) { PilihAppRoute(LocalPengendaliPenjaga.current) }
        Button(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
            onClick = onLanjut,
        ) { Text(TeksOnboarding.LANJUT) }
    }
}
