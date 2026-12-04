package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.itera.laporkampus.model.Laporan

/**
 * Beranda: daftar laporan dari server dengan tiga keadaan (Memuat, Berhasil, Gagal).
 * Tidak tahu soal NavController; navigasi dilakukan lewat lambda.
 */
@Composable
fun DaftarScreen(
    vm: DaftarViewModel,
    bukaDetail: (Laporan) -> Unit,
    bukaForm: () -> Unit,
    bukaLatihan: () -> Unit = {},
    /** Untuk uji keadaan TidakDitemukan di Detail: membuka id yang tidak ada (999). */
    bukaDetailTidakAda: () -> Unit = {},
    /** Membuka demo rute string (P5 3.4). */
    bukaDemoString: () -> Unit = {},
) {
    val state by vm.uiState.collectAsState()
    Column(Modifier.fillMaxSize()) {
        Text("LaporKampus", fontSize = 28.sp, modifier = Modifier.padding(start = 16.dp, top = 16.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(onClick = bukaForm) { Text("Lapor") }
            OutlinedButton(onClick = bukaLatihan) { Text("Latihan") }
            OutlinedButton(onClick = bukaDetailTidakAda) { Text("Buka detail 999") }
            OutlinedButton(onClick = bukaDemoString) { Text("Rute string") }
        }
        // TANTANGAN P6 3.4: setelah menambah DaftarUiState.Kosong, sebelum cabang di bawah ditambah,
        // compiler menolak when ini:
        //   e: DaftarScreen.kt:54:9 'when' expression must be exhaustive. Add the 'Kosong' branch or an 'else' branch.
        // Karena DaftarUiState sealed, compiler tahu semua kemungkinannya dan memaksa setiap
        // keadaan baru ditangani. (Memakai else justru menyembunyikan keadaan baru seperti ini.)
        when (val s = state) {
            DaftarUiState.Memuat -> CircularProgressIndicator(Modifier.padding(16.dp))
            is DaftarUiState.Berhasil -> DaftarKartu(s.laporan, bukaDetail)
            is DaftarUiState.Gagal -> PesanGagal(s.pesan, vm::muat)
            DaftarUiState.Kosong -> Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Belum ada laporan")
                Button(onClick = bukaForm) { Text("Lapor") }
            }
        }
    }
}

@Composable
private fun DaftarKartu(daftar: List<Laporan>, bukaDetail: (Laporan) -> Unit) {
    // Posisi scroll (saveable) ikut disimpan/dipulihkan saat pindah tab dengan pindahTab.
    val posisi = rememberLazyListState()
    Text(
        "Laporan teratas: #${posisi.firstVisibleItemIndex + 1} dari ${daftar.size}",
        color = Color.Gray,
        modifier = Modifier.padding(horizontal = 16.dp),
    )
    LazyColumn(
        state = posisi,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(daftar, key = { it.id }) { laporan ->
            KartuLaporan(laporan, onKlik = { bukaDetail(laporan) })
        }
    }
}
