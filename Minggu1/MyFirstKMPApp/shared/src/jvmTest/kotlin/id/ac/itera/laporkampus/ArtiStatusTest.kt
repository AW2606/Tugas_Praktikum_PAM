package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.data.artiStatus
import kotlin.test.Test
import kotlin.test.assertEquals

class ArtiStatusTest {

    @Test
    fun setiapKelompokKode() {
        println("artiStatus(301) = ${artiStatus(301)}")
        assertEquals("Berhasil", artiStatus(200))
        assertEquals("Berhasil", artiStatus(201))
        assertEquals("Dialihkan ke alamat lain (redirect)", artiStatus(301))
        assertEquals("Kesalahan di sisi klien", artiStatus(404))
        assertEquals("Kesalahan di sisi server", artiStatus(500))
        assertEquals("Kode tidak dikenal", artiStatus(99))
    }
}
