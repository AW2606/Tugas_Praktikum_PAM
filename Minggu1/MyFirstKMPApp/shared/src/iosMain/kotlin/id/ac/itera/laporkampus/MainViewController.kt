package id.ac.itera.laporkampus

import androidx.compose.ui.window.ComposeUIViewController
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.platform.PemberitahuIos
import id.ac.itera.laporkampus.platform.Pemberitahu
import org.koin.dsl.module

fun MainViewController() = run {
    // Modul Koin khusus iOS (kunci Gemini belum disediakan -> AsistenPalsu).
    val modulPlatform = module {
        single { DriverFactory() }
        single<Pemberitahu> { PemberitahuIos() }
    }
    ComposeUIViewController { App(modulPlatform) }
}
