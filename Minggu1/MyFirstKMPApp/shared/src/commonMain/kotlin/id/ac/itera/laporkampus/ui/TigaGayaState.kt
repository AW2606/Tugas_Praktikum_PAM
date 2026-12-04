package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Tiga cara menulis state yang hasilnya setara. */
@Composable
fun TigaGayaState() {
    // 1) Delegasi `by`: paling ringkas dan paling umum untuk state lokal di dalam composable.
    //    Butuh import getValue/setValue.
    var a by remember { mutableStateOf("") }

    // 2) Objek MutableState langsung: berguna kalau state-nya perlu dioper utuh ke fungsi lain
    //    atau disimpan di properti, dan kalau ingin jelas bahwa ini objek state (.value).
    val b = remember { mutableStateOf("") }

    // 3) Destructuring (nilai, setter): cocok kalau setter-nya mau langsung dioper sebagai lambda
    //    (misalnya onValueChange = setC), mirip gaya useState di React.
    val (c, setC) = remember { mutableStateOf("") }

    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextField(value = a, onValueChange = { a = it }, label = { Text("1) var a by remember") })
        TextField(value = b.value, onValueChange = { b.value = it }, label = { Text("2) val b = remember") })
        TextField(value = c, onValueChange = { setC(it) }, label = { Text("3) val (c, setC) = remember") })
        Text("a = '$a', b = '${b.value}', c = '$c'")
    }
}
