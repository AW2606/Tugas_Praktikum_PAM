package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.ui.FormLaporanUiState
import kotlin.test.Test
import kotlin.test.assertFalse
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
}
