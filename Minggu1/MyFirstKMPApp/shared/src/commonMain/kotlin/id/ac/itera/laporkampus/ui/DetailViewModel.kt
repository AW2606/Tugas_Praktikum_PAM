package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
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
 */
class DetailViewModel(private val id: Int) : ViewModel() {
    val uiState: StateFlow<DetailUiState> = PenyimpananLaporan.daftar
        .map { semua ->
            semua.find { it.id == id }?.let { DetailUiState.Ada(it) } ?: DetailUiState.TidakDitemukan
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DetailUiState.Memuat)

    fun tandaiDiproses() = PenyimpananLaporan.ubahStatus(id, StatusLaporan.Diproses("Petugas sarpras"))

    fun tandaiSelesai() = PenyimpananLaporan.ubahStatus(id, StatusLaporan.Selesai("Sudah ditangani"))
}
