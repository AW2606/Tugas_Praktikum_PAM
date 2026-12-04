package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Kolom teks STATELESS: tidak punya state sendiri. Nilai turun lewat [value], perubahan naik lewat
 * [onValueChange]; pemanggil yang memutuskan apa yang disimpan.
 */
@Composable
fun KolomTeks(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    pesanGalat: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = pesanGalat != null,
        supportingText = pesanGalat?.let { { Text(it) } },
        modifier = Modifier.fillMaxWidth(),
    )
}
