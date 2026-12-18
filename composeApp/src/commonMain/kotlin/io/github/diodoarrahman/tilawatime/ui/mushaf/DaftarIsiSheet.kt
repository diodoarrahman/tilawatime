package io.github.diodoarrahman.tilawatime.ui.mushaf

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.diodoarrahman.tilawatime.ui.theme.TilawaColors

private const val TINGGI_DAFTAR_MAKS_DP = 520

/** Lembar bawah berisi daftar surat dan juz. Memilih satu item membuka halamannya. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaftarIsiSheet(
    muatan: MuatanMushaf,
    onPilihHalaman: (Int) -> Unit,
    onTutup: () -> Unit,
) {
    var tampilJuz by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = onTutup, containerColor = TilawaColors.Mist) {
        Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val warna =
                    FilterChipDefaults.filterChipColors(
                        selectedContainerColor = TilawaColors.MossPale,
                        selectedLabelColor = TilawaColors.ForestDeep,
                    )
                FilterChip(
                    selected = !tampilJuz,
                    onClick = { tampilJuz = false },
                    label = { Text("Surat") },
                    colors = warna,
                )
                FilterChip(
                    selected = tampilJuz,
                    onClick = { tampilJuz = true },
                    label = { Text("Juz") },
                    colors = warna,
                )
            }
            LazyColumn(modifier = Modifier.heightIn(max = TINGGI_DAFTAR_MAKS_DP.dp)) {
                if (tampilJuz) {
                    items(muatan.daftarIsi.juz) { juz ->
                        val halaman = muatan.daftarUnit.unitDiAyat(juz.surat, juz.ayat)?.halaman
                        BarisDaftar("Juz ${juz.juz}", "hal. ${halaman ?: "-"}", halaman, onPilihHalaman)
                    }
                } else {
                    items(muatan.daftarIsi.surat) { surat ->
                        val halaman = muatan.daftarUnit.unitDiAyat(surat.nomor, 1)?.halaman
                        BarisDaftar(
                            judul = "${surat.nomor}. ${surat.namaLatin}",
                            keterangan = "${surat.jumlahAyat} ayat · hal. ${halaman ?: "-"}",
                            halaman = halaman,
                            onPilihHalaman = onPilihHalaman,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BarisDaftar(
    judul: String,
    keterangan: String,
    halaman: Int?,
    onPilihHalaman: (Int) -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(enabled = halaman != null) { halaman?.let(onPilihHalaman) }
                .padding(vertical = 10.dp),
    ) {
        Text(judul, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
        Text(keterangan, style = MaterialTheme.typography.bodyMedium, color = TilawaColors.Moss)
    }
}
