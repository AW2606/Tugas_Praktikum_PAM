package id.ac.itera.laporkampus

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.data.PenyediaDb
import id.ac.itera.laporkampus.platform.PemberitahuDesktop
import id.ac.itera.laporkampus.platform.Pemberitahu
import id.ac.itera.laporkampus.ai.KunciGemini
import org.koin.dsl.module
import java.io.File
import java.util.Properties

fun main() {
    // Sekali saja, sebelum UI dibuat.
    PenyediaDb.pasang(DriverFactory())
    // Modul Koin khusus desktop; dataModule dan uiModule dipasang di App().
    val modulPlatform = module {
        single { DriverFactory() }
        single<Pemberitahu> { PemberitahuDesktop() }
        single { KunciGemini(bacaKunciGemini()) }
    }
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "LaporKampus",
        ) {
            App(modulPlatform)
        }
    }
}

/**
 * Kunci Gemini untuk desktop: variabel lingkungan GEMINI_API_KEY, atau properti GEMINI_API_KEY di
 * local.properties proyek (tidak di-commit). desktopApp:run berjalan di folder desktopApp, jadi
 * local.properties proyek ada di "../". Nilainya tidak pernah dicetak.
 */
private fun bacaKunciGemini(): String {
    System.getenv("GEMINI_API_KEY")?.takeIf { it.isNotBlank() }?.let { return it.trim() }
    val berkas = listOf(File("local.properties"), File("../local.properties")).firstOrNull { it.isFile }
        ?: return ""
    val p = Properties().apply { berkas.inputStream().use { load(it) } }
    return p.getProperty("GEMINI_API_KEY", "").trim()
}
