package com.example.myprofileapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import myprofileapp.shared.generated.resources.Foto
import myprofileapp.shared.generated.resources.Res
import org.jetbrains.compose.resources.painterResource

/**
 * Titik masuk utama UI aplikasi "My Profile App".
 * Data profil dibaca dari [ProfileViewModel] (MVVM), lalu diteruskan ke [ProfileCard] atau
 * [EditProfileForm]. Semua event (edit, simpan, batal, dark mode) dikirim kembali ke ViewModel.
 */
@Composable
@Preview
fun App(vm: ProfileViewModel = viewModel { ProfileViewModel() }) {
    val state by vm.uiState.collectAsState()

    // Status dark mode HANYA ada di ViewModel (state.isDarkMode); layar tidak menyimpannya
    // dengan remember, cukup membaca state dan mengirim event toggleDarkMode().
    MaterialTheme(colorScheme = if (state.isDarkMode) darkColorScheme() else lightColorScheme()) {
        // Surface memberi warna latar sesuai tema, supaya seluruh layar ikut gelap/terang
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                // Saklar dark mode
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "Mode gelap", modifier = Modifier.padding(end = 8.dp))
                    Switch(
                        checked = state.isDarkMode,
                        onCheckedChange = { vm.toggleDarkMode() },
                    )
                }

                // Box pembungkus untuk menempatkan kartu profil / form di tengah sisa layar
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    if (state.isEditing) {
                        // Form stateless: nilai turun dari state, perubahan naik ke ViewModel
                        EditProfileForm(
                            name = state.name,
                            bio = state.bio,
                            email = state.email,
                            phone = state.phone,
                            location = state.location,
                            onNameChange = vm::ubahNama,
                            onBioChange = vm::ubahBio,
                            onEmailChange = vm::ubahEmail,
                            onPhoneChange = vm::ubahPhone,
                            onLocationChange = vm::ubahLocation,
                            onSimpan = vm::simpanEdit,
                            onBatal = vm::batalEdit,
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                        )
                    } else {
                        // Memanggil ProfileCard dengan data profil dari ViewModel
                        ProfileCard(
                            name = state.name,
                            bio = state.bio,
                            email = state.email,
                            phone = state.phone,
                            location = state.location,
                            painter = painterResource(Res.drawable.Foto),
                            onFollowClick = {
                                // Callback saat tombol Follow diklik
                            },
                            onEditClick = vm::mulaiEdit,
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                        )
                    }
                }
            }
        }
    }
}
