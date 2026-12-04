package id.ac.itera.laporkampus.ui

import androidx.compose.runtime.Composable

/**
 * Tombol untuk mengambil foto bukti. Cara mendapatkan foto berbeda per platform, jadi hanya
 * deklarasinya yang ada di commonMain:
 * - Android (androidMain): kamera lewat TakePicturePreview, setelah izin CAMERA diminta.
 * - desktop (jvmMain): memilih berkas gambar dengan java.awt.FileDialog.
 * - iOS (iosMain): belum didukung, hanya menampilkan teks.
 *
 * @param onFoto dipanggil dengan isi foto (JPEG/berkas gambar) setelah pengguna mendapat foto.
 * Membatalkan kamera/dialog tidak memanggil onFoto, supaya foto sebelumnya tidak hilang.
 */
@Composable
expect fun TombolFoto(onFoto: (ByteArray?) -> Unit)
