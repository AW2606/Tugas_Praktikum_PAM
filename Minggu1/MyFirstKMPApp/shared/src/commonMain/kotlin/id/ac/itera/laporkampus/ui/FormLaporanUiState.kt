package id.ac.itera.laporkampus.ui

/** Seluruh isi layar form dalam satu objek tak berubah (immutable). */
data class FormLaporanUiState(
    val judul: String = "",
    val lokasi: String = "",
    val prioritas: Int = 3,
    val sedangMengirim: Boolean = false,
    val pesan: String? = null,
    /** Id laporan yang baru saja tersimpan, supaya layar bisa langsung membuka detailnya. */
    val idTerakhir: Int? = null,
) {
    /** Galat hanya muncul setelah pengguna mulai mengetik, bukan saat kolom masih kosong. */
    val galatJudul: String?
        get() = if (judul.isNotEmpty() && judul.trim().length < 3) "Judul minimal 3 huruf" else null

    val bisaKirim: Boolean
        get() = !sedangMengirim && judul.trim().length >= 3 && lokasi.isNotBlank()
}
