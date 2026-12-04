package id.ac.itera.laporkampus.ui

import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.ai.AsistenGagal
import id.ac.itera.laporkampus.ai.AsistenPalsu
import id.ac.itera.laporkampus.ai.SaranLaporan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Tiga keadaan utama AsistenViewModel. (Menggantikan jvmTest/AsistenViewModelTest + AsistenGagalTest
 * lama yang menguji hal yang sama; test tambahan ada di AsistenSaranKeFormTest.)
 * delay(1000) di AsistenPalsu berjalan di waktu virtual, jadi advanceUntilIdle() tidak menunggu 1 detik.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AsistenViewModelTest {
    @BeforeTest fun pasangMain() = Dispatchers.setMain(StandardTestDispatcher())
    @AfterTest fun lepasMain() = Dispatchers.resetMain()

    private val deskripsi = "AC di GKU 1 R201 netes ke meja, lantai licin"

    @Test
    fun awalnyaKosong() = runTest {
        // Arrange
        val vm = AsistenViewModel(AsistenPalsu())

        // Act: belum melakukan apa-apa

        // Assert
        assertEquals(AsistenUiState.Kosong, vm.ui.value)
        vm.viewModelScope.cancel()
    }

    @Test
    fun asistenPalsuMenghasilkanSaran() = runTest {
        // Arrange
        val vm = AsistenViewModel(AsistenPalsu())

        // Act
        vm.minta(deskripsi)
        val selamaMenunggu = vm.ui.value
        advanceUntilIdle()

        // Assert
        assertEquals(AsistenUiState.Memuat, selamaMenunggu)
        assertEquals(AsistenUiState.Saran(SaranLaporan("AC", "GKU 1", "Sedang", "data palsu")), vm.ui.value)
        vm.viewModelScope.cancel()
    }

    @Test
    fun asistenGagalMenghasilkanGagal() = runTest {
        // Arrange
        val vm = AsistenViewModel(AsistenGagal())

        // Act (tidak boleh melempar exception)
        vm.minta(deskripsi)
        advanceUntilIdle()

        // Assert
        assertEquals(AsistenUiState.Gagal("Saran AI belum bisa dibuat"), vm.ui.value)
        vm.viewModelScope.cancel()
    }
}
