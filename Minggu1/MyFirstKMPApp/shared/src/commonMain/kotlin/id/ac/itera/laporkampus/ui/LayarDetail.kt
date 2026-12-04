package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Layar detail stateless: menggambar salah satu dari tiga keadaan DetailUiState. */
@Composable
fun LayarDetail(state: DetailUiState, kembali: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (state) {
            DetailUiState.Memuat -> CircularProgressIndicator()
            DetailUiState.TidakDitemukan -> Text("Laporan tidak ditemukan", fontSize = 20.sp)
            is DetailUiState.Ada -> {
                val laporan = state.laporan
                Text("#${laporan.id}", color = Color.Gray)
                Text(laporan.judul, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(laporan.lokasi, color = Color.Gray)
                LabelStatus(laporan.status)
            }
        }
        OutlinedButton(onClick = kembali) { Text("Kembali") }
    }
}
