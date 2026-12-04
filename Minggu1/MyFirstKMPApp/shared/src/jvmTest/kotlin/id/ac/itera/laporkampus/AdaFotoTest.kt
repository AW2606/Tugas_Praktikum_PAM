package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.adaFoto
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AdaFotoTest {

    private val dasar = Laporan(7, "Proyektor mati", "GKU 1 R201", null)

    @Test
    fun fotoNullBerartiTidakAda() {
        assertFalse(dasar.adaFoto())
    }

    @Test
    fun fotoKosongBerartiTidakAda() {
        assertFalse(dasar.copy(fotoUrl = "").adaFoto())
    }

    @Test
    fun fotoUrlBerartiAda() {
        assertTrue(dasar.copy(fotoUrl = "https://contoh.id/foto.jpg").adaFoto())
    }
}
