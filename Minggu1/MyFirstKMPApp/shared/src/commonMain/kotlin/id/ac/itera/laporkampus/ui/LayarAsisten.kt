package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val saranPertanyaan = (1..30).map { "Saran pertanyaan ke-$it: bagaimana melaporkan kerusakan jenis $it?" }

/**
 * Tab Asisten. Isi kolom (rememberSaveable) dan posisi scroll (rememberLazyListState, yang juga
 * saveable) ikut disimpan/dipulihkan oleh pindahTab (saveState/restoreState).
 */
@Composable
fun LayarAsisten() {
    var pertanyaan by rememberSaveable { mutableStateOf("") }
    val posisi = rememberLazyListState()
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Asisten", fontSize = 28.sp)
        KolomTeks("Tanya asisten", pertanyaan, { pertanyaan = it })
        Text("Saran teratas: #${posisi.firstVisibleItemIndex + 1}", color = Color.Gray)
        LazyColumn(state = posisi, contentPadding = PaddingValues(vertical = 8.dp)) {
            items(saranPertanyaan) { Text(it, Modifier.padding(vertical = 8.dp)) }
        }
    }
}
