package id.ac.itera.laporkampus.data

/** Arti kelompok kode status HTTP dalam bahasa sehari-hari. */
fun artiStatus(kode: Int): String = when (kode) {
    in 200..299 -> "Berhasil"
    in 300..399 -> "Dialihkan ke alamat lain (redirect)"
    in 400..499 -> "Kesalahan di sisi klien"
    in 500..599 -> "Kesalahan di sisi server"
    else -> "Kode tidak dikenal"
}
