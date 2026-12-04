package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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
fun LayarDetail(
    state: DetailUiState,
    kembali: () -> Unit,
    tandaiDiproses: () -> Unit = {},
    tandaiSelesai: () -> Unit = {},
) {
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
                // Tombol hanya mengirim event; label di atas berubah sendiri karena uiState
                // diturunkan dari PenyimpananLaporan.daftar yang baru saja diperbarui.
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = tandaiDiproses) { Text("Tandai Diproses") }
                    Button(onClick = tandaiSelesai) { Text("Tandai Selesai") }
                }
            }
        }
        OutlinedButton(onClick = kembali) { Text("Kembali") }
    }
}
