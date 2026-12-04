package id.ac.itera.laporkampus.ui

import id.ac.itera.laporkampus.model.Laporan

/** Keadaan layar daftar saat memuat dari server. */
sealed interface DaftarUiState {
    data object Memuat : DaftarUiState
    data class Berhasil(val laporan: List<Laporan>) : DaftarUiState
    data class Gagal(val pesan: String) : DaftarUiState
    /** Berhasil dimuat tetapi server tidak punya laporan sama sekali. */
    data object Kosong : DaftarUiState
}
