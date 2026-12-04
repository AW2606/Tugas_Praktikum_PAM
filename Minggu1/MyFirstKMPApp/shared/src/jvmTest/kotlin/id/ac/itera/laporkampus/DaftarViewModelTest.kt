package id.ac.itera.laporkampus

import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.ui.DaftarUiState
import id.ac.itera.laporkampus.ui.DaftarViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import java.io.IOException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Sumber palsu yang bisa diatur hasil semua()-nya. */
class SumberUji(var hasil: () -> List<Laporan>) : Sumber<Laporan> {
    var jumlahPanggilSemua = 0
    override suspend fun semua(): List<Laporan> { jumlahPanggilSemua++; return hasil() }
    override suspend fun ambil(id: Int): Laporan = hasil().first { it.id == id }
    override fun pantau(id: Int): Flow<Laporan> = flow { emit(ambil(id)) }
    override suspend fun kirim(baru: Laporan): Laporan = baru.copy(id = 50)
}

@OptIn(ExperimentalCoroutinesApi::class)
class DaftarViewModelTest {
    @BeforeTest fun pasangMain() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun lepasMain() = Dispatchers.resetMain()

    private val dua = listOf(Laporan(1, "A", "X", null), Laporan(2, "B", "Y", null))

    @Test
    fun sumberBerhasilMenjadiBerhasil() {
        val vm = DaftarViewModel(SumberUji { dua })
        assertEquals(DaftarUiState.Berhasil(dua), vm.uiState.value)
        vm.viewModelScope.cancel()
    }

    @Test
    fun sumberMelemparMenjadiGagalLaluCobaLagiBerhasil() {
        val sumber = SumberUji { throw IOException("putus") }
        val vm = DaftarViewModel(sumber)
        assertEquals(DaftarUiState.Gagal("Tidak bisa terhubung. Periksa internet."), vm.uiState.value)

        // Tombol "Coba lagi" memanggil muat(); kali ini sumber berhasil.
        sumber.hasil = { dua }
        vm.muat()
        assertEquals(DaftarUiState.Berhasil(dua), vm.uiState.value)
        assertEquals(2, sumber.jumlahPanggilSemua)
        vm.viewModelScope.cancel()
    }

    @Test
    fun daftarKosongMenjadiKosong() {
        val vm = DaftarViewModel(SumberUji { emptyList() })
        assertEquals(DaftarUiState.Kosong, vm.uiState.value)
        vm.viewModelScope.cancel()
    }
}
