package io.github.diodoarrahman.tilawatime.shared.domain.saldo

interface PencatatSaldo {
    /**
     * Dipanggil M3 saat satu unit selesai dibaca. Hasilnya ditampilkan ke pengguna.
     * Durasi [mulai]..[selesai] dihitung dari jam monotonik (BR-12).
     */
    suspend fun catatUnitSelesai(
        unit: IdUnit,
        mode: ModeBaca,
        mulai: Momen,
        selesai: Momen,
    ): HasilUnit

    /**
     * Dipanggil M6 berkala selama aplikasi diblokir [paket] tampil di layar (BR-07).
     * Durasi dihitung dari jam monotonik (BR-12).
     */
    suspend fun catatPemakaian(
        paket: String,
        mulai: Momen,
        selesai: Momen,
    )
}
