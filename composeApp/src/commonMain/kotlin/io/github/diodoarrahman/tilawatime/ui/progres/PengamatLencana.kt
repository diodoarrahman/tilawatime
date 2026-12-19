package io.github.diodoarrahman.tilawatime.ui.progres

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.diodoarrahman.tilawatime.shared.domain.progres.Lencana
import io.github.diodoarrahman.tilawatime.shared.domain.progres.lencanaBaru

/**
 * Memantau lencana dan memberi tahu saat ada yang baru (BR-23). Dipasang di tingkat navigasi, di luar layar mushaf,
 * jadi layar baca tidak perlu tahu apa pun tentang lencana: ia hanya membandingkan lencana sebelum dan sesudah
 * buku kas berubah. Hasil pertama (saat aplikasi dibuka) hanya menjadi pembanding, tidak dirayakan.
 */
@Composable
fun PengamatLencana() {
    val data = rememberDataProgres(LocalSumberProgres.current)
    var terakhir by remember { mutableStateOf<Set<Lencana>?>(null) }
    var baru by remember { mutableStateOf<List<Lencana>>(emptyList()) }
    val sekarang = data?.ringkasan?.lencana
    LaunchedEffect(sekarang) {
        if (sekarang == null) return@LaunchedEffect
        terakhir?.let { sebelum -> baru = lencanaBaru(sebelum, sekarang) }
        terakhir = sekarang
    }
    if (baru.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { baru = emptyList() },
            title = { Text(TeksProgres.LENCANA_BARU_JUDUL) },
            text = { Text(baru.joinToString(", ") { TeksProgres.namaLencana(it) }) },
            confirmButton = { TextButton(onClick = { baru = emptyList() }) { Text(TeksProgres.LENCANA_BARU_TUTUP) } },
        )
    }
}
