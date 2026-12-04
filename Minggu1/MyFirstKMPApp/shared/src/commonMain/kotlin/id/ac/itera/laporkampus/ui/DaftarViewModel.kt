package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.SumberLaporanOffline
import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Offline-first (P7 3.2): daftar SELALU dibaca dari database lokal, sedangkan server hanya dipakai
 * untuk menyegarkan isi database. Kalau server tidak bisa dihubungi, daftar terakhir tetap tampil
 * dan hanya muncul pesan kecil.
 *
 * Sejak P7, DaftarUiState (Memuat/Berhasil/Gagal/Kosong dari P6) tidak dipakai lagi: "gagal" tidak
 * lagi berarti layar kosong, karena data dari database tetap bisa ditampilkan bersamaan dengan pesan.
 */
class DaftarViewModel(private val sumber: SumberLaporanOffline) : ViewModel() {

    val laporan: StateFlow<List<Laporan>> = sumber.pantauSemua()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    init {
        segarkan()
    }

    fun segarkan() {
        viewModelScope.launch {
            _pesan.value = try {
                sumber.segarkan()
                null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                "Offline. Menampilkan data terakhir."
            }
        }
    }
}
