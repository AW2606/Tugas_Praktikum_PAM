package id.ac.itera.laporkampus.platform

/**
 * Cara aplikasi memberi tahu pengguna (notifikasi). commonMain hanya mengenal interface ini; cara
 * menampilkannya berbeda di setiap platform dan implementasinya disuntikkan dari titik masuk:
 * - Android: PemberitahuAndroid (androidMain, notifikasi sistem lewat NotificationManagerCompat)
 * - desktop: PemberitahuDesktop (jvmMain, cetak ke konsol)
 * - iOS: PemberitahuIos (iosMain, cetak ke konsol)
 * Lihat docs/p8-percobaan.md: kelas seperti android.content.Context tidak bisa dipakai di commonMain.
 */
interface Pemberitahu {
    fun tampilkan(judul: String, isi: String)
}

/** Untuk test dan preview: tidak menampilkan apa pun, hanya mencatat setiap pemberitahuan. */
class PemberitahuPalsu : Pemberitahu {
    val pesan = mutableListOf<String>()

    override fun tampilkan(judul: String, isi: String) {
        pesan += "$judul: $isi"
    }
}
