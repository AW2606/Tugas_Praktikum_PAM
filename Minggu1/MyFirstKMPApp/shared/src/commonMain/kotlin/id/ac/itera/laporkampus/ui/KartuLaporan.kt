package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.model.Laporan

/** Penghitung sederhana: berapa kali KartuLaporan benar-benar dikomposisi (digambar). */
var jumlahKartuDigambar = 0

@Composable
fun KartuLaporan(
    laporan: Laporan,
    ringkas: Boolean = false,
    onKlik: () -> Unit = {},
) {
    jumlahKartuDigambar++
    println("Gambar kartu #${laporan.id} (total digambar: $jumlahKartuDigambar)")
    Card(
        Modifier.fillMaxWidth().clickable { onKlik() },
        elevation = CardDefaults.cardElevation(2.dp),
    ) {
        Row(Modifier.padding(16.dp)) {
            Column(Modifier.weight(1f)) {
                Text(laporan.judul, fontWeight = FontWeight.Bold)
                if (!ringkas) Text(laporan.lokasi, color = Color.Gray)
            }
            LabelStatus(laporan.status)
        }
    }
}
