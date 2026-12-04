package id.ac.itera.laporkampus.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import id.ac.itera.laporkampus.db.LaporKampusDb
import id.ac.itera.laporkampus.db.LaporanEntity
import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Mengubah baris database menjadi model aplikasi (aturan status sama dengan LaporanDto). */
fun LaporanEntity.keLaporan() = Laporan(
    id = id.toInt(),
    judul = judul,
    lokasi = lokasi,
    fotoUrl = null,
    status = statusDariTeks(status, petugas, catatan),
)

/**
 * Offline-first: layar SELALU membaca dari database lokal (pantauSemua), sedangkan segarkan()
 * mengambil data terbaru dari server lalu menuliskannya ke database. Flow dari SQLDelight otomatis
 * memancarkan ulang setiap kali tabel berubah, jadi layar ikut diperbarui.
 */
class SumberLaporanOffline(
    private val db: LaporKampusDb,
    private val api: LaporanApi = LaporanApi(),
) {
    fun pantauSemua(): Flow<List<Laporan>> =
        db.laporanQueries.semua().asFlow().mapToList(Dispatchers.Default).map { it.map { e -> e.keLaporan() } }

    /**
     * Urutan PENTING: ambil dari server DULU (boleh gagal, data lama masih utuh), baru hapus + simpan
     * di dalam SATU transaction supaya pengamat tidak pernah melihat tabel kosong setengah jalan.
     */
    suspend fun segarkan() {
        val dariServer = api.semua()
        db.transaction {
            db.laporanQueries.hapusSemua()
            dariServer.forEach {
                db.laporanQueries.simpan(it.id.toLong(), it.judul, it.lokasi, it.status, it.petugas, it.catatan)
            }
        }
    }
}
