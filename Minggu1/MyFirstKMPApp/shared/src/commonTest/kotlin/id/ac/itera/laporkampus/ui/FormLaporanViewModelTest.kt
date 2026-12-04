package id.ac.itera.laporkampus.ui

import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.DrafPalsu
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.data.SumberLaporanFake
import id.ac.itera.laporkampus.data.pesanUntuk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.io.IOException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * viewModelScope berjalan di Dispatchers.Main. Main diganti StandardTestDispatcher, dan runTest
 * otomatis memakai penjadwal yang sama, jadi advanceUntilIdle() menjalankan coroutine kirim()
 * (dan debounce draf) sampai selesai tanpa menunggu waktu sungguhan.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FormLaporanViewModelTest {
    @BeforeTest fun pasangMain() = Dispatchers.setMain(StandardTestDispatcher())
    @AfterTest fun lepasMain() = Dispatchers.resetMain()

    @Test
    fun kirimBerhasil() = runTest {
        // Arrange
        val sumber = SumberLaporanFake()
        val draf = DrafPalsu()
        val vm = FormLaporanViewModel(draf, sumber)
        vm.ubahJudul("AC mati")
        vm.ubahLokasi("GKU 1")

        // Act
        vm.kirim()
        advanceUntilIdle()

        // Assert
        val s = vm.uiState.value
        assertEquals("Laporan terkirim", s.pesan)
        assertEquals(1, sumber.jumlahKirim)
        assertEquals(104, s.idTerkirim, "id baru dari sumber")
        assertEquals("", s.judul, "form dikosongkan setelah berhasil")
        assertNull(draf.isi, "draf dihapus setelah terkirim")
        // Balasan sumber ikut disimpan lokal supaya Detail bisa membukanya.
        assertEquals("AC mati", PenyimpananLaporan.daftar.value.first { it.id == 104 }.judul)
        vm.viewModelScope.cancel()
    }

    @Test
    fun kirimGagal() = runTest {
        // Arrange
        val galat = IOException("internet putus")
        val sumber = SumberLaporanFake(gagal = galat)
        val vm = FormLaporanViewModel(DrafPalsu(), sumber)
        vm.ubahJudul("AC mati")
        vm.ubahLokasi("GKU 1")

        // Act
        vm.kirim()
        advanceUntilIdle()

        // Assert
        val s = vm.uiState.value
        assertEquals(pesanUntuk(galat), s.pesan)
        assertEquals("Tidak bisa terhubung. Periksa internet.", s.pesan)
        assertEquals("AC mati", s.judul, "isi form tidak hilang")
        assertEquals("GKU 1", s.lokasi)
        assertFalse(s.sedangMengirim)
        assertFalse(s.terkirim)
        assertTrue(s.bisaKirim, "bisa langsung kirim ulang")
        assertEquals(1, sumber.jumlahKirim)
        vm.viewModelScope.cancel()
    }
}
