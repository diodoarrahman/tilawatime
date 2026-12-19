package io.github.diodoarrahman.tilawatime.ui.tentang

/** Satu pustaka pihak ketiga yang dipakai aplikasi, dengan lisensinya (BR-20). */
data class Pustaka(
    val nama: String,
    val pemilik: String,
    val lisensi: String,
    val tautan: String,
)

/**
 * Daftar pustaka pihak ketiga, ditulis tangan: cara paling ringan yang jalan di Kotlin Multiplatform tanpa
 * pustaka baru. Setiap menambah pustaka di `gradle/libs.versions.toml`, tambahkan barisnya di sini.
 */
val DAFTAR_PUSTAKA: List<Pustaka> =
    listOf(
        Pustaka(
            "Kotlin, kotlinx.coroutines, kotlinx.serialization",
            "JetBrains",
            "Apache 2.0",
            "https://kotlinlang.org",
        ),
        Pustaka(
            "Compose Multiplatform",
            "JetBrains",
            "Apache 2.0",
            "https://github.com/JetBrains/compose-multiplatform",
        ),
        Pustaka(
            "AndroidX (Activity, Lifecycle, Navigation, Room, SQLite)",
            "Google",
            "Apache 2.0",
            "https://developer.android.com/jetpack/androidx",
        ),
        Pustaka("Haze (efek kaca)", "Chris Banes", "Apache 2.0", "https://github.com/chrisbanes/haze"),
        Pustaka("SQLite", "D. Richard Hipp dan kontributor", "Domain publik", "https://sqlite.org"),
    )
