package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.ui.laporanAwal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Penyimpanan sederhana di memori yang dipakai bersama oleh form dan layar daftar. */
object PenyimpananLaporan {
    private val _daftar = MutableStateFlow(laporanAwal)
    val daftar: StateFlow<List<Laporan>> = _daftar.asStateFlow()

    fun tambah(judul: String, lokasi: String) {
        _daftar.update {
            it + Laporan((it.maxOfOrNull { l -> l.id } ?: 0) + 1, judul, lokasi, null)
        }
    }
}
