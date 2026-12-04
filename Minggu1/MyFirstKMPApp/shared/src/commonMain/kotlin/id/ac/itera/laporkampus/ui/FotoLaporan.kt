package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.model.Laporan

@Composable
fun FotoAtauKosong(url: String?) {
    Box(
        Modifier.fillMaxSize().background(Color(0xFFEEEEEE)),
        contentAlignment = Alignment.Center,
    ) {
        Text(if (url == null) "Belum ada foto" else "Foto tersedia")
    }
}

/** Anak Box digambar berurutan: foto dulu (bawah), label kemudian (atas) -> label terlihat. */
@Composable
fun FotoLaporan(laporan: Laporan) {
    Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.TopEnd) {
        FotoAtauKosong(laporan.fotoUrl)
        LabelStatus(laporan.status)
    }
}

/** Urutan anak ditukar: label digambar dulu lalu tertutup FotoAtauKosong yang mengisi penuh Box. */
@Composable
fun FotoLaporanTertukar(laporan: Laporan) {
    Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.TopEnd) {
        LabelStatus(laporan.status)
        FotoAtauKosong(laporan.fotoUrl)
    }
}
