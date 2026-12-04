package id.ac.itera.laporkampus

import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.data.SumberLaporanOffline
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.ui.DaftarViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Sumber palsu yang bisa diatur hasil semua()-nya (dipakai juga oleh FormKirimTest). */
class SumberUji(var hasil: () -> List<Laporan>) : Sumber<Laporan> {
    var jumlahPanggilSemua = 0
    override suspend fun semua(): List<Laporan> { jumlahPanggilSemua++; return hasil() }
    override suspend fun ambil(id: Int): Laporan = hasil().first { it.id == id }
    override fun pantau(id: Int): Flow<Laporan> = flow { emit(ambil(id)) }
    override suspend fun kirim(baru: Laporan): Laporan = baru.copy(id = 50)
}

/**
 * Sejak P7 3.2 DaftarViewModel offline-first: test lama berbasis DaftarUiState (Berhasil/Gagal/
 * Kosong) diganti dengan test yang memeriksa daftar dari database dan pesan offline.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DaftarViewModelTest {
    @BeforeTest fun pasangMain() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun lepasMain() = Dispatchers.resetMain()

    private val offline = "Offline. Menampilkan data terakhir."

    @Test
    fun serverBerhasilDaftarDariDatabaseTanpaPesan() = runBlocking {
        val vm = DaftarViewModel(SumberLaporanOffline(dbUji(), apiUji(JSON_SERVER)))
        val daftar = withTimeout(5000) { vm.laporan.first { it.isNotEmpty() } }
        assertEquals(listOf(3, 2, 1), daftar.map { it.id })
        assertNull(vm.pesan.value)
        vm.viewModelScope.cancel()
    }

    @Test
    fun modePesawatDataLamaTetapTampilDenganPesan() = runBlocking {
        val db = dbUji()
        SumberLaporanOffline(db, apiUji(JSON_SERVER)).segarkan()       // data dari sesi sebelumnya

        val vm = DaftarViewModel(SumberLaporanOffline(db, apiUji(null))) // server tidak bisa dihubungi
        assertEquals(offline, withTimeout(5000) { vm.pesan.first { it != null } })
        assertEquals(3, withTimeout(5000) { vm.laporan.first { it.isNotEmpty() } }.size)
        vm.viewModelScope.cancel()
    }

    @Test
    fun belumPernahSegarDanOfflineDaftarKosong() = runBlocking {
        val vm = DaftarViewModel(SumberLaporanOffline(dbUji(), apiUji(null)))
        assertEquals(offline, withTimeout(5000) { vm.pesan.first { it != null } })
        assertEquals(emptyList(), vm.laporan.value)
        vm.viewModelScope.cancel()
    }
}
