package io.github.diodoarrahman.tilawatime.shared.data.db

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import io.github.diodoarrahman.tilawatime.shared.data.pengaturan.PengaturanDao
import io.github.diodoarrahman.tilawatime.shared.data.pengaturan.PengaturanEntity
import io.github.diodoarrahman.tilawatime.shared.data.statistik.StatistikDao

/**
 * Lemari arsip utama aplikasi. Setiap perubahan skema wajib: naikkan `version`, tulis migrasi,
 * simpan skema JSON baru, dan tulis test migrasi (ADR-0007, L-06).
 */
@Database(
    entities =
        [
            EntriBukuKasEntity::class,
            DaftarBlokirEntity::class,
            KejadianPerlindunganEntity::class,
            PengaturanEntity::class,
        ],
    version = 3,
    // v1 -> v2 menambah dua tabel (M6), v2 -> v3 menambah tabel pengaturan (M7, ADR-0016): hanya tabel baru,
    // jadi Room boleh menulis migrasinya sendiri. Tetap dites.
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3)],
)
@ConstructedBy(TilawaDatabaseConstructor::class)
abstract class TilawaDatabase : RoomDatabase() {
    abstract fun bukuKasDao(): BukuKasDao

    abstract fun daftarBlokirDao(): DaftarBlokirDao

    abstract fun kejadianPerlindunganDao(): KejadianPerlindunganDao

    abstract fun pengaturanDao(): PengaturanDao

    abstract fun statistikDao(): StatistikDao
}

// Kode `actual`-nya ditulis otomatis oleh Room saat build, jadi peringatan "tanpa actual" bisa diabaikan.
@Suppress("KotlinNoActualForExpect")
expect object TilawaDatabaseConstructor : RoomDatabaseConstructor<TilawaDatabase> {
    override fun initialize(): TilawaDatabase
}
