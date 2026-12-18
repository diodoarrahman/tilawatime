package io.github.diodoarrahman.tilawatime.ui.mushaf

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Jam
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.PencatatSaldo
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.SumberPenanda

/** Yang dibutuhkan layar mushaf dari kontrak saldo (ADR-0012): penanda, pencatat unit selesai, dan jam. */
class SumberBaca(
    val penanda: SumberPenanda,
    val pencatat: PencatatSaldo,
    val jam: Jam,
)
