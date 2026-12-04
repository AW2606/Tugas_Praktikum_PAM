package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.db.LaporKampusDb

/**
 * Penyedia database sederhana untuk seluruh aplikasi.
 * Setiap platform memanggil pasang(DriverFactory(...)) SEKALI di titik masuknya (MainActivity,
 * main() desktop, MainViewController iOS) sebelum App() digambar; App() sendiri tidak berubah.
 * LaporKampusDb baru dibuat saat pertama kali dipakai, dan hanya satu kali.
 */
object PenyediaDb {
    private var factory: DriverFactory? = null

    fun pasang(driverFactory: DriverFactory) {
        if (factory == null) factory = driverFactory
    }

    val db: LaporKampusDb by lazy {
        val f = checkNotNull(factory) { "Panggil PenyediaDb.pasang(DriverFactory(...)) sebelum memakai database." }
        LaporKampusDb(f.createDriver())
    }
}
