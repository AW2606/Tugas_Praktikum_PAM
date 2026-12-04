package id.ac.itera.laporkampus.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Versi sederhana: kamera iOS (UIImagePickerController) belum dibuat. */
@Composable
actual fun TombolFoto(onFoto: (ByteArray?) -> Unit) {
    Text("Foto bukti belum didukung di iOS", color = Color.Gray)
}
