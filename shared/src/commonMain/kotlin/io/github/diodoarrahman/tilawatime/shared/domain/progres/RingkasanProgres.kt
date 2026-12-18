package io.github.diodoarrahman.tilawatime.shared.domain.progres

import io.github.diodoarrahman.tilawatime.shared.domain.aturan.streakBerjalan

private const val HARI_DALAM_PEKAN = 7

/**
 * Epoch day 0 (1 Januari 1970) adalah hari Kamis; dengan Senin = 0, Kamis = 3. Dipakai untuk menamai batang
 * grafik tanpa pustaka tanggal.
 */
private const val GESER_HARI_KAMIS = 3L

/** Semua angka di layar Progres sekaligus, dihitung dari buku kas (BR-16, BR-17, BR-23). */
data class RingkasanProgres(
    val persenKhatam: Int,
    val streakBerjalan: Int,
    val bagianMingguIni: Int,
    val jedaDaruratMingguIni: Int,
    /** Bagian per hari, dari 6 hari lalu sampai hari ini (elemen terakhir). */
    val bagianPerHari: List<Int>,
    val lencana: Set<Lencana>,
)

/** Bentuk mushaf yang dibutuhkan rumus progres: jumlah unit dan unit pembentuk tiap juz (BR-23). */
data class PetaMushaf(
    val jumlahUnit: Int,
    val unitPerJuz: List<Set<Int>>,
)

/**
 * Menyusun [RingkasanProgres]. [penandaTilawah] = nomor unit berikutnya yang harus dibaca bersuara, jadi unit
 * yang sudah selesai berurutan = penanda - 1 (setelah khatam penanda kembali ke 1 dan persen kembali 0, BR-22).
 */
fun ringkasanProgres(
    catatan: List<CatatanUnit>,
    hariJeda: List<Long>,
    penandaTilawah: Int,
    hariIni: Long,
    peta: PetaMushaf,
): RingkasanProgres =
    RingkasanProgres(
        persenKhatam = persenMenujuKhatam(penandaTilawah - 1, peta.jumlahUnit),
        streakBerjalan = streakBerjalan(hariDenganUnit(catatan), hariIni),
        bagianMingguIni = bagianMingguIni(catatan, hariIni),
        jedaDaruratMingguIni = jedaDaruratMingguIni(hariJeda, hariIni),
        bagianPerHari = bagianPerHari(catatan, hariIni),
        lencana = lencanaTercapai(catatan, peta.unitPerJuz, peta.jumlahUnit),
    )

/** Urutan hari dalam pekan untuk nomor hari lokal [hari]: 0 = Senin ... 6 = Minggu. */
fun hariDalamPekan(hari: Long): Int = (hari + GESER_HARI_KAMIS).mod(HARI_DALAM_PEKAN.toLong()).toInt()
