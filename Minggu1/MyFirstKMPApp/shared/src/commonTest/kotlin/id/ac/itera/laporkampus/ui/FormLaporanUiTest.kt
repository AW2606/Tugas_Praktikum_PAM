package id.ac.itera.laporkampus.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import id.ac.itera.laporkampus.data.DrafPalsu
import id.ac.itera.laporkampus.data.SumberLaporanFake
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * UI test multiplatform (compose ui-test). Di proyek ini dijalankan oleh ./gradlew :shared:jvmTest
 * (desktop). ViewModel diberi fake supaya tidak menyentuh jaringan maupun database.
 * Memakai runComposeUiTest versi v2 (yang lama deprecated di Compose 1.13; v2 memakai
 * StandardTestDispatcher seperti test ViewModel kita).
 */
@OptIn(ExperimentalTestApi::class)
class FormLaporanUiTest {

    @Test
    fun kirimAktifSetelahJudulDanLokasiDiisi() = runComposeUiTest {
        // Arrange
        val sumber = SumberLaporanFake()
        val vm = FormLaporanViewModel(DrafPalsu(), sumber)
        setContent { FormLaporanScreen(selesai = {}, vm = vm) }

        // Assert: form kosong -> Kirim nonaktif
        onNodeWithTag(TAG_KIRIM).assertIsNotEnabled()

        // Act
        onNodeWithText("Judul").performTextInput("AC mati")
        onNodeWithText("Lokasi").performTextInput("GKU 1")

        // Assert
        onNodeWithTag(TAG_KIRIM).assertIsEnabled()
        onNodeWithText("Kirim").assertIsEnabled()
        assertEquals("AC mati", vm.uiState.value.judul)
        assertEquals(0, sumber.jumlahKirim, "belum ditekan, belum terkirim")
    }
}
