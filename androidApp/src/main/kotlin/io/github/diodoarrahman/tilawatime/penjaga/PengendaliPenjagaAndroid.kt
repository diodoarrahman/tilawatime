package io.github.diodoarrahman.tilawatime.penjaga

import android.content.Context
import io.github.diodoarrahman.tilawatime.TilawaApplication
import io.github.diodoarrahman.tilawatime.shared.data.db.DaftarBlokirEntity
import io.github.diodoarrahman.tilawatime.ui.pilihapp.PengendaliPenjaga
import io.github.diodoarrahman.tilawatime.ui.pilihapp.PilihanApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/** Mengisi jembatan layar pilih aplikasi dengan bagian Android (daftar aplikasi, Room, izin, layanan). */
class PengendaliPenjagaAndroid(
    private val app: TilawaApplication,
) : PengendaliPenjaga {
    private val context: Context get() = app
    private val izin = IzinPenjaga(app)
    private val dao get() = app.database.daftarBlokirDao()

    override suspend fun muatDaftar(): List<PilihanApp> =
        withContext(Dispatchers.IO) {
            val terpilih =
                dao
                    .semua()
                    .first()
                    .map { it.paket }
                    .toSet()
            PembacaDaftarAplikasi(app)
                .bacaYangBisaDipilih()
                .map { PilihanApp(it.paket, it.label, it.paket in terpilih) }
        }

    override suspend fun ubahPilihan(
        paket: String,
        label: String,
        dipilih: Boolean,
    ) {
        if (dipilih) {
            dao.tambah(DaftarBlokirEntity(paket, label, app.jam.sekarang().dindingMs))
        } else {
            dao.hapus(paket)
        }
        if (dao.semua().first().isEmpty()) PenjagaService.hentikan(context) else PenjagaService.mulai(context)
        PengawasPenjaga.jadwalkan(context)
    }

    override fun izinLengkap(): Boolean = izin.lengkap()

    override fun bukaPengaturanIzin() {
        izin.intentBerikutnya()?.let(context::startActivity)
    }
}
