package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Pesan kegagalan yang bisa dipakai ulang, dengan tombol untuk mencoba lagi. */
@Composable
fun PesanGagal(pesan: String, onCobaLagi: () -> Unit) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(pesan)
        Button(onClick = onCobaLagi) { Text("Coba lagi") }
    }
}
