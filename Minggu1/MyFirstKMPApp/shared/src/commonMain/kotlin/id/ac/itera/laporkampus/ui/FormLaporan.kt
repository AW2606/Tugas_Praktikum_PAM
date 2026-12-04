package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * SALAH: judul hanya variabel lokal biasa. Mengubahnya tidak memicu recomposition, dan setiap
 * recomposition membuatnya ulang menjadi "". Kolom tetap kosong dan hitungan tetap 0.
 */
@Composable
fun FormLaporanVariabelBiasa() {
    var judul = ""
    Column(Modifier.padding(16.dp)) {
        TextField(
            value = judul,
            onValueChange = {
                println(it)
                judul = it
            },
            label = { Text("Judul") },
        )
        Text("${judul.length} dari 40 karakter")
    }
}

/**
 * BENAR: state disimpan dengan remember { mutableStateOf("") }, jadi bertahan antar-recomposition.
 * FormLaporan adalah pemilik state; KolomTeks hanya menerima nilai dan melaporkan perubahan.
 */
@Composable
fun FormLaporan() {
    var judul by remember { mutableStateOf("") }
    var lokasi by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        KolomTeks("Judul", judul, { judul = it })
        KolomTeks("Lokasi", lokasi, { lokasi = it })
        KolomTeks("Deskripsi", deskripsi, { deskripsi = it })
        Text("${judul.length} dari 40 karakter")
        Text("$judul di $lokasi")
        Button(onClick = { judul = ""; lokasi = ""; deskripsi = "" }) { Text("Kosongkan") }
    }
}

/**
 * SALAH: mutableStateOf TANPA remember. Menulis judul memang memicu recomposition, tetapi saat
 * recomposition baris ini dijalankan lagi dan membuat state BARU berisi "", sehingga ketikan
 * langsung hilang. IDE (lint Compose "UnrememberedMutableState") biasanya memberi peringatan
 * "Creating a state object during composition without using remember".
 */
@Composable
fun FormLaporanTanpaRemember() {
    var judul by mutableStateOf("")
    Column(Modifier.padding(16.dp)) {
        TextField(
            value = judul,
            onValueChange = {
                println("tanpa remember: $it")
                judul = it
            },
            label = { Text("Judul (tanpa remember)") },
        )
        Text("${judul.length} dari 40 karakter")
    }
}

/**
 * remember lawan rememberSaveable. Di Android, memutar layar membuat ulang Activity (MainActivity
 * tidak memakai android:configChanges), sehingga seluruh komposisi dibuang:
 * - "Judul (remember)" HILANG, karena remember hanya bertahan selama composable masih di komposisi.
 * - "Lokasi (rememberSaveable)" TETAP, karena nilainya disimpan ke saved instance state (Bundle)
 *   lalu dipulihkan setelah Activity dibuat ulang.
 */
@Composable
fun FormRotasi() {
    var judul by remember { mutableStateOf("") }
    var lokasi by rememberSaveable { mutableStateOf("") }
    Column(Modifier.padding(16.dp)) {
        TextField(value = judul, onValueChange = { judul = it }, label = { Text("Judul (remember)") })
        TextField(
            value = lokasi,
            onValueChange = { lokasi = it },
            label = { Text("Lokasi (rememberSaveable)") },
        )
        Text("Isi keduanya, lalu putar layar di Android.")
    }
}
