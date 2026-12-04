package id.ac.itera.laporkampus

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.ui.SapaanPelapor
import id.ac.itera.laporkampus.ui.TombolAksi
import id.ac.itera.laporkampus.ui.tampilkanSapaan

@Composable
@Preview
fun App() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .safeContentPadding()
                .fillMaxSize()
                .padding(16.dp),
        ) {
            SapaanPelapor("Adhitya")
            tampilkanSapaan()
            TombolAksi()
        }
    }
}
