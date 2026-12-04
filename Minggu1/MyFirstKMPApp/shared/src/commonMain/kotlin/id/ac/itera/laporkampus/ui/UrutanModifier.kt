package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val kuning = Color(0xFFF6EDCF)

// Border tipis dipasang PALING LUAR supaya batas total setiap composable terlihat.
private val batas = Modifier.border(1.dp, Color.Gray)

@Composable
fun UrutanModifier() {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("padding(16) -> background -> padding(8)", fontSize = 12.sp, color = Color.Gray)
        // Margin luar 16dp tanpa warna, lalu latar kuning, lalu jarak dalam 8dp di atas kuning.
        Text("Diproses", batas.padding(16.dp).background(kuning).padding(8.dp))

        Text("background -> padding(16)", fontSize = 12.sp, color = Color.Gray)
        // Latar menutupi seluruh area, padding 16dp ikut berwarna kuning.
        Text("Diproses", batas.background(kuning).padding(16.dp))

        Text("padding(16) -> background", fontSize = 12.sp, color = Color.Gray)
        // Padding 16dp di luar tetap transparan; kuning hanya sebesar teks.
        Text("Diproses", batas.padding(16.dp).background(kuning))
    }
}
