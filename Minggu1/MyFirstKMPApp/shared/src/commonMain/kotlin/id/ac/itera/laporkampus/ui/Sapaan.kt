package id.ac.itera.laporkampus.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp

@Composable
fun SapaanPelapor(nama: String) {
    Text(text = "Halo, $nama", fontSize = 24.sp)
}

// Tanpa @Composable, compiler menolak dengan error:
// "Functions which invoke @Composable functions must be marked with the @Composable annotation"
// dan "@Composable invocations can only happen from the context of a @Composable function".
// Penyebab: fungsi composable hanya boleh dipanggil dari fungsi @Composable lain, karena compiler
// Compose menyisipkan parameter Composer tersembunyi yang hanya tersedia di konteks composable.
@Composable
fun tampilkanSapaan() {
    SapaanPelapor("Adhitya")
}
