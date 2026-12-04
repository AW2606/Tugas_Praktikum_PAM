package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.model.belumSelesaiTerbaru
import id.ac.itera.laporkampus.ui.contoh
import kotlin.test.Test
import kotlin.test.assertEquals

class BelumSelesaiTest {

    @Test
    fun buangSelesaiDanUrutkanTerbaru() {
        val hasil = belumSelesaiTerbaru(contoh)
        println(hasil.map { "#${it.id} ${it.judul}" })
        assertEquals(listOf(2, 1), hasil.map { it.id })
    }

    @Test
    fun ditolakTetapMasukDanUrutanAcak() {
        val acak = listOf(
            Laporan(5, "A", "X", null, StatusLaporan.Selesai("ok")),
            Laporan(9, "B", "X", null, StatusLaporan.Ditolak("duplikat")),
            Laporan(3, "C", "X", null),
            Laporan(7, "D", "X", null, StatusLaporan.Diproses("Bu Sari")),
        )
        assertEquals(listOf(9, 7, 3), belumSelesaiTerbaru(acak).map { it.id })
    }
}
