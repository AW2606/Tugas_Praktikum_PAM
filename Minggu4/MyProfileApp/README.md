# My Profile App — Minggu 4 (State & MVVM)

Lanjutan aplikasi profil Minggu 3, dibangun dengan **Kotlin Multiplatform** dan **Compose Multiplatform**
(target Android dan iOS). Di minggu ini tampilan profil tidak lagi memakai data yang ditulis langsung di
UI: semua state disimpan di ViewModel, form edit dibuat stateless, dan tema gelap/terang diatur dari
ViewModel.

---

## ✨ Fitur

### 1. Arsitektur MVVM
- **`ProfileUiState`** (`ProfileUiState.kt`): data class tak berubah berisi `name`, `bio`, `email`,
  `phone`, `location`, `isDarkMode`, dan `isEditing`. Nilai awalnya adalah data profil Minggu 3.
- **`ProfileViewModel`** (`ProfileViewModel.kt`): menyimpan state di `MutableStateFlow` yang **private**
  dan membukanya sebagai `StateFlow` publik (`uiState`). Fungsi yang tersedia:
  - `ubahNama`, `ubahBio`, `ubahEmail`, `ubahPhone`, `ubahLocation`
  - `mulaiEdit`, `simpanEdit`, `batalEdit` (Batal mengembalikan data sebelum edit)
  - `toggleDarkMode`
- **`App`** membaca state dengan `vm.uiState.collectAsState()` lalu meneruskannya ke `ProfileCard`.

### 2. State hoisting (edit profil)
- **`EditProfileForm`** (`EditProfileForm.kt`) bersifat **stateless**: hanya menerima nilai dan lambda
  `onNameChange`, `onBioChange`, `onEmailChange`, `onPhoneChange`, `onLocationChange`, `onSimpan`, `onBatal`.
- Kelima isian memakai satu komponen yang sama, **`ProfileTextField`**.
- Tombol **Edit Profil** di `ProfileCard` membuka form; **Simpan** menyimpan perubahan lewat ViewModel,
  **Batal** membuang perubahan.

```
ProfileViewModel ──uiState (turun)──▶ App ──nilai (turun)──▶ EditProfileForm / ProfileCard
        ▲                                                            │
        └───────────── ubahXxx / simpanEdit / batalEdit (naik) ──────┘
```

### 3. Dark mode
- `MaterialTheme(colorScheme = if (state.isDarkMode) darkColorScheme() else lightColorScheme())`.
- Status dark mode **hanya** disimpan di ViewModel (`isDarkMode`); layar tidak menyimpannya dengan
  `remember`. Saklar **Mode gelap** di kanan atas memanggil `vm.toggleDarkMode()`.

### Komponen dari Minggu 3 (masih dipakai)
`ProfileHeader`, `InfoItem`, dan `ProfileCard` di `ProfileComponents.kt`. `ProfileCard` sekarang
mendapat parameter `onEditClick` dan tombol **Edit Profil**.

---

## 📷 Tangkapan Layar

| Mode terang | Mode gelap | Form edit |
|---|---|---|
| _(tambahkan tangkapan layar mode terang)_ | _(tambahkan tangkapan layar mode gelap)_ | _(tambahkan tangkapan layar form edit)_ |

<!-- Contoh: ![Mode terang](docs/mode-terang.png) -->

---

## 🚀 Cara Menjalankan

Buka folder `Minggu4/MyProfileApp` di Android Studio. Kalau SDK Android belum terdeteksi, buat
`local.properties` berisi `sdk.dir=<lokasi Android SDK>`.

### Android
```bash
./gradlew :androidApp:assembleDebug
```
Atau pilih run configuration `androidApp` lalu tekan **Run**.

### iOS
Buka `iosApp/iosApp.xcodeproj` di Xcode (macOS) lalu jalankan.

### Test
```bash
./gradlew :shared:testAndroidHostTest
```
Menjalankan `ProfileViewModelTest` (data awal, ubah lalu simpan, batal, toggle dark mode).
