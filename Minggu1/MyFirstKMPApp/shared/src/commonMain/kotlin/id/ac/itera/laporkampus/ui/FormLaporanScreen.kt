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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.itera.laporkampus.data.PenyediaDb
import id.ac.itera.laporkampus.data.PenyimpanDrafDb

/** testTag tombol Kirim, dipakai UI test (teksnya berubah menjadi "Mengirim" saat proses). */
const val TAG_KIRIM = "tombolKirim"

/**
 * @param selesai dipanggil sekali setelah laporan terkirim, dengan id laporan baru. Layar ini tidak
 * tahu soal navigasi; pemanggil (NavHost) yang memutuskan mau pindah ke mana.
 * @param awal isian awal (misalnya dari saran Asisten). Kosong = pakai draf seperti biasa.
 */
@Composable
fun FormLaporanScreen(
    selesai: (Int) -> Unit,
    awal: RuteForm = RuteForm(),
    vm: FormLaporanViewModel = viewModel { FormLaporanViewModel(PenyimpanDrafDb(PenyediaDb.db.drafQueries), awal = awal) },
) {
    val state by vm.uiState.collectAsState()
    // Navigasi hanya saat BERHASIL terkirim; pesan galat jaringan tetap ditampilkan di form.
    LaunchedEffect(state.pesan) {
        if (state.terkirim) state.idTerkirim?.let(selesai)
    }
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        KolomTeks("Judul", state.judul, vm::ubahJudul, pesanGalat = state.galatJudul)
        KolomTeks("Lokasi", state.lokasi, vm::ubahLokasi)
        // Foto bukti opsional; laporan tetap bisa dikirim tanpa foto.
        TombolFoto(onFoto = vm::aturFoto)
        Text(
            state.ukuranFoto?.let { "Ada foto bukti (${(it + 1023) / 1024} KB)" } ?: "Belum ada foto bukti",
            color = Color.Gray,
        )
        Button(onClick = vm::kirim, enabled = state.bisaKirim, modifier = Modifier.testTag(TAG_KIRIM)) {
            Text(if (state.sedangMengirim) "Mengirim" else "Kirim")
        }
        state.pesan?.let { Text(it, color = if (state.terkirim) Color.Unspecified else Color(0xFFB3261E)) }
    }
}
