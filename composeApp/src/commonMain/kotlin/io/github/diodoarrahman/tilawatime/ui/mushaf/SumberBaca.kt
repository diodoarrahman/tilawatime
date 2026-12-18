package io.github.diodoarrahman.tilawatime.ui.mushaf

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Jam
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.PencatatSaldo
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.SumberPenanda
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PemeriksaBacaan
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PengendaliMikrofon

/**
 * Yang dibutuhkan layar mushaf dari kontrak saldo (ADR-0012) dan kontrak verifikasi (ADR-0017):
 * penanda, pencatat unit selesai, jam, pemeriksa bacaan, dan pengendali mikrofon (izin, pengaturan, layar menyala).
 * [bukaModeTanpaSuara] diisi bila layar mode tanpa suara (BR-10) sudah tersambung; bila `null`, kartu tidak
 * menampilkan tombol itu.
 */
class SumberBaca(
    val penanda: SumberPenanda,
    val pencatat: PencatatSaldo,
    val jam: Jam,
    val pemeriksa: PemeriksaBacaan,
    val mikrofon: PengendaliMikrofon,
    val bukaModeTanpaSuara: (() -> Unit)? = null,
)
