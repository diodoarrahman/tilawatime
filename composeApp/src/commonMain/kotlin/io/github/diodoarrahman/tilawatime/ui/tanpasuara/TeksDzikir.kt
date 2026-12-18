package io.github.diodoarrahman.tilawatime.ui.tanpasuara

/**
 * Lima dzikir pendek untuk mode tanpa suara (BR-10). Ini BUKAN teks mushaf dan sengaja tidak memakai data
 * mushaf (L-02). Beberapa lafaz juga muncul di Al-Qur'an, jadi seluruh teks ini menunggu tinjauan ustadz
 * (F-015) sebelum rilis; semua teks dzikir dikumpulkan di berkas ini supaya mudah ditinjau dan diganti.
 */
object TeksDzikir {
    /** Satu kartu dzikir: teks Arab, bacaan Latin, dan artinya. */
    data class Dzikir(
        val arab: String,
        val latin: String,
        val arti: String,
    )

    val DAFTAR: List<Dzikir> =
        listOf(
            Dzikir(arab = "سُبْحَانَ اللّٰهِ", latin = "Subhanallah", arti = "Maha Suci Allah"),
            Dzikir(arab = "اَلْحَمْدُ لِلّٰهِ", latin = "Alhamdulillah", arti = "Segala puji bagi Allah"),
            Dzikir(arab = "لَا إِلٰهَ إِلَّا اللّٰهُ", latin = "La ilaha illallah", arti = "Tiada tuhan selain Allah"),
            Dzikir(arab = "اللّٰهُ أَكْبَرُ", latin = "Allahu akbar", arti = "Allah Maha Besar"),
            Dzikir(arab = "أَسْتَغْفِرُ اللّٰهَ", latin = "Astaghfirullah", arti = "Aku memohon ampun kepada Allah"),
        )
}
