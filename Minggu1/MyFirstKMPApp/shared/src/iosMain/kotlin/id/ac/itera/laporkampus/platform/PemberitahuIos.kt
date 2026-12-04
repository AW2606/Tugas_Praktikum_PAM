package id.ac.itera.laporkampus.platform

/** iOS: versi sederhana yang mencetak ke konsol Xcode (notifikasi lokal iOS belum dibuat). */
class PemberitahuIos : Pemberitahu {
    override fun tampilkan(judul: String, isi: String) = println("[Notifikasi] $judul: $isi")
}
