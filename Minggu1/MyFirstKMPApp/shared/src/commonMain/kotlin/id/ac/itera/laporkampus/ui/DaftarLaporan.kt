package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.model.Laporan

/** Column + verticalScroll: SEMUA kartu dikomposisi sekaligus, walau sebagian besar di luar layar. */
@Composable
fun DaftarPakaiColumn(semua: List<Laporan>) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        semua.forEach { KartuLaporan(it) }
    }
}

/** LazyColumn: hanya kartu yang terlihat (plus sedikit cadangan) yang dikomposisi. */
@Composable
fun DaftarPakaiLazyColumn(semua: List<Laporan>) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(semua, key = { it.id }) { KartuLaporan(it) }
    }
}
