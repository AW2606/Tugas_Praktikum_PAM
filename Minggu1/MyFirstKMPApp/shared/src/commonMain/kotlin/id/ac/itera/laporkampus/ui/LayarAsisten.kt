package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.ui.Alignment
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.itera.laporkampus.ai.SaranLaporan

/**
 * Tab Asisten: pelapor menulis deskripsi bebas, AI menyarankan kategori/gedung/urgensi.
 * Saran hanya USULAN: semua nilai bisa diubah, dan "Pakai" hanya mengisi form laporan (tidak mengirim).
 *
 * @param pakai dipanggil dengan deskripsi dan saran yang sudah (mungkin) diedit pengguna.
 * @param modePalsu true bila kunci Gemini tidak tersedia dan AsistenPalsu yang dipakai.
 * @param ubahSimulasiGagal bila tidak null, tampil saklar debug "Simulasi gagal" (AsistenGagal).
 */
@Composable
fun LayarAsisten(
    vm: AsistenViewModel,
    pakai: (deskripsi: String, saran: SaranLaporan) -> Unit,
    modePalsu: Boolean = false,
    simulasiGagal: Boolean = false,
    ubahSimulasiGagal: ((Boolean) -> Unit)? = null,
) {
    val state by vm.ui.collectAsState()
    // rememberSaveable: deskripsi tetap ada saat pindah tab, rotasi, dan saat saran gagal.
    var deskripsi by rememberSaveable { mutableStateOf("") }
    val memuat = state == AsistenUiState.Memuat

    Column(
        Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Asisten", fontSize = 28.sp)
        if (modePalsu) Text("mode palsu (kunci Gemini tidak tersedia)", color = Color.Gray, fontSize = 12.sp)
        Text("Ceritakan kerusakannya, asisten menyarankan kategori, gedung, dan urgensi.", color = Color.Gray)
        if (ubahSimulasiGagal != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = simulasiGagal, onCheckedChange = ubahSimulasiGagal)
                Text("  Simulasi gagal (debug)", color = Color.Gray, fontSize = 12.sp)
            }
        }
        KolomTeks("Deskripsi kerusakan", deskripsi, { deskripsi = it })
        Button(onClick = { vm.minta(deskripsi) }, enabled = !memuat && deskripsi.isNotBlank()) {
            Text("Minta saran")
        }
        when (val s = state) {
            AsistenUiState.Kosong -> Unit
            AsistenUiState.Memuat -> CircularProgressIndicator()
            is AsistenUiState.Gagal -> Text(s.pesan, color = Color(0xFFB3261E))
            is AsistenUiState.Saran -> KartuSaran(
                saran = s.isi,
                abaikan = vm::abaikan,
                pakai = { pakai(deskripsi, it) },
            )
        }
    }
}

@Composable
private fun KartuSaran(saran: SaranLaporan, abaikan: () -> Unit, pakai: (SaranLaporan) -> Unit) {
    // Salinan yang bisa diedit; di-reset bila saran baru datang.
    var kategori by remember(saran) { mutableStateOf(saran.kategori) }
    var gedung by remember(saran) { mutableStateOf(saran.gedung) }
    var urgensi by remember(saran) { mutableStateOf(saran.urgensi) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Saran AI", fontWeight = FontWeight.Bold)
            Text("Periksa dulu; nilai di bawah boleh diubah.", color = Color.Gray, fontSize = 12.sp)
            KolomTeks("Kategori", kategori, { kategori = it })
            KolomTeks("Gedung", gedung, { gedung = it })
            KolomTeks("Urgensi", urgensi, { urgensi = it })
            if (saran.alasan.isNotBlank()) Text("Alasan: ${saran.alasan}", color = Color.Gray)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = abaikan) { Text("Abaikan") }
                Button(onClick = { pakai(SaranLaporan(kategori, gedung, urgensi, saran.alasan)) }) { Text("Pakai") }
            }
        }
    }
}

/** Isi form dari saran: judul = kategori + deskripsi (maks. 40 huruf seperti form), lokasi = gedung. */
fun SaranLaporan.keRuteForm(deskripsi: String) = RuteForm(
    judul = "$kategori: ${deskripsi.trim()}".take(40),
    lokasi = gedung,
    prioritas = when (urgensi) { "Tinggi" -> 5; "Rendah" -> 1; else -> 3 },
)
