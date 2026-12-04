package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.data.LaporanApi
import id.ac.itera.laporkampus.data.SumberLaporanOffline
import id.ac.itera.laporkampus.db.LaporKampusDb
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * PERCOBAAN P7 3.4: urutan segarkan dibalik.
 *
 * URUTAN SALAH (di bawah, hanya untuk percobaan): hapusSemua() DULU, di luar transaction, baru
 * api.semua(), lalu simpan. Kalau server gagal, exception terjadi SETELAH tabel dikosongkan, jadi
 * data lama ikut hilang dan pengguna offline melihat layar kosong.
 *
 * URUTAN BENAR (SumberLaporanOffline.segarkan, kode produksi): api.semua() DULU; bila gagal, tabel
 * belum disentuh. Bila berhasil, hapus + simpan dijalankan dalam SATU transaction.
 *
 * Hasil (api gagal, tabel awal berisi 3 baris dari JSON_SERVER):
 *   urutan salah: sebelum = 3, sesudah = 0  (data lama hilang)
 *   urutan benar: sebelum = 3, sesudah = 3  (data lama dipertahankan)
 */
private suspend fun segarkanUrutanSalah(db: LaporKampusDb, api: LaporanApi) {
    db.laporanQueries.hapusSemua()        // 1. kosongkan dulu (SALAH)
    val dariServer = api.semua()          // 2. baru ambil server; kalau gagal, berhenti di sini
    dariServer.forEach {                  // 3. simpan (tidak pernah tercapai saat api gagal)
        db.laporanQueries.simpan(it.id.toLong(), it.judul, it.lokasi, it.status, it.petugas, it.catatan)
    }
}

class UrutanSegarkanTest {

    private fun jumlah(db: LaporKampusDb) = db.laporanQueries.semua().executeAsList().size

    /** Database berisi 3 baris dari penyegaran yang berhasil sebelumnya. */
    private fun dbBerisi(): LaporKampusDb = dbUji().also { db ->
        runBlocking { SumberLaporanOffline(db, apiUji(JSON_SERVER)).segarkan() }
    }

    @Test
    fun urutanSalahMenghapusDataLama() = runBlocking {
        val db = dbBerisi()
        val sebelum = jumlah(db)
        runCatching { segarkanUrutanSalah(db, apiUji(null)) }
        val sesudah = jumlah(db)
        println("Urutan SALAH (api gagal): sebelum = $sebelum, sesudah = $sesudah")
        assertEquals(3, sebelum)
        assertEquals(0, sesudah)
    }

    @Test
    fun urutanBenarMempertahankanDataLama() = runBlocking {
        val db = dbBerisi()
        val sebelum = jumlah(db)
        runCatching { SumberLaporanOffline(db, apiUji(null)).segarkan() }
        val sesudah = jumlah(db)
        println("Urutan BENAR (api gagal): sebelum = $sebelum, sesudah = $sesudah")
        assertEquals(3, sebelum)
        assertEquals(3, sesudah)
    }
}
