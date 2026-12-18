package io.github.diodoarrahman.tilawatime.penjaga

/** Satu aplikasi yang punya ikon di layar peluncur HP: nama paket (identitas unik) + nama yang dilihat pengguna. */
data class AplikasiPeluncur(
    val paket: String,
    val label: String,
)
