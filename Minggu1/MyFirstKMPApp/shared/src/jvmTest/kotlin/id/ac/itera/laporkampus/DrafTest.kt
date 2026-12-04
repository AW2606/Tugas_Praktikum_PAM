package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.data.PenyimpanDrafDb
import id.ac.itera.laporkampus.data.SumberLaporanFake
import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.ui.FormLaporanViewModel
import id.ac.itera.laporkampus.ui.PESAN_TERKIRIM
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
import kotlin.test.assertNull

/** runTest memakai penjadwal milik Dispatchers.Main uji, jadi advanceTimeBy menggerakkan debounce. */
@OptIn(ExperimentalCoroutinesApi::class)
class DrafTest {
    @BeforeTest fun pasangMain() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun lepasMain() = Dispatchers.resetMain()

    @Test
    fun drafTersimpanSetelahMengubahJudul() = runTest {
        val q = dbUji().drafQueries
        val vm = FormLaporanViewModel(PenyimpanDrafDb(q), SumberLaporanFake())
        vm.ubahJudul("Kipas berisik")
        vm.ubahLokasi("GKU 3")

        advanceTimeBy(300); runCurrent()
        assertNull(q.ambilDraf().executeAsOneOrNull(), "belum 500 ms: belum disimpan")

        advanceTimeBy(300); runCurrent()
        val d = q.ambilDraf().executeAsOneOrNull()
        assertEquals("Kipas berisik", d?.judul)
        assertEquals("GKU 3", d?.lokasi)
        vm.viewModelScope.cancel()
    }

    @Test
    fun drafDipulihkanSaatFormDibukaLagi() = runTest {
        val q = dbUji().drafQueries
        q.simpanDraf("AC bocor", "GKU 2")
        val vm = FormLaporanViewModel(PenyimpanDrafDb(q), SumberLaporanFake())
        assertEquals("AC bocor", vm.uiState.value.judul)
        assertEquals("GKU 2", vm.uiState.value.lokasi)
        vm.viewModelScope.cancel()
    }

    @Test
    fun drafTerhapusSetelahKirimBerhasil() = runTest {
        val q = dbUji().drafQueries
        val vm = FormLaporanViewModel(PenyimpanDrafDb(q), SumberLaporanFake())
        vm.ubahJudul("Kipas berisik")
        vm.ubahLokasi("GKU 3")
        advanceTimeBy(600); runCurrent()
        assertEquals("Kipas berisik", q.ambilDraf().executeAsOneOrNull()?.judul)

        vm.kirim()
        assertEquals(PESAN_TERKIRIM, vm.uiState.value.pesan)
        assertNull(q.ambilDraf().executeAsOneOrNull(), "langsung terhapus setelah kirim berhasil")

        // Form yang kini kosong tidak boleh menyimpan draf kosong lewat debounce.
        advanceTimeBy(600); runCurrent()
        assertNull(q.ambilDraf().executeAsOneOrNull())
        vm.viewModelScope.cancel()
    }
}
