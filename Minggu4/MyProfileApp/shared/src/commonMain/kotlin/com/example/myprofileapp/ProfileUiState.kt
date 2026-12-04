package com.example.myprofileapp

/** Seluruh state layar profil dalam satu objek tak berubah (immutable). */
data class ProfileUiState(
    val name: String = "Adhitya Warman",
    val bio: String = "Mahasiswa Teknik Informatika yang sedang berusaha belajar dengan semangat terkait Pengembangan Aplikasi Mobile, semoga kuat lah ya🥲 .",
    val email: String = "adhitya.124140007@student.itera.ac.id",
    val phone: String = "+6281234567890",
    val location: String = "Way Huwi, Lampung Selatan, Lampung, Indonesia",
    val isDarkMode: Boolean = false,
    val isEditing: Boolean = false,
)
