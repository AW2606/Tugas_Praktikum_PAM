package id.ac.itera.laporkampus

import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.ui.FormLaporanViewModel
import id.ac.itera.laporkampus.ui.PESAN_TERKIRIM
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import java.io.IOException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FormKirimTest {
    @BeforeTest fun pasangMain() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun lepasMain() = Dispatchers.resetMain()

    private fun isi(vm: FormLaporanViewModel) {
        vm.ubahJudul("Kipas berisik")
        vm.ubahLokasi("GKU 3")
    }

    @Test
    fun sumberGagalFormTidakSelesaiDanIsiTetap() {
        // Sumber yang kirim()-nya selalu gagal seperti saat internet putus.
        val gagal = object : Sumber<Laporan> by SumberUji({ emptyList() }) {
            override suspend fun kirim(baru: Laporan): Laporan = throw IOException("putus")
        }
        val vmGagal = FormLaporanViewModel(dbUji().drafQueries, gagal)
        isi(vmGagal)
        vmGagal.kirim()
        val s = vmGagal.uiState.value
        assertEquals("Tidak bisa terhubung. Periksa internet.", s.pesan)
        assertFalse(s.terkirim, "form tidak boleh selesai saat gagal")
        assertNull(s.idTerkirim)
        assertEquals("Kipas berisik", s.judul)
        assertEquals("GKU 3", s.lokasi)
        assertFalse(s.sedangMengirim)
        assertTrue(s.bisaKirim, "bisa langsung kirim ulang")
        vmGagal.viewModelScope.cancel()
    }

    @Test
    fun sumberBerhasilPesanTerkirim() {
        val vm = FormLaporanViewModel(dbUji().drafQueries, SumberUji { emptyList() }) // kirim() membalas id 50
        isi(vm)
        vm.kirim()
        val s = vm.uiState.value
        assertEquals(PESAN_TERKIRIM, s.pesan)
        assertTrue(s.terkirim)
        assertEquals(50, s.idTerkirim)
        assertEquals("", s.judul, "form dikosongkan setelah berhasil")
        // Balasan server ikut disimpan lokal supaya Detail bisa membukanya.
        assertEquals("Kipas berisik", PenyimpananLaporan.daftar.value.first { it.id == 50 }.judul)
        vm.viewModelScope.cancel()
    }

    @Test
    fun fotoBuktiOpsional() {
        val vm = FormLaporanViewModel(dbUji().drafQueries, SumberUji { emptyList() })
        isi(vm)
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
