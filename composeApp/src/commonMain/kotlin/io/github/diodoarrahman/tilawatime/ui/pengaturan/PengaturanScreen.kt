package io.github.diodoarrahman.tilawatime.ui.pengaturan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import io.github.diodoarrahman.tilawatime.shared.data.pengaturan.PengaturanPengguna
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.MENIT_PER_UNIT_MAKS
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.MENIT_PER_UNIT_MIN
import io.github.diodoarrahman.tilawatime.ui.komponen.KartuKaca
import io.github.diodoarrahman.tilawatime.ui.komponen.LatarBercak
import io.github.diodoarrahman.tilawatime.ui.navigasi.RUANG_NAVBAR_DP
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

/** Layar Pengaturan: mengambil data dari [SumberPengaturan] dan meneruskan perubahan ke penyimpanan. */
@Composable
fun PengaturanRoute(
    sumber: SumberPengaturan?,
    onBukaAplikasi: () -> Unit,
    onBukaTentang: () -> Unit,
    onSelesaiHapus: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val pengaturan by (sumber?.penyimpanan?.amati()).aturSebagaiState(PengaturanPengguna())
    val jumlah by (sumber?.jumlahDikunci).aturSebagaiState(0)
    val penyimpanan = sumber?.penyimpanan
    PengaturanContent(
        pengaturan = pengaturan,
        jumlahDikunci = jumlah,
        aksi =
            AksiPengaturan(
                onUbahMenit = { baru -> scope.launch { penyimpanan?.ubahMenitPerUnit(baru) } },
                onAnalitik = { scope.launch { penyimpanan?.setAnalitikSetuju(it) } },
                onCrash = { scope.launch { penyimpanan?.setCrashSetuju(it) } },
                onBukaAplikasi = onBukaAplikasi,
                onBukaTentang = onBukaTentang,
                onHapus = {
                    scope.launch {
                        sumber?.hapusSemuaData?.invoke()
                        onSelesaiHapus()
                    }
                },
            ),
    )
}

/** Kumpulan tindakan layar Pengaturan, supaya isi layar mudah diuji dan dipratinjau. */
class AksiPengaturan(
    val onUbahMenit: (Int) -> Unit,
    val onAnalitik: (Boolean) -> Unit,
    val onCrash: (Boolean) -> Unit,
    val onBukaAplikasi: () -> Unit,
    val onBukaTentang: () -> Unit,
    val onHapus: () -> Unit,
)

@Composable
fun PengaturanContent(
    pengaturan: PengaturanPengguna,
    jumlahDikunci: Int,
    aksi: AksiPengaturan,
    modifier: Modifier = Modifier,
) {
    var dialogHapus by remember { mutableStateOf(false) }
    LatarBercak(modifier = modifier) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .padding(bottom = RUANG_NAVBAR_DP.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                TeksPengaturan.JUDUL,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
            )
            KartuAturanMain(pengaturan, jumlahDikunci, aksi)
            KartuPrivasi(pengaturan, aksi, onHapus = { dialogHapus = true })
            KartuTentang(aksi.onBukaTentang)
        }
    }
    if (dialogHapus) {
        DialogHapus(onBatal = { dialogHapus = false }, onYa = {
            dialogHapus = false
            aksi.onHapus()
        })
    }
}

@Composable
private fun KartuAturanMain(
    pengaturan: PengaturanPengguna,
    jumlahDikunci: Int,
    aksi: AksiPengaturan,
) {
    KartuKaca {
        JudulBagian(TeksPengaturan.ATURAN_MAIN)
        Spacer(Modifier.height(8.dp))
        Text(TeksPengaturan.MENIT_PER_BAGIAN, fontWeight = FontWeight.Medium)
        Text(TeksPengaturan.KETERANGAN_MENIT, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        PemilihMenit(pengaturan.menitBerlaku, aksi.onUbahMenit)
        pengaturan.menitTertunda?.let {
            Text(TeksPengaturan.berlakuBesok(it), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(8.dp))
        BarisTautan(
            judul = TeksPengaturan.APLIKASI_DIKUNCI,
            keterangan = TeksPengaturan.jumlahAplikasi(jumlahDikunci),
            onKlik = aksi.onBukaAplikasi,
        )
    }
}

@Composable
private fun PemilihMenit(
    menit: Int,
    onUbah: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        OutlinedButton(onClick = { onUbah(menit - 1) }, enabled = menit > MENIT_PER_UNIT_MIN) { Text("-") }
        Text(TeksPengaturan.menit(menit), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        OutlinedButton(onClick = { onUbah(menit + 1) }, enabled = menit < MENIT_PER_UNIT_MAKS) { Text("+") }
    }
}

@Composable
private fun KartuPrivasi(
    pengaturan: PengaturanPengguna,
    aksi: AksiPengaturan,
    onHapus: () -> Unit,
) {
    KartuKaca {
        JudulBagian(TeksPengaturan.PRIVASI)
        BarisSakelar(
            judul = TeksPengaturan.ANALITIK,
            keterangan = TeksPengaturan.ANALITIK_KETERANGAN,
            nyala = pengaturan.analitikSetuju,
            onUbah = aksi.onAnalitik,
        )
        BarisSakelar(
            judul = TeksPengaturan.CRASH,
            keterangan = TeksPengaturan.CRASH_KETERANGAN,
            nyala = pengaturan.crashSetuju,
            onUbah = aksi.onCrash,
        )
        Column(modifier = Modifier.fillMaxWidth().clickable(onClick = onHapus).padding(vertical = 12.dp)) {
            Text(TeksPengaturan.HAPUS, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Medium)
            Text(TeksPengaturan.HAPUS_KETERANGAN, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun KartuTentang(onBuka: () -> Unit) {
    KartuKaca {
        BarisTautan(TeksPengaturan.TENTANG, TeksPengaturan.TENTANG_KETERANGAN, onBuka)
    }
}

@Composable
private fun DialogHapus(
    onBatal: () -> Unit,
    onYa: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(TeksPengaturan.HAPUS_JUDUL_DIALOG) },
        text = { Text(TeksPengaturan.HAPUS_ISI_DIALOG) },
        confirmButton = {
            TextButton(onClick = onYa) { Text(TeksPengaturan.HAPUS_YA, color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = { TextButton(onClick = onBatal) { Text(TeksPengaturan.BATAL) } },
    )
}
