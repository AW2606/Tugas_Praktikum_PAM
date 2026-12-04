package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.data.PenyimpananLaporan
import kotlin.test.Test
import kotlin.test.assertEquals

class PenyimpananLaporanTest {

    @Test
    fun tambahMenaikkanJumlahDaftar() {
        val sebelum = PenyimpananLaporan.daftar.value
        val idBaru = PenyimpananLaporan.tambah("Lampu kedip", "Labtek 2")
        val sesudah = PenyimpananLaporan.daftar.value

        assertEquals(sebelum.size + 1, sesudah.size)
        val baru = sesudah.last()
        assertEquals("Lampu kedip", baru.judul)
        assertEquals("Labtek 2", baru.lokasi)
        assertEquals(sebelum.maxOf { it.id } + 1, baru.id)
        assertEquals(baru.id, idBaru, "tambah() mengembalikan id laporan baru")
    }
}
