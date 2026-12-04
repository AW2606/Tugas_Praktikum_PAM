package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.data.SumberLaporanPalsu
import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.model.label
import id.ac.itera.laporkampus.model.ringkas
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class SumberLaporanPalsuTest {

    @Test
    fun pantauMemancarkanTigaStatus() = runBlocking<Unit> {
        val hasil = SumberLaporanPalsu().pantau(7).toList()
        hasil.forEach { println("${it.ringkas()} -> ${it.status.label()}") }

        assertEquals(3, hasil.size)
        assertIs<StatusLaporan.Baru>(hasil[0].status)
        assertIs<StatusLaporan.Diproses>(hasil[1].status)
        assertIs<StatusLaporan.Selesai>(hasil[2].status)
    }
}
