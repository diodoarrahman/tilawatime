package io.github.diodoarrahman.tilawatime.ui.onboarding

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import io.github.diodoarrahman.tilawatime.ui.komponen.KartuKaca

/** Langkah 1: sambutan dan tiga poin. */
@Composable
fun SambutanScreen(onMulai: () -> Unit) {
    KerangkaOnboarding(judul = TeksOnboarding.SAMBUTAN_JUDUL, tombol = TeksOnboarding.MULAI, onTombol = onMulai) {
        listOf(TeksOnboarding.SAMBUTAN_1, TeksOnboarding.SAMBUTAN_2, TeksOnboarding.SAMBUTAN_3).forEach { poin ->
            KartuKaca { Text(poin, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground) }
        }
    }
}
