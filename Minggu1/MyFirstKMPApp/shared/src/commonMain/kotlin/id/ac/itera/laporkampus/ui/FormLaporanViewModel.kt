package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FormLaporanViewModel : ViewModel() {
    // Hanya ViewModel yang boleh menulis; layar cukup membaca uiState.
    private val _uiState = MutableStateFlow(FormLaporanUiState())
    val uiState: StateFlow<FormLaporanUiState> = _uiState.asStateFlow()

    fun ubahJudul(t: String) = _uiState.update { it.copy(judul = t.take(40)) }

    fun ubahLokasi(t: String) = _uiState.update { it.copy(lokasi = t) }

    fun kirim() {
        val isian = _uiState.value
        if (!isian.bisaKirim) return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMengirim = true) }
            delay(800)
            val idBaru = PenyimpananLaporan.tambah(isian.judul.trim(), isian.lokasi.trim())
            _uiState.value = FormLaporanUiState(pesan = "Laporan terkirim", idTerakhir = idBaru)
        }
    }
}
