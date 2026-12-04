package id.ac.itera.laporkampus.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import id.ac.itera.laporkampus.db.LaporKampusDb
import java.io.File
import java.util.Properties

/**
 * Desktop: database berupa BERKAS, jadi data bertahan setelah aplikasi ditutup.
 * Disimpan di folder home pengguna (~/.laporkampus/laporkampus.db), BUKAN folder proyek, karena
 * alamat relatif "jdbc:sqlite:laporkampus.db" bergantung pada folder kerja saat aplikasi dijalankan
 * (./gradlew :desktopApp:run memakai folder desktopApp/, aplikasi terpaket memakai folder lain),
 * sehingga data bisa "hilang" atau berkas .db ikut masuk ke git.
 */
actual class DriverFactory {
    actual fun createDriver(): SqlDriver {
        val folder = File(System.getProperty("user.home"), ".laporkampus").apply { mkdirs() }
        val berkas = File(folder, "laporkampus.db")
        // Konstruktor dengan Schema: membuat tabel bila berkas baru, atau menjalankan migrasi.
        return JdbcSqliteDriver("jdbc:sqlite:${berkas.absolutePath}", Properties(), LaporKampusDb.Schema)
    }
}
