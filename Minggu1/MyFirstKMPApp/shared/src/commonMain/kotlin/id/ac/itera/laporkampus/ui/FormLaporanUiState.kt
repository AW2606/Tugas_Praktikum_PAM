package id.ac.itera.laporkampus.ui

/** Seluruh isi layar form dalam satu objek tak berubah (immutable). */
/** Pesan yang menandai pengiriman berhasil; hanya pesan ini yang membuat form selesai. */
const val PESAN_TERKIRIM = "Laporan terkirim"

data class FormLaporanUiState(
    val judul: String = "",
    val lokasi: String = "",
    val prioritas: Int = 3,
    val sedangMengirim: Boolean = false,
    val pesan: String? = null,
    /** Id laporan yang baru saja diterima server, supaya layar bisa langsung membuka detailnya. */
    val idTerkirim: Int? = null,
    /** Ukuran foto bukti dalam byte, atau null bila belum ada foto. Foto tidak diunggah. */
    val ukuranFoto: Int? = null,
) {
    /** Foto bukti opsional: tidak ikut menentukan bisaKirim. */
    val adaFotoBukti: Boolean
        get() = ukuranFoto != null

    /** Galat hanya muncul setelah pengguna mulai mengetik, bukan saat kolom masih kosong. */
    val galatJudul: String?
        get() = if (judul.isNotEmpty() && judul.trim().length < 3) "Judul minimal 3 huruf" else null

    /** True hanya setelah berhasil terkirim, bukan saat pesan galat jaringan ditampilkan. */
    val terkirim: Boolean
        get() = pesan == PESAN_TERKIRIM

    val bisaKirim: Boolean
        get() = !sedangMengirim && judul.trim().length >= 3 && lokasi.isNotBlank()
}
