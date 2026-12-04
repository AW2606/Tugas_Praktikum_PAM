package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * SALAH: judul hanya variabel lokal biasa. Mengubahnya tidak memicu recomposition, dan setiap
 * recomposition membuatnya ulang menjadi "". Kolom tetap kosong dan hitungan tetap 0.
 */
@Composable
fun FormLaporanVariabelBiasa() {
    var judul = ""
    Column(Modifier.padding(16.dp)) {
        TextField(
            value = judul,
            onValueChange = {
                println(it)
                judul = it
            },
            label = { Text("Judul") },
        )
        Text("${judul.length} dari 40 karakter")
    }
}
