package id.ac.itera.laporkampus.ui

import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.ai.AsistenPalsu
import id.ac.itera.laporkampus.ai.SaranLaporan
import id.ac.itera.laporkampus.data.DrafPalsu
import id.ac.itera.laporkampus.data.SumberLaporanFake
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Test asisten lama (P9 3.1) yang tidak duplikat dengan AsistenViewModelTest. */
@OptIn(ExperimentalCoroutinesApi::class)
class AsistenSaranKeFormTest {
    @BeforeTest fun pasangMain() = Dispatchers.setMain(StandardTestDispatcher())
    @AfterTest fun lepasMain() = Dispatchers.resetMain()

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
        val sumber = SumberLaporanFake()
        val form = FormLaporanViewModel(DrafPalsu(), sumber, awal = rute)
        val s = form.uiState.value
        assertEquals("AC: AC netes ke meja", s.judul)
        assertEquals("GKU 1", s.lokasi)
        assertEquals(5, s.prioritas)
        assertNull(s.pesan, "belum dikirim")
        assertEquals(0, sumber.jumlahKirim)
        form.viewModelScope.cancel()
    }
}
