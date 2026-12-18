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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.UnitBaca
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.HasilUnit
import io.github.diodoarrahman.tilawatime.ui.theme.TilawaColors

// sementara, BUKAN BR: waktu minimal verifikator "Selesai baca" sampai M5 (keputusan produk menunggu Diodo).
const val MS_MINIMAL_PER_KATA = 500L
const val MS_MINIMAL_TERKECIL = 10_000L

private const val DETIK_PER_MENIT = 60L
private const val MS_PER_DETIK = 1_000L
private const val SUDUT_KARTU_DP = 20

/** Lama tombol "Selesai baca" terkunci untuk [unit]. Hanya untuk verifikator sementara (TODO(M5): hapus). */
fun waktuMinimalMs(unit: UnitBaca): Long =
    maxOf(
        MS_MINIMAL_TERKECIL,
        unit.ayat.sumOf { it.jumlahKataHitung } * MS_MINIMAL_PER_KATA,
    )

/**
 * Kalimat hasil ke pengguna. Teks sementara menunggu keputusan Diodo (kalimat untuk pengguna = keputusan produk).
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

/**
 * Kartu di bawah halaman: unit di penanda dan tombol "Selesai baca" (verifikator sementara).
 * TODO(M5): ganti tombol dengan verifikasi suara; tata letak tetap sama (DESAIN.md).
 */
@Composable
fun KartuUnit(
    unit: UnitBaca,
    sisaMs: Long,
    hasil: HasilUnit?,
    onSelesai: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val total = waktuMinimalMs(unit)
    val aktif = sisaMs <= 0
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
        if (!aktif) {
            LinearProgressIndicator(
                progress = { (1f - sisaMs.toFloat() / total).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = TilawaColors.Lemon,
                trackColor = TilawaColors.Moss,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Button(
                onClick = onSelesai,
                enabled = aktif,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = TilawaColors.Lemon,
                        contentColor = TilawaColors.ForestDeep,
                        disabledContainerColor = TilawaColors.Moss,
                        disabledContentColor = TilawaColors.Leaf,
                    ),
            ) {
                Text(if (aktif) "Selesai baca" else "Baca dulu · ${(sisaMs + MS_PER_DETIK - 1) / MS_PER_DETIK} dtk")
            }
        }
    }
}
