package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.ai.AsistenLaporan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

const val PESAN_GAGAL_SARAN = "Saran AI belum bisa dibuat"

class AsistenViewModel(private val asisten: AsistenLaporan) : ViewModel() {
    private val _ui = MutableStateFlow<AsistenUiState>(AsistenUiState.Kosong)
    val ui: StateFlow<AsistenUiState> = _ui.asStateFlow()

    fun minta(deskripsi: String) {
        if (deskripsi.isBlank() || _ui.value == AsistenUiState.Memuat) return
        _ui.value = AsistenUiState.Memuat
        viewModelScope.launch {
            _ui.value = asisten.sarankan(deskripsi).fold(
                onSuccess = { AsistenUiState.Saran(it) },
                // Detail galat (bisa berisi URL/respons server) tidak ditampilkan ke pengguna.
                onFailure = { AsistenUiState.Gagal(PESAN_GAGAL_SARAN) },
            )
        }
    }

    fun abaikan() {
        _ui.value = AsistenUiState.Kosong
    }
}
