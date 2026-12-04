package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * KESALAHAN UMUM: kelihatannya stateless (menerima value + onValueChange), tetapi diam-diam
 * menyimpan SALINAN sendiri di `isi`. remember { mutableStateOf(value) } hanya memakai [value]
 * pada komposisi pertama; perubahan value dari induk (misalnya dikosongkan) diabaikan.
 * Akibatnya ada DUA sumber kebenaran: state induk dan `isi` di sini, dan keduanya bisa berbeda.
 */
@Composable
fun KolomTeksSalah(label: String, value: String, onValueChange: (String) -> Unit) {
    var isi by remember { mutableStateOf(value) }
    OutlinedTextField(
        value = isi,
        onValueChange = {
            isi = it
            onValueChange(it)
        },
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
    )
}

/**
 * Isi kedua kolom lalu tekan Kosongkan: state induk (pratinjau) menjadi kosong, tetapi kolom
 * masih menampilkan teks lama karena yang digambar adalah salinan `isi` di KolomTeksSalah.
 * Perbaikannya: buang salinan, tampilkan langsung `value` dari induk seperti KolomTeks.
 */
@Composable
fun FormKesalahanUmum() {
    var judul by remember { mutableStateOf("") }
    var lokasi by remember { mutableStateOf("") }
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        KolomTeksSalah("Judul", judul, { judul = it })
        KolomTeksSalah("Lokasi", lokasi, { lokasi = it })
        Text("$judul di $lokasi")
        Button(onClick = { judul = ""; lokasi = "" }) { Text("Kosongkan") }
    }
}

/** Layar "Kesalahan": versi salah (KolomTeksSalah) di kiri, versi benar (KolomTeks) di kanan. */
@Composable
fun LayarKesalahan() {
    Row(Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            Text("SALAH: KolomTeksSalah", Modifier.padding(start = 16.dp, top = 16.dp), color = Color(0xFFB3261E), fontWeight = FontWeight.Bold)
            FormKesalahanUmum()
        }
        Column(Modifier.weight(1f)) {
            Text("BENAR: KolomTeks", Modifier.padding(start = 16.dp, top = 16.dp), color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
            FormLaporan()
        }
    }
}
