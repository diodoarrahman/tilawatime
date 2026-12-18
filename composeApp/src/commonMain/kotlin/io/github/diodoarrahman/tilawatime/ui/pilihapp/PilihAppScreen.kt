package io.github.diodoarrahman.tilawatime.ui.pilihapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.diodoarrahman.tilawatime.ui.komponen.LatarBercak
import io.github.diodoarrahman.tilawatime.ui.navigasi.RUANG_NAVBAR_DP
import kotlinx.coroutines.launch

/** Layar pilih aplikasi yang diblokir (F). Mengambil data dari [LocalPengendaliPenjaga]. */
@Composable
fun PilihAppRoute(pengendali: PengendaliPenjaga?) {
    var daftar by remember { mutableStateOf<List<PilihanApp>?>(null) }
    var izinLengkap by remember { mutableStateOf(pengendali?.izinLengkap() ?: false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(pengendali) { daftar = pengendali?.muatDaftar() ?: emptyList() }
    // Pengguna kembali dari layar pengaturan sistem: cek ulang izin.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { izinLengkap = pengendali?.izinLengkap() ?: false }

    PilihAppContent(
        daftar = daftar,
        izinLengkap = izinLengkap,
        onBukaIzin = { pengendali?.bukaPengaturanIzin() },
        onUbah = { app, dipilih ->
            daftar = daftar?.map { if (it.paket == app.paket) it.copy(terpilih = dipilih) else it }
            scope.launch { pengendali?.ubahPilihan(app.paket, app.label, dipilih) }
        },
    )
}

@Composable
fun PilihAppContent(
    daftar: List<PilihanApp>?,
    izinLengkap: Boolean,
    onBukaIzin: () -> Unit,
    onUbah: (PilihanApp, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    LatarBercak(modifier = modifier) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 24.dp)
                    // Sisakan ruang di bawah supaya daftar tidak tertutup navbar yang melayang.
                    .padding(bottom = RUANG_NAVBAR_DP.dp),
        ) {
            Text(TeksPilihApp.JUDUL, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(TeksPilihApp.KETERANGAN, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
            if (!izinLengkap) {
                Spacer(Modifier.height(12.dp))
                Text(TeksPilihApp.BUTUH_IZIN, fontSize = 14.sp)
                Button(onClick = onBukaIzin) { Text(TeksPilihApp.BERI_IZIN) }
            }
            Spacer(Modifier.height(12.dp))
            if (daftar == null) {
                Text(TeksPilihApp.MEMUAT)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(daftar, key = { it.paket }) { app -> BarisApp(app, onUbah) }
                }
            }
        }
    }
}

@Composable
private fun BarisApp(
    app: PilihanApp,
    onUbah: (PilihanApp, Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(app.label, modifier = Modifier.weight(1f), fontSize = 16.sp)
        Switch(checked = app.terpilih, onCheckedChange = { onUbah(app, it) })
    }
}
