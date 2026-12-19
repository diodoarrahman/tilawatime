package io.github.diodoarrahman.tilawatime.ui.mushaf

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.UnitBaca
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.HasilUnit
import io.github.diodoarrahman.tilawatime.shared.verifikasi.FaseBaca
import io.github.diodoarrahman.tilawatime.shared.verifikasi.TampilanBaca
import io.github.diodoarrahman.tilawatime.ui.theme.TilawaColors

private const val DETIK_PER_MENIT = 60L
private const val SUDUT_KARTU_DP = 20

/**
 * Kalimat hasil ke pengguna. Teks disetujui Diodo 2026-12-18.
 */
fun kalimatHasil(hasil: HasilUnit): String =
    when (hasil) {
        is HasilUnit.Bertambah -> {
            "+${hasil.detik / DETIK_PER_MENIT} menit" +
                if (hasil.terpotongBatas) " (saldo penuh)" else ""
        }

        HasilUnit.SudahDibacaDalam24Jam -> {
            "Unit ini sudah dibaca dalam 24 jam, +0 menit"
        }

        HasilUnit.BukanUnitDiPenanda -> {
            "Baca dari unit di penanda dulu, +0 menit"
        }

        HasilUnit.BelumMencapaiWaktuMinimal -> {
            "Terlalu cepat, +0 menit"
        }
    }

/** Aksi yang bisa dilakukan pengguna di kartu; diteruskan ke `KendaliPemeriksaan`. */
class AksiKartu(
    val mikrofon: () -> Unit,
    val selesai: () -> Unit,
    val setujuiIzin: () -> Unit,
    val tutupPesan: () -> Unit,
    val bukaPengaturan: () -> Unit,
    val modeTanpaSuara: (() -> Unit)?,
)

/**
 * Kartu di bawah halaman: unit di penanda, tombol mikrofon, dan jumlah ayat yang sudah terbaca. Isinya mengikuti
 * [tampilan] dari `KendaliPemeriksaan` (ADR-0017); tata letak mengikuti DESAIN.md.
 */
@Composable
fun KartuUnit(
    unit: UnitBaca,
    tampilan: TampilanBaca,
    hasil: HasilUnit?,
    aksi: AksiKartu,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .background(TilawaColors.Forest, RoundedCornerShape(SUDUT_KARTU_DP.dp))
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = hasil?.let { kalimatHasil(it) } ?: "Unit ${unit.id.urutan} · halaman ${unit.halaman}",
            style = MaterialTheme.typography.bodyLarge,
            color = TilawaColors.Lemon,
        )
        IsiKartu(tampilan, aksi)
    }
}

@Composable
private fun IsiKartu(
    tampilan: TampilanBaca,
    aksi: AksiKartu,
) {
    when (tampilan.fase) {
        FaseBaca.MINTA_IZIN -> {
            PesanDenganTombol(
                TeksSuara.ALASAN_IZIN,
                TeksSuara.LANJUT,
                aksi.setujuiIzin,
                TeksSuara.NANTI,
                aksi.tutupPesan,
            )
        }

        FaseBaca.IZIN_DITOLAK -> {
            PesanDenganTombol(
                TeksSuara.IZIN_DITOLAK,
                TeksSuara.IZINKAN_MIKROFON,
                aksi.setujuiIzin,
                aksi.modeTanpaSuara?.let { TeksSuara.MODE_TANPA_SUARA },
                aksi.modeTanpaSuara,
            )
        }

        FaseBaca.IZIN_DITOLAK_PERMANEN -> {
            PesanDenganTombol(
                TeksSuara.IZIN_DITOLAK_PERMANEN,
                TeksSuara.BUKA_PENGATURAN,
                aksi.bukaPengaturan,
                aksi.modeTanpaSuara?.let { TeksSuara.MODE_TANPA_SUARA },
                aksi.modeTanpaSuara,
            )
        }

        FaseBaca.TIDAK_DIDUKUNG -> {
            PesanDenganTombol(
                TeksSuara.TIDAK_DIDUKUNG,
                aksi.modeTanpaSuara?.let { TeksSuara.MODE_TANPA_SUARA } ?: TeksSuara.NANTI,
                aksi.modeTanpaSuara ?: aksi.tutupPesan,
                null,
                null,
            )
        }

        FaseBaca.SIAP, FaseBaca.MEMUAT, FaseBaca.MEREKAM -> {
            KontrolMembaca(tampilan, aksi)
        }
    }
}

@Composable
private fun KontrolMembaca(
    tampilan: TampilanBaca,
    aksi: AksiKartu,
) {
    val keadaan = tampilan.keadaan
    val merekam = tampilan.fase == FaseBaca.MEREKAM
    val memuat = tampilan.fase == FaseBaca.MEMUAT
    val bolehSelesai = keadaan?.bolehSelesai == true
    val status =
        keadaan?.masalah?.let { TeksSuara.masalah(it) }
            ?: keadaan?.let { TeksSuara.ayatTerbaca(it.ayatTerverifikasi.size, it.jumlahAyat) }
            ?: if (merekam) TeksSuara.MENDENGARKAN else null
    status?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = TilawaColors.Leaf) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = aksi.mikrofon,
            enabled = !memuat,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = TilawaColors.Lemon,
                    contentColor = TilawaColors.ForestDeep,
                ),
        ) {
            Text(
                when {
                    memuat -> TeksSuara.MEMUAT
                    merekam -> TeksSuara.BERHENTI
                    else -> TeksSuara.MULAI
                },
            )
        }
        Button(
            onClick = aksi.selesai,
            enabled = bolehSelesai,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = TilawaColors.Lemon,
                    contentColor = TilawaColors.ForestDeep,
                    disabledContainerColor = TilawaColors.Moss,
                    disabledContentColor = TilawaColors.Leaf,
                ),
        ) {
            Text(TeksSuara.SELESAI)
        }
    }
}

@Composable
private fun PesanDenganTombol(
    pesan: String,
    teksUtama: String,
    aksiUtama: () -> Unit,
    teksKedua: String?,
    aksiKedua: (() -> Unit)?,
) {
    Text(pesan, style = MaterialTheme.typography.bodyMedium, color = TilawaColors.Leaf)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = aksiUtama,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = TilawaColors.Lemon,
                    contentColor = TilawaColors.ForestDeep,
                ),
        ) {
            Text(teksUtama)
        }
        if (teksKedua != null && aksiKedua != null) {
            OutlinedButton(onClick = aksiKedua) { Text(teksKedua, color = TilawaColors.Lemon) }
        }
    }
}
