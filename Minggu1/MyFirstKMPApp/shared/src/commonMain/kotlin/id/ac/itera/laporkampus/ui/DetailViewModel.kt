package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.platform.Pemberitahu
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Tiga keadaan layar detail. */
sealed class DetailUiState {
    data object Memuat : DetailUiState()
    data class Ada(val laporan: Laporan) : DetailUiState()
    data object TidakDitemukan : DetailUiState()
}

/**
 * ViewModel untuk satu laporan. uiState DITURUNKAN dari PenyimpananLaporan.daftar, jadi setiap
 * perubahan di daftar (misalnya status berubah) langsung terlihat di layar detail.
 *
 * [pemberitahu] disuntikkan dari luar (titik masuk tiap platform lewat App); di test dipakai
 * PemberitahuPalsu supaya pemberitahuannya bisa diperiksa.
 */
class DetailViewModel(
    private val id: Int,
    private val pemberitahu: Pemberitahu,
) : ViewModel() {
    val uiState: StateFlow<DetailUiState> = PenyimpananLaporan.daftar
        .map { semua ->
            semua.find { it.id == id }?.let { DetailUiState.Ada(it) } ?: DetailUiState.TidakDitemukan
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DetailUiState.Memuat)

    fun tandaiDiproses() {
        PenyimpananLaporan.ubahStatus(id, StatusLaporan.Diproses("Petugas sarpras"))
        pemberitahu.tampilkan("Laporan #$id", "Diproses")
    }

    fun tandaiSelesai() {
        PenyimpananLaporan.ubahStatus(id, StatusLaporan.Selesai("Sudah ditangani"))
        pemberitahu.tampilkan("Laporan #$id", "Selesai")
    }
}
