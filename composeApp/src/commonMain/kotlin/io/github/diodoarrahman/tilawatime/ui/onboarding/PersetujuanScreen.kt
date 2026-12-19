package io.github.diodoarrahman.tilawatime.ui.onboarding

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.diodoarrahman.tilawatime.ui.komponen.KartuKaca
import kotlinx.coroutines.launch

/**
 * Langkah terakhir: "Bantu perbaiki aplikasi?" dengan dua sakelar terpisah, keduanya MATI sampai dinyalakan
 * pengguna (BR-19). Hanya menyimpan pilihan; belum ada kode jaringan (L-04). "Selesai" menyimpan semuanya dan
 * menandai onboarding selesai (BR-15).
 */
@Composable
fun PersetujuanRoute(
    sumber: SumberOnboarding?,
    onSelesai: () -> Unit,
) {
    var analitik by remember { mutableStateOf(false) }
    var crash by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    KerangkaOnboarding(
        judul = TeksOnboarding.PERSETUJUAN_JUDUL,
        tombol = TeksOnboarding.SELESAI,
        onTombol = {
            scope.launch {
                sumber?.penyimpanan?.run {
                    setAnalitikSetuju(analitik)
                    setCrashSetuju(crash)
                    tandaiOnboardingSelesai()
                }
                onSelesai()
            }
        },
    ) {
        Text(TeksOnboarding.PERSETUJUAN_KETERANGAN, color = MaterialTheme.colorScheme.onSurfaceVariant)
        BarisPersetujuan(TeksOnboarding.ANALITIK, analitik) { analitik = it }
        BarisPersetujuan(TeksOnboarding.CRASH, crash) { crash = it }
    }
}

@Composable
private fun BarisPersetujuan(
    judul: String,
    nyala: Boolean,
    onUbah: (Boolean) -> Unit,
) {
    KartuKaca {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) { Text(judul, fontWeight = FontWeight.SemiBold, fontSize = 16.sp) }
            Switch(checked = nyala, onCheckedChange = onUbah)
        }
    }
}
