package io.github.diodoarrahman.tilawatime.shared.verifikasi

import io.github.diodoarrahman.tilawatime.shared.data.mushaf.UnitBaca
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.AyatDiperiksa
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PermintaanPeriksa

/**
 * Mengubah unit mushaf menjadi bahan pemeriksaan. Kata diambil apa adanya dari data bundel (L-07), hanya:
 * - basmalah tempelan di depan ayat 1 dibuang, karena basmalah opsional (BR-21; di Al-Fatihah ia ayatnya sendiri
 *   sehingga tidak dibuang), dan
 * - token tanpa huruf (tanda ayat dan sejenisnya) dibuang karena tidak diucapkan.
 */
fun UnitBaca.keBahanPeriksa(): PermintaanPeriksa =
    PermintaanPeriksa(
        unit = id,
        ayat =
            ayat.map { satu ->
                AyatDiperiksa(
                    surat = satu.surat,
                    nomor = satu.nomor,
                    kata = satu.kata.drop(satu.jumlahKataBasmalah).filter { token -> token.any { it.isLetter() } },
                )
            },
    )
