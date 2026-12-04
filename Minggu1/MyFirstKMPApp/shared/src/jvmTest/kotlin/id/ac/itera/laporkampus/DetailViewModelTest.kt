package id.ac.itera.laporkampus

import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.platform.PemberitahuPalsu
import id.ac.itera.laporkampus.ui.DetailUiState
import id.ac.itera.laporkampus.ui.DetailViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    // viewModelScope berjalan di Dispatchers.Main; di jvmTest Main diganti dispatcher uji.
    @BeforeTest
    fun pasangMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun lepasMain() = Dispatchers.resetMain()

    /** Nilai awal selalu Memuat; tunggu nilai pertama setelah daftar dibaca. */
    private fun hasilAkhir(id: Int): DetailUiState = runBlocking {
        val vm = DetailViewModel(id, PemberitahuPalsu())
        assertEquals(DetailUiState.Memuat, vm.uiState.value)
        try {
            withTimeout(2000) { vm.uiState.first { it != DetailUiState.Memuat } }
        } finally {
            // Hentikan coroutine stateIn (seperti onCleared) supaya tidak bocor ke test lain.
            vm.viewModelScope.cancel()
        }
    }

    @Test
    fun idAdaMenghasilkanAda() {
        val state = hasilAkhir(7)
        assertIs<DetailUiState.Ada>(state)
        assertEquals("Lampu koridor mati", state.laporan.judul)
    }

    @Test
    fun idTidakAdaMenghasilkanTidakDitemukan() {
        assertEquals(DetailUiState.TidakDitemukan, hasilAkhir(999))
    }

    @Test
    fun ubahStatusLangsungTerlihatDiUiState(): Unit = runBlocking {
        // Laporan baru supaya laporan contoh lain tidak ikut berubah.
        val id = PenyimpananLaporan.tambah("Pintu macet", "GKU 1")
        val vm = DetailViewModel(id, PemberitahuPalsu())
        try {
            suspend fun status() = withTimeout(2000) {
                (vm.uiState.first { it is DetailUiState.Ada } as DetailUiState.Ada).laporan.status
            }
            assertEquals(StatusLaporan.Baru, status())
            vm.tandaiDiproses()
            assertEquals(StatusLaporan.Diproses("Petugas sarpras"), vm.uiState.value.let { (it as DetailUiState.Ada).laporan.status })
            vm.tandaiSelesai()
            assertEquals(StatusLaporan.Selesai("Sudah ditangani"), (vm.uiState.value as DetailUiState.Ada).laporan.status)
            // Penyimpanannya sendiri juga berubah, bukan hanya layar.
            assertIs<StatusLaporan.Selesai>(PenyimpananLaporan.daftar.value.first { it.id == id }.status)
        } finally {
            vm.viewModelScope.cancel()
        }
    }

    @Test
    fun ubahStatusMengirimSatuPemberitahuan(): Unit = runBlocking {
        val id = PenyimpananLaporan.tambah("Keran bocor", "Labtek 1")
        val palsu = PemberitahuPalsu()
        val vm = DetailViewModel(id, palsu)
        try {
            assertEquals(emptyList(), palsu.pesan)
            vm.tandaiDiproses()
            println("Pemberitahuan: ${palsu.pesan}")
            assertEquals(listOf("Laporan #$id: Diproses"), palsu.pesan)
        } finally {
            vm.viewModelScope.cancel()
        }
    }
}
