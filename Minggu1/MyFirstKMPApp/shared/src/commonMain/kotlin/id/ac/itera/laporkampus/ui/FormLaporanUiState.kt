package id.ac.itera.laporkampus.ui

/** Seluruh isi layar form dalam satu objek tak berubah (immutable). */
data class FormLaporanUiState(
    val judul: String = "",
    val lokasi: String = "",
    val prioritas: Int = 3,
    val sedangMengirim: Boolean = false,
    val pesan: String? = null,
) {
    val bisaKirim: Boolean
        get() = !sedangMengirim && judul.isNotBlank() && lokasi.isNotBlank()
}
