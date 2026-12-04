package id.ac.itera.laporkampus.ui

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Aturan bisaKirim (P4): judul minimal 3 huruf setelah trim, lokasi tidak kosong/spasi, dan tidak
 * sedang mengirim. Test lain untuk state ini (galatJudul, judul < 3 huruf) ada di
 * jvmTest/FormLaporanUiStateTest.kt (paket id.ac.itera.laporkampus).
 */
class FormLaporanUiStateTest {

    @Test
    fun judulDanLokasiTerisiBisaKirim() {
        // Arrange
        val state = FormLaporanUiState(judul = "AC mati", lokasi = "GKU 1")

        // Act
        val hasil = state.bisaKirim

        // Assert
        assertTrue(hasil, "judul dan lokasi terisi harus bisa dikirim")
    }

    @Test
    fun judulKosongTidakBisaKirim() {
        // Arrange
        val state = FormLaporanUiState(judul = "", lokasi = "GKU 1")

        // Act
        val hasil = state.bisaKirim

        // Assert
        assertFalse(hasil, "judul kosong tidak boleh bisa dikirim")
    }

    @Test
    fun judulHanyaSpasiTidakBisaKirim() {
        // Arrange: menjaga bug lama "isNotBlank" — spasi saja bukan judul.
        val state = FormLaporanUiState(judul = "   ", lokasi = "GKU 1")

        // Act
        val hasil = state.bisaKirim

        // Assert
        assertFalse(hasil, "judul yang hanya berisi spasi tidak boleh bisa dikirim")
    }

    @Test
    fun sedangMengirimTidakBisaKirim() {
        // Arrange
        val state = FormLaporanUiState(judul = "AC mati", lokasi = "GKU 1", sedangMengirim = true)

        // Act
        val hasil = state.bisaKirim

        // Assert
        assertFalse(hasil, "saat sedang mengirim, tombol Kirim harus nonaktif")
    }
}
