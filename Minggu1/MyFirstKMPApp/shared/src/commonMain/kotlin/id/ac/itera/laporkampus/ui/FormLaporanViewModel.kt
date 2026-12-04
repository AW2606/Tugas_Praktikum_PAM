package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.data.SumberLaporanJaringan
import id.ac.itera.laporkampus.data.pesanUntuk
import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Catatan: my-json-server TIDAK benar-benar menyimpan POST. Server hanya membalas dengan laporan
 * yang sama plus id baru, jadi laporan baru tidak muncul di daftar dari server setelah dimuat ulang.
 * Agar layar Detail tetap bisa membukanya, balasan server disimpan ke PenyimpananLaporan (lokal).
 */
class FormLaporanViewModel(
    private val sumber: Sumber<Laporan> = SumberLaporanJaringan(),
) : ViewModel() {
    // Hanya ViewModel yang boleh menulis; layar cukup membaca uiState.
    private val _uiState = MutableStateFlow(FormLaporanUiState())
    val uiState: StateFlow<FormLaporanUiState> = _uiState.asStateFlow()

    fun ubahJudul(t: String) = _uiState.update { it.copy(judul = t.take(40)) }

    fun ubahLokasi(t: String) = _uiState.update { it.copy(lokasi = t) }

    fun kirim() {
        val s = _uiState.value
        if (!s.bisaKirim) return
        viewModelScope.launch {
            _uiState.value = s.copy(sedangMengirim = true, pesan = null)
            _uiState.value = try {
                val baru = sumber.kirim(Laporan(0, s.judul.trim(), s.lokasi.trim(), null))
                PenyimpananLaporan.simpan(baru)
                FormLaporanUiState(pesan = PESAN_TERKIRIM, idTerkirim = baru.id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Isi form TIDAK dikosongkan, supaya pengguna cukup menekan Kirim lagi.
                s.copy(sedangMengirim = false, pesan = pesanUntuk(e))
            }
        }
    }
}
