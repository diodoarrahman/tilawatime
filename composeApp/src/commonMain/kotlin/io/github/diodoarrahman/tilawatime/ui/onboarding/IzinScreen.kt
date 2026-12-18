package io.github.diodoarrahman.tilawatime.ui.onboarding

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.diodoarrahman.tilawatime.ui.komponen.KartuKaca

private val DAFTAR_IZIN =
    listOf(
        Triple(JenisIzin.AKSES_PENGGUNAAN, TeksOnboarding.IZIN_AKSES, TeksOnboarding.IZIN_AKSES_KET),
        Triple(JenisIzin.TAMPIL_DI_ATAS, TeksOnboarding.IZIN_DI_ATAS, TeksOnboarding.IZIN_DI_ATAS_KET),
        Triple(JenisIzin.NOTIFIKASI, TeksOnboarding.IZIN_NOTIFIKASI, TeksOnboarding.IZIN_NOTIFIKASI_KET),
    )

/**
 * Langkah 2: tiga izin penjaga dan panduan penghemat baterai. Status dibaca ulang tiap pengguna kembali dari
 * pengaturan HP. "Lanjut" aktif bila izin inti (akses penggunaan dan tampil di atas) sudah aktif; notifikasi
 * disarankan tetapi tidak menahan, karena tanpanya pemblokiran tetap jalan (BR-14).
 */
@Composable
fun IzinRoute(
    pengendali: PengendaliIzin?,
    onLanjut: () -> Unit,
) {
    var status by remember { mutableStateOf(pengendali?.status() ?: StatusIzin(false, false, false)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { pengendali?.status()?.let { status = it } }
    IzinContent(status, pengendali?.merek.orEmpty(), pengendali, onLanjut)
}

@Composable
private fun IzinContent(
    status: StatusIzin,
    merek: String,
    pengendali: PengendaliIzin?,
    onLanjut: () -> Unit,
) {
    KerangkaOnboarding(
        judul = TeksOnboarding.IZIN_JUDUL,
        tombol = if (status.semua) TeksOnboarding.LANJUT_IZIN_INTI else TeksOnboarding.LANJUT_IZIN,
        tombolAktif = status.inti,
        onTombol = onLanjut,
    ) {
        Text(TeksOnboarding.IZIN_KETERANGAN, color = MaterialTheme.colorScheme.onSurfaceVariant)
        DAFTAR_IZIN.forEach { (izin, judul, keterangan) ->
            KartuIzin(judul, keterangan, status.aktif(izin)) { pengendali?.bukaPengaturan(izin) }
        }
        KartuKaca {
            Text(TeksOnboarding.BATERAI_JUDUL, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(
                TeksOnboarding.BATERAI_KETERANGAN,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Text(TeksOnboarding.tipBaterai(merek), fontSize = 13.sp)
            OutlinedButton(
                modifier = Modifier.padding(top = 8.dp),
                onClick = { pengendali?.bukaPengaturanBaterai() },
            ) { Text(TeksOnboarding.BATERAI_BUKA) }
        }
    }
}

@Composable
private fun KartuIzin(
    judul: String,
    keterangan: String,
    aktif: Boolean,
    onAktifkan: () -> Unit,
) {
    KartuKaca {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(judul, fontWeight = FontWeight.SemiBold)
                Text(keterangan, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (aktif) {
                Text(TeksOnboarding.AKTIF, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
            } else {
                OutlinedButton(onClick = onAktifkan) { Text(TeksOnboarding.AKTIFKAN) }
            }
        }
    }
}
