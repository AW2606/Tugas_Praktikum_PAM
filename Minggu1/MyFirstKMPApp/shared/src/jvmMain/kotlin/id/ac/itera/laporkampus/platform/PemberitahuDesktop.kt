package id.ac.itera.laporkampus.platform

/** Desktop: cukup dicetak ke konsol (terlihat saat ./gradlew :desktopApp:run). */
class PemberitahuDesktop : Pemberitahu {
    override fun tampilkan(judul: String, isi: String) = println("[Notifikasi] $judul: $isi")
}
