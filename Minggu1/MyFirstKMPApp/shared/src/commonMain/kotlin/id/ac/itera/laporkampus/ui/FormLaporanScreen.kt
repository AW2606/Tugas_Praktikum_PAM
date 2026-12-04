package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * @param selesai dipanggil sekali setelah laporan terkirim, dengan id laporan baru. Layar ini tidak
 * tahu soal navigasi; pemanggil (NavHost) yang memutuskan mau pindah ke mana.
 */
@Composable
fun FormLaporanScreen(
    selesai: (Int) -> Unit,
    vm: FormLaporanViewModel = viewModel { FormLaporanViewModel() },
) {
    val state by vm.uiState.collectAsState()
    // Efek samping (navigasi) dijalankan sekali setiap kali pesan berubah menjadi tidak null.
    LaunchedEffect(state.pesan) {
        if (state.pesan != null) state.idTerakhir?.let(selesai)
    }
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        KolomTeks("Judul", state.judul, vm::ubahJudul, pesanGalat = state.galatJudul)
        KolomTeks("Lokasi", state.lokasi, vm::ubahLokasi)
        Button(onClick = vm::kirim, enabled = state.bisaKirim) {
            Text(if (state.sedangMengirim) "Mengirim" else "Kirim")
        }
        state.pesan?.let { Text(it) }
    }
}
