package id.ac.itera.laporkampus

import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.DrafPalsu
import id.ac.itera.laporkampus.data.SumberLaporanFake
import id.ac.itera.laporkampus.ui.FormLaporanViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Sejak P10 2.2, test kirim berhasil/gagal dipindah ke commonTest/ui/FormLaporanViewModelTest.kt
 * (memakai SumberLaporanFake + DrafPalsu). Di sini tersisa test foto bukti (P8 3.1).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FormKirimTest {
    @BeforeTest fun pasangMain() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun lepasMain() = Dispatchers.resetMain()

    @Test
    fun fotoBuktiOpsional() {
        val vm = FormLaporanViewModel(DrafPalsu(), SumberLaporanFake())
        vm.ubahJudul("Kipas berisik")
        vm.ubahLokasi("GKU 3")
        // Tanpa foto pun tombol Kirim aktif.
        assertFalse(vm.uiState.value.adaFotoBukti)
        assertTrue(vm.uiState.value.bisaKirim)
        // Foto dicatat ukurannya saja.
        vm.aturFoto(ByteArray(2048))
        assertTrue(vm.uiState.value.adaFotoBukti)
        assertEquals(2048, vm.uiState.value.ukuranFoto)
        // Setelah terkirim, form (termasuk foto) kembali kosong.
        vm.kirim()
        assertTrue(vm.uiState.value.terkirim)
        assertFalse(vm.uiState.value.adaFotoBukti)
        vm.viewModelScope.cancel()
    }
}
