package io.github.diodoarrahman.tilawatime.shared.data.db

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/** Satu aplikasi yang dipilih pengguna untuk dikunci saat saldo habis (SPEC: "Aplikasi diblokir"). */
@Entity(tableName = "daftar_blokir")
data class DaftarBlokirEntity(
    @PrimaryKey val paket: String,
    /** Nama yang dilihat pengguna saat dipilih; hanya untuk tampilan. */
    val label: String,
    /** Jam dinding saat dipilih; hanya untuk tampilan. */
    val dipilihPadaMs: Long,
)
