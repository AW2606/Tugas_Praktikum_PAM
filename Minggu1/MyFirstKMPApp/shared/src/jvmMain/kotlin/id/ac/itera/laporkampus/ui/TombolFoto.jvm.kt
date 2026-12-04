package id.ac.itera.laporkampus.ui

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

/** Desktop tidak punya kamera bawaan yang seragam, jadi foto dipilih dari berkas gambar. */
@Composable
actual fun TombolFoto(onFoto: (ByteArray?) -> Unit) {
    Button(onClick = { pilihGambar()?.let(onFoto) }) { Text("Pilih foto bukti") }
}

private fun pilihGambar(): ByteArray? {
    val dialog = FileDialog(null as Frame?, "Pilih foto bukti", FileDialog.LOAD).apply {
        // file = pola untuk Windows; filenameFilter untuk macOS/Linux.
        file = "*.jpg;*.jpeg;*.png"
        setFilenameFilter { _, nama -> nama.lowercase().run { endsWith(".jpg") || endsWith(".jpeg") || endsWith(".png") } }
        isVisible = true // modal: menunggu sampai pengguna memilih atau membatalkan
    }
    val nama = dialog.file ?: return null
    return File(dialog.directory, nama).readBytes()
}
