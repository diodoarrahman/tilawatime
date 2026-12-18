package io.github.diodoarrahman.tilawatime.ui.mushaf

import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.MasalahPeriksa

/**
 * Semua kalimat kartu membaca dengan suara, dikumpulkan di satu tempat supaya mudah diganti.
 * DRAF: teks menunggu persetujuan Diodo (PERLU-DIODO P6); teks final dikunci di M8.
 */
object TeksSuara {
    const val MULAI = "Mulai membaca"
    const val BERHENTI = "Berhenti"
    const val MEMUAT = "Menyiapkan…"
    const val SELESAI = "Selesai baca"
    const val MENDENGARKAN = "Mendengarkan bacaanmu…"

    const val ALASAN_IZIN =
        "TilawaTime mendengarkan bacaanmu lewat mikrofon untuk memeriksa ayat yang kamu baca. " +
            "Suara diproses di HP saja, tidak disimpan, dan tidak dikirim ke mana pun."
    const val LANJUT = "Lanjut"
    const val NANTI = "Nanti saja"

    const val IZIN_DITOLAK =
        "Tanpa mikrofon, bacaanmu tidak bisa diperiksa. " +
            "Kamu bisa mengizinkannya lagi atau memakai mode tanpa suara."
    const val IZINKAN_MIKROFON = "Izinkan mikrofon"

    const val IZIN_DITOLAK_PERMANEN =
        "Izin mikrofon dimatikan di pengaturan HP. " +
            "Buka pengaturan untuk mengaktifkannya, atau pakai mode tanpa suara."
    const val BUKA_PENGATURAN = "Buka pengaturan"

    const val TIDAK_DIDUKUNG =
        "HP ini belum bisa memeriksa bacaan lewat suara. Kamu tetap bisa memakai mode tanpa suara."
    const val MODE_TANPA_SUARA = "Mode tanpa suara"

    fun ayatTerbaca(
        terbaca: Int,
        jumlah: Int,
    ) = "$terbaca dari $jumlah ayat"

    fun masalah(masalah: MasalahPeriksa): String =
        when (masalah) {
            MasalahPeriksa.SUARA_TIDAK_TERDENGAR -> {
                "Suaramu belum terdengar. Dekatkan HP dan coba lagi di tempat yang lebih tenang."
            }

            MasalahPeriksa.MIKROFON_TIDAK_TERSEDIA -> {
                "Mikrofon sedang dipakai aplikasi lain. Tutup aplikasi itu lalu coba lagi."
            }

            MasalahPeriksa.MESIN_GAGAL -> {
                "Pemeriksa bacaan sedang bermasalah. Coba lagi, atau pakai mode tanpa suara."
            }
        }
}
