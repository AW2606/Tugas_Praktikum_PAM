package com.example.myprofileapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Satu kolom teks STATELESS yang dipakai ulang untuk semua isian profil.
 * Nilai turun lewat [value], perubahan naik lewat [onValueChange].
 */
@Composable
fun ProfileTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        modifier = modifier.fillMaxWidth(),
    )
}

/**
 * Form edit profil yang STATELESS: tidak punya remember/state sendiri. Semua nilai diterima dari
 * pemanggil (App, yang membacanya dari ProfileViewModel) dan setiap perubahan dilaporkan lewat
 * lambda onXxxChange. Tombol Simpan/Batal juga hanya mengirim event ke atas.
 */
@Composable
fun EditProfileForm(
    name: String,
    bio: String,
    email: String,
    phone: String,
    location: String,
    onNameChange: (String) -> Unit,
    onBioChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onSimpan: () -> Unit,
    onBatal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = "Edit Profil", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            ProfileTextField("Nama", name, onNameChange)
            ProfileTextField("Bio", bio, onBioChange, singleLine = false)
            ProfileTextField("Email", email, onEmailChange)
            ProfileTextField("Phone", phone, onPhoneChange)
            ProfileTextField("Location", location, onLocationChange)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(onClick = onBatal, modifier = Modifier.weight(1f)) { Text("Batal") }
                Button(onClick = onSimpan, modifier = Modifier.weight(1f)) { Text("Simpan") }
            }
        }
    }
}
