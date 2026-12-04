package id.ac.itera.laporkampus

import androidx.compose.ui.window.ComposeUIViewController
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.data.PenyediaDb
import id.ac.itera.laporkampus.platform.PemberitahuIos

fun MainViewController() = run {
    // Sekali saja, sebelum UI dibuat.
    PenyediaDb.pasang(DriverFactory())
    val pemberitahu = PemberitahuIos()
    ComposeUIViewController { App(pemberitahu) }
}
