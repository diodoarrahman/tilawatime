package io.github.diodoarrahman.tilawatime.ui.mushaf

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Jam
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.PencatatSaldo
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.SumberPenanda
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PemeriksaBacaan

/**
 * Yang dibutuhkan layar mushaf dari kontrak saldo (ADR-0012) dan kontrak verifikasi (ADR-0017):
 * penanda, pencatat unit selesai, jam, dan pemeriksa bacaan.
 */
class SumberBaca(
    val penanda: SumberPenanda,
    val pencatat: PencatatSaldo,
    val jam: Jam,
    val pemeriksa: PemeriksaBacaan,
)
