package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.ui.laporanAwal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Penyimpanan sederhana di memori yang dipakai bersama oleh form dan layar daftar. */
object PenyimpananLaporan {
    private val _daftar = MutableStateFlow(laporanAwal)
    val daftar: StateFlow<List<Laporan>> = _daftar.asStateFlow()

    /** Menambah laporan baru dan mengembalikan id-nya (dipakai untuk langsung membuka detail). */
    fun tambah(judul: String, lokasi: String): Int {
        var idBaru = 0
        _daftar.update {
            idBaru = (it.maxOfOrNull { l -> l.id } ?: 0) + 1
            it + Laporan(idBaru, judul, lokasi, null)
        }
        return idBaru
    }

    /** Mengganti status satu laporan; semua yang mengamati [daftar] langsung menerima versi baru. */
    fun ubahStatus(id: Int, status: StatusLaporan) {
        _daftar.update { list -> list.map { if (it.id == id) it.copy(status = status) else it } }
    }

    /**
     * Menyimpan laporan yang sudah punya id (misalnya balasan server setelah POST) ke daftar lokal,
     * mengganti laporan dengan id sama bila ada. Dipakai agar layar Detail bisa membukanya.
     */
    fun simpan(laporan: Laporan) {
        _daftar.update { list -> list.filter { it.id != laporan.id } + laporan }
    }
}
