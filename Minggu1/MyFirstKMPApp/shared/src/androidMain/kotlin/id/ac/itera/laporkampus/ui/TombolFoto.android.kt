package id.ac.itera.laporkampus.ui

import android.Manifest
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.io.ByteArrayOutputStream

@Composable
actual fun TombolFoto(onFoto: (ByteArray?) -> Unit) {
    var ditolak by remember { mutableStateOf(false) }

    // Kamera: hasilnya Bitmap kecil (pratinjau), atau null bila pengguna membatalkan.
    val kamera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        bitmap?.let { onFoto(it.keJpeg()) }
    }
    // Izin CAMERA wajib diminta saat berjalan, karena manifest mendeklarasikannya.
    val izin = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { boleh ->
        ditolak = !boleh
        if (boleh) kamera.launch(null)
    }

    Column {
        Button(onClick = { izin.launch(Manifest.permission.CAMERA) }) { Text("Ambil foto bukti") }
        if (ditolak) Text("Tanpa foto, laporan tetap terkirim.")
    }
}

private fun Bitmap.keJpeg(): ByteArray =
    ByteArrayOutputStream().also { compress(Bitmap.CompressFormat.JPEG, 85, it) }.toByteArray()
