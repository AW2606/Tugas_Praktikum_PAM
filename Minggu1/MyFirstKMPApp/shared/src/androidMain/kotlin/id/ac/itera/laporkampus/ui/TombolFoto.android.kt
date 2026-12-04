package id.ac.itera.laporkampus.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import java.io.ByteArrayOutputStream

/** Hasil terakhir permintaan izin kamera. */
private enum class Penolakan { Tidak, Sekali, Permanen }

/*
 * CARA MENGUJI ULANG DIALOG IZIN (setelah "ditolak permanen", Android tidak menampilkan dialog lagi):
 * - Settings > Apps > LaporKampus > Storage > Clear data, atau
 * - adb shell pm clear id.ac.itera.laporkampus        (applicationId di androidApp/build.gradle.kts), atau
 * - uninstall aplikasi lalu pasang lagi (./gradlew :androidApp:installDebug).
 * Untuk mencabut izin saja tanpa menghapus data:
 *   adb shell pm revoke id.ac.itera.laporkampus android.permission.CAMERA
 *
 * Urutan di Android 11+: tolak pertama -> "Sekali" (rationale true, boleh minta lagi);
 * tolak kedua -> "Permanen" (rationale false, dialog tidak muncul lagi, harus lewat Pengaturan).
 */
@Composable
actual fun TombolFoto(onFoto: (ByteArray?) -> Unit) {
    val context = LocalContext.current
    var penolakan by remember { mutableStateOf(Penolakan.Tidak) }

    // Kamera: hasilnya Bitmap kecil (pratinjau), atau null bila pengguna membatalkan.
    val kamera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        bitmap?.let { onFoto(it.keJpeg()) }
    }
    // Izin CAMERA wajib diminta saat berjalan, karena manifest mendeklarasikannya.
    val izin = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { boleh ->
        penolakan = when {
            boleh -> Penolakan.Tidak
            // true  = baru ditolak sekali: sistem masih mau menampilkan dialog, jelaskan alasannya.
            // false = sesudah menolak = "jangan tanya lagi" / ditolak permanen.
            context.cariActivity()?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA)
            } == true -> Penolakan.Sekali
            else -> Penolakan.Permanen
        }
        if (boleh) kamera.launch(null)
    }

    Column {
        Button(onClick = { izin.launch(Manifest.permission.CAMERA) }) { Text("Ambil foto bukti") }
        when (penolakan) {
            Penolakan.Tidak -> Unit
            Penolakan.Sekali -> {
                Text("Foto membantu petugas melihat kerusakan. Tekan \"Ambil foto bukti\" lagi untuk mengizinkan kamera.")
                Text("Tanpa foto, laporan tetap terkirim.")
            }
            Penolakan.Permanen -> {
                Text("Izin kamera ditolak permanen. Aktifkan lewat Pengaturan bila ingin melampirkan foto.")
                Text("Tanpa foto, laporan tetap terkirim.")
                OutlinedButton(onClick = { context.bukaPengaturanAplikasi() }) { Text("Buka Pengaturan") }
            }
        }
    }
}

/** LocalContext bisa berupa ContextWrapper di atas Activity; telusuri sampai ketemu Activity-nya. */
private tailrec fun Context.cariActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.cariActivity()
    else -> null
}

/** Halaman "Info aplikasi" LaporKampus, tempat izin kamera bisa diaktifkan lagi. */
private fun Context.bukaPengaturanAplikasi() {
    startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )
}

private fun Bitmap.keJpeg(): ByteArray =
    ByteArrayOutputStream().also { compress(Bitmap.CompressFormat.JPEG, 85, it) }.toByteArray()
