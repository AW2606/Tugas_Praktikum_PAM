package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.model.label
import id.ac.itera.laporkampus.model.ringkas
import id.ac.itera.laporkampus.model.warna
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ModelLaporanTest {

    @Test
    fun copyDanLabel() {
        val a = Laporan(7, "Proyektor mati", "GKU 1 R201", null)
        val b = a.copy(status = StatusLaporan.Diproses("Pak Joko"))

        println(a == b)
        println(a.status.label())
        println(b.status.label())
        println(a.fotoUrl?.length ?: 0)
        val baru = listOf(a, b).filter { it.status is StatusLaporan.Baru }.map { it.ringkas() }
        println(baru)

        assertFalse(a == b)
        assertEquals("Menunggu petugas", a.status.label())
        assertEquals("Ditangani Pak Joko", b.status.label())
        assertEquals(0, a.fotoUrl?.length ?: 0)
        assertEquals(listOf("#7 Proyektor mati, GKU 1 R201"), baru)
        assertEquals("kuning", warna(b.status))
    }

    @Test
    fun labelDitolak() {
        val ditolak = StatusLaporan.Ditolak("Bukan wewenang kampus")
        println(ditolak.label())
        assertEquals("Ditolak: Bukan wewenang kampus", ditolak.label())
        assertEquals("merah", warna(ditolak))
    }
}
