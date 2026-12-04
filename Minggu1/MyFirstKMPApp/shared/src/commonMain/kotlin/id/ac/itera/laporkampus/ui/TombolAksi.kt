package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun TombolAksi() {
    Column {
        Button(onClick = { println("Kirim laporan diklik") }) {
            Text("Kirim laporan")
        }
        OutlinedButton(onClick = { println("Simpan draf diklik") }) {
            Text("Simpan draf")
        }
        TextButton(onClick = { println("Batal diklik") }) {
            Text("Batal")
        }
    }
}
