package id.ac.itera.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.data.SumberLaporanJaringan
import id.ac.itera.laporkampus.data.pesanUntuk
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.db.DrafQueries
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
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
@OptIn(FlowPreview::class)
class FormLaporanViewModel(
    private val draf: DrafQueries,
    private val sumber: Sumber<Laporan> = SumberLaporanJaringan(),
    awal: RuteForm = RuteForm(),
) : ViewModel() {
    // Hanya ViewModel yang boleh menulis; layar cukup membaca uiState.
    private val _uiState = MutableStateFlow(FormLaporanUiState())
    val uiState: StateFlow<FormLaporanUiState> = _uiState.asStateFlow()

    init {
        // Pulihkan draf terakhir (misalnya setelah aplikasi ditutup di tengah mengisi form).
        draf.ambilDraf().executeAsOneOrNull()?.let { d ->
            _uiState.update { it.copy(judul = d.judul, lokasi = d.lokasi) }
        }
        // Isian dari Asisten menang atas draf lama. Hanya sekali di sini (ViewModel bertahan saat
        // rotasi), jadi editan pengguna tidak tertimpa lagi.
        if (awal.judul.isNotBlank() || awal.lokasi.isNotBlank()) {
            _uiState.update { it.copy(judul = awal.judul.take(40), lokasi = awal.lokasi, prioritas = awal.prioritas) }
        }
        // Simpan otomatis 500 ms setelah pengguna berhenti mengetik.
        viewModelScope.launch {
            _uiState
                .map { it.judul to it.lokasi }
                .distinctUntilChanged()
                .debounce(500)
                .collect { (judul, lokasi) ->
                    // Form kosong (misalnya setelah berhasil terkirim) berarti tidak ada draf:
                    // hapus, jangan simpan baris kosong.
                    if (judul.isBlank() && lokasi.isBlank()) draf.hapusDraf() else draf.simpanDraf(judul, lokasi)
                }
        }
    }

    fun ubahJudul(t: String) = _uiState.update { it.copy(judul = t.take(40)) }

    fun ubahLokasi(t: String) = _uiState.update { it.copy(lokasi = t) }

    /** Cukup dicatat ukurannya (belum ada upload); null berarti foto dibuang. */
    fun aturFoto(foto: ByteArray?) = _uiState.update { it.copy(ukuranFoto = foto?.size) }

    fun kirim() {
        val s = _uiState.value
        if (!s.bisaKirim) return
        viewModelScope.launch {
            _uiState.value = s.copy(sedangMengirim = true, pesan = null)
            _uiState.value = try {
                val baru = sumber.kirim(Laporan(0, s.judul.trim(), s.lokasi.trim(), null))
                PenyimpananLaporan.simpan(baru)
                draf.hapusDraf()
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
