package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.ui.FormLaporanUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FormLaporanUiStateTest {

    @Test
    fun kosongTidakBisaKirim() {
        assertFalse(FormLaporanUiState().bisaKirim)
    }

    @Test
    fun judulDanLokasiTerisiBisaKirim() {
        assertTrue(FormLaporanUiState(judul = "AC mati", lokasi = "GKU 2").bisaKirim)
    }

    @Test
    fun lokasiKosongAtauSpasiTidakBisaKirim() {
        assertFalse(FormLaporanUiState(judul = "AC mati", lokasi = "").bisaKirim)
        assertFalse(FormLaporanUiState(judul = "AC mati", lokasi = "   ").bisaKirim)
        assertFalse(FormLaporanUiState(judul = "  ", lokasi = "GKU 2").bisaKirim)
    }

    @Test
    fun sedangMengirimTidakBisaKirimLagi() {
        assertFalse(FormLaporanUiState(judul = "AC mati", lokasi = "GKU 2", sedangMengirim = true).bisaKirim)
    }

    @Test
    fun judulKurangDariTigaHurufTidakBisaKirim() {
        assertFalse(FormLaporanUiState(judul = "AC", lokasi = "GKU 2").bisaKirim)
        // Spasi di tepi tidak dihitung: " AC " tetap hanya 2 huruf.
        assertFalse(FormLaporanUiState(judul = " AC ", lokasi = "GKU 2").bisaKirim)
        assertTrue(FormLaporanUiState(judul = "Kao", lokasi = "GKU 2").bisaKirim)
    }

    @Test
    fun galatJudul() {
        assertNull(FormLaporanUiState(judul = "").galatJudul, "kolom kosong belum dianggap galat")
        assertEquals("Judul minimal 3 huruf", FormLaporanUiState(judul = "AC").galatJudul)
        assertEquals("Judul minimal 3 huruf", FormLaporanUiState(judul = "   ").galatJudul)
        assertNull(FormLaporanUiState(judul = "AC mati").galatJudul)
    }
}
