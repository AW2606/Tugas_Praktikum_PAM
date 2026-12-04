package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.data.DrafPalsu
import id.ac.itera.laporkampus.data.SumberLaporanFake
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.ai.AsistenGagal
import id.ac.itera.laporkampus.ai.AsistenPalsu
import id.ac.itera.laporkampus.ai.SaranLaporan
import id.ac.itera.laporkampus.ui.AsistenUiState
import id.ac.itera.laporkampus.ui.AsistenViewModel
import id.ac.itera.laporkampus.ui.FormLaporanViewModel
import id.ac.itera.laporkampus.ui.keRuteForm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** runTest memakai penjadwal Dispatchers.Main uji, jadi delay(1000) AsistenPalsu bisa dimajukan. */
@OptIn(ExperimentalCoroutinesApi::class)
class AsistenViewModelTest {
    @BeforeTest fun pasangMain() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun lepasMain() = Dispatchers.resetMain()

    @Test
    fun kosongLaluMemuatLaluSaran() = runTest {
        val vm = AsistenViewModel(AsistenPalsu())
        val urutan = mutableListOf(vm.ui.value)
        assertEquals(AsistenUiState.Kosong, vm.ui.value)

        vm.minta("AC di GKU 1 R201 netes ke meja, lantai licin")
        urutan += vm.ui.value
        assertEquals(AsistenUiState.Memuat, vm.ui.value)

        advanceTimeBy(999); runCurrent()
        assertEquals(AsistenUiState.Memuat, vm.ui.value, "belum 1 detik")

        advanceTimeBy(2); runCurrent()
        urutan += vm.ui.value
        assertEquals(AsistenUiState.Saran(SaranLaporan("AC", "GKU 1", "Sedang", "data palsu")), vm.ui.value)
        println("Urutan keadaan: $urutan")

        vm.abaikan()
        assertEquals(AsistenUiState.Kosong, vm.ui.value)
        vm.viewModelScope.cancel()
    }

    @Test
    fun deskripsiKosongTidakMemanggilAsisten() = runTest {
        val vm = AsistenViewModel(AsistenPalsu())
        vm.minta("   ")
        assertEquals(AsistenUiState.Kosong, vm.ui.value)
        vm.viewModelScope.cancel()
    }

    @Test
    fun pakaiMengisiFormTanpaMengirim() = runTest {
        val rute = SaranLaporan("AC", "GKU 1", "Tinggi").keRuteForm("AC netes ke meja")
        val form = FormLaporanViewModel(DrafPalsu(), SumberLaporanFake(), awal = rute)
        val s = form.uiState.value
        assertEquals("AC: AC netes ke meja", s.judul)
        assertEquals("GKU 1", s.lokasi)
        assertEquals(5, s.prioritas)
        assertEquals(null, s.pesan, "belum dikirim")
        form.viewModelScope.cancel()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AsistenGagalTest {
    @BeforeTest fun pasangMain() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun lepasMain() = Dispatchers.resetMain()

    @Test
    fun asistenGagalBerakhirDiGagalTanpaException() = runTest {
        val vm = AsistenViewModel(AsistenGagal())
        vm.minta("AC di GKU 1 R201 netes ke meja, lantai licin")
        runCurrent()
        println("Keadaan akhir: ${vm.ui.value}")
        assertEquals(AsistenUiState.Gagal("Saran AI belum bisa dibuat"), vm.ui.value)
        // Bisa langsung minta lagi; tidak macet di Memuat.
        vm.abaikan()
        assertEquals(AsistenUiState.Kosong, vm.ui.value)
        vm.viewModelScope.cancel()
    }
}
