package io.github.diodoarrahman.tilawatime.ui.onboarding

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.diodoarrahman.tilawatime.ui.komponen.LatarBercak
import io.github.diodoarrahman.tilawatime.ui.mushaf.MushafScreen
import io.github.diodoarrahman.tilawatime.ui.mushaf.SumberBaca
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first

/**
 * Langkah 4: uji baca bagian pertama (BR-15). Layar baca mushaf M5 dipakai apa adanya: saat bagian itu selesai
 * dan penanda maju, saldo 1 bagian sudah tercatat lewat `PencatatSaldo` (kontrak ADR-0012), lalu onboarding lanjut.
 * "Lewati, baca nanti" = saldo awal 0 dan aplikasi yang dikunci langsung terkunci. Tanpa [sumberBaca] (pratinjau)
 * hanya tombol lewati yang tampil.
 */
@Composable
fun UjiBacaScreen(
    sumberBaca: SumberBaca?,
    onLanjut: () -> Unit,
) {
    if (sumberBaca == null) {
        KerangkaOnboarding(judul = TeksOnboarding.UJI_JUDUL, tombol = TeksOnboarding.UJI_LEWATI, onTombol = onLanjut) {
            Text(TeksOnboarding.UJI_KETERANGAN, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    // Penanda yang bergeser dari nilai awal berarti satu bagian baru saja selesai dibaca dan tercatat.
    LaunchedEffect(sumberBaca) {
        sumberBaca.penanda.penandaTilawah
            .drop(1)
            .first()
        onLanjut()
    }
    LatarBercak {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = TeksOnboarding.UJI_JUDUL,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onLanjut) { Text(TeksOnboarding.UJI_LEWATI) }
            }
            Box(modifier = Modifier.weight(1f)) { MushafScreen(sumberBaca) }
        }
    }
}
