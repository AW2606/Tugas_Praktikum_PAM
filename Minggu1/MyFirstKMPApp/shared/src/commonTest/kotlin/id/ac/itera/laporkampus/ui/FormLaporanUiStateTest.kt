package id.ac.itera.laporkampus.ui

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Aturan bisaKirim (P4): judul minimal 3 huruf setelah trim, lokasi tidak kosong/spasi, dan tidak
 * sedang mengirim. Test lain untuk state ini (galatJudul, judul < 3 huruf) ada di
 * jvmTest/FormLaporanUiStateTest.kt (paket id.ac.itera.laporkampus).
 */
/*
 * PERCOBAAN P10 1.3: isNotBlank/trim diganti isNotEmpty
 *
 * bisaKirim diubah SEMENTARA dari
 *     !sedangMengirim && judul.trim().length >= 3 && lokasi.isNotBlank()
 * menjadi
 *     !sedangMengirim && judul.isNotEmpty() && lokasi.isNotEmpty()
 * lalu ./gradlew :shared:jvmTest dijalankan. Hasil persis:
 *
 *   FormLaporanUiStateTest[jvm] > judulKurangDariTigaHurufTidakBisaKirim[jvm] FAILED
 *       java.lang.AssertionError at FormLaporanUiStateTest.kt:36
 *   FormLaporanUiStateTest[jvm] > lokasiKosongAtauSpasiTidakBisaKirim[jvm] FAILED
 *       java.lang.AssertionError at FormLaporanUiStateTest.kt:25
 *   FormLaporanUiStateTest[jvm] > judulHanyaSpasiTidakBisaKirim[jvm] FAILED
 *       java.lang.AssertionError at FormLaporanUiStateTest.kt:47
 *   64 tests completed, 3 failed
 *   > Task :shared:jvmTest FAILED
 *
 * Pesan assertion (dari laporan XML test):
 *   - ui.FormLaporanUiStateTest.judulHanyaSpasiTidakBisaKirim (berkas ini):
 *       java.lang.AssertionError: judul yang hanya berisi spasi tidak boleh bisa dikirim
 *   - FormLaporanUiStateTest.lokasiKosongAtauSpasiTidakBisaKirim (jvmTest, lokasi "   "):
 *       java.lang.AssertionError: Expected value to be false.
 *   - FormLaporanUiStateTest.judulKurangDariTigaHurufTidakBisaKirim (jvmTest, judul " AC "):
 *       java.lang.AssertionError: Expected value to be false.
 *
 * Artinya: isNotEmpty menganggap "   " sebagai isi, jadi form berisi spasi saja bisa terkirim.
 * Tiga test di atas menangkap bug itu. Kode produksi sudah dikembalikan ke versi trim/isNotBlank.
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
