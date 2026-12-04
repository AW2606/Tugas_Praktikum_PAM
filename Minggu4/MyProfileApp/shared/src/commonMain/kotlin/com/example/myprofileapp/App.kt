package com.example.myprofileapp

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import myprofileapp.shared.generated.resources.Foto
import org.jetbrains.compose.resources.painterResource

import myprofileapp.shared.generated.resources.Res
import myprofileapp.shared.generated.resources.compose_multiplatform

/**
 * Titik masuk utama UI aplikasi "My Profile App".
 * Data profil dibaca dari [ProfileViewModel] (MVVM), lalu diteruskan ke [ProfileCard].
 */
@Composable
@Preview
fun App(vm: ProfileViewModel = viewModel { ProfileViewModel() }) {
    val state by vm.uiState.collectAsState()
    MaterialTheme {
        // Box pembungkus utama untuk menempatkan kartu profil tepat di tengah layar
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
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
