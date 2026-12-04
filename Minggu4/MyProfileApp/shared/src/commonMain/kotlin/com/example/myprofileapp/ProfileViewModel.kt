package com.example.myprofileapp

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Pemegang state profil. Hanya ViewModel yang boleh menulis ke [_uiState]; layar cukup membaca
 * [uiState] dan memanggil fungsi-fungsi di bawah sebagai event.
 */
class ProfileViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    /** Salinan profil saat mulai edit, untuk dipulihkan kalau pengguna menekan Batal. */
    private var sebelumEdit: ProfileUiState? = null

    fun ubahNama(nilai: String) = _uiState.update { it.copy(name = nilai) }
    fun ubahBio(nilai: String) = _uiState.update { it.copy(bio = nilai) }
    fun ubahEmail(nilai: String) = _uiState.update { it.copy(email = nilai) }
    fun ubahPhone(nilai: String) = _uiState.update { it.copy(phone = nilai) }
    fun ubahLocation(nilai: String) = _uiState.update { it.copy(location = nilai) }

    fun mulaiEdit() {
        sebelumEdit = _uiState.value
        _uiState.update { it.copy(isEditing = true) }
    }

    fun simpanEdit() {
        sebelumEdit = null
        _uiState.update { it.copy(isEditing = false) }
    }

    fun batalEdit() {
        val awal = sebelumEdit
        sebelumEdit = null
        // Kembalikan isian profil, tapi pertahankan pilihan dark mode yang sedang aktif.
        _uiState.update { sekarang ->
            (awal ?: sekarang).copy(isEditing = false, isDarkMode = sekarang.isDarkMode)
        }
    }

    fun toggleDarkMode() = _uiState.update { it.copy(isDarkMode = !it.isDarkMode) }
}
