package id.ac.itera.laporkampus

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.data.PenyediaDb
import id.ac.itera.laporkampus.platform.PemberitahuDesktop

fun main() {
    // Sekali saja, sebelum UI dibuat.
    PenyediaDb.pasang(DriverFactory())
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "LaporKampus",
        ) {
            App(pemberitahu = PemberitahuDesktop())
        }
    }
}
