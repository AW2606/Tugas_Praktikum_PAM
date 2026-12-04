package id.ac.itera.laporkampus

import kotlin.test.Test
import kotlin.test.assertEquals

class UlangiTest {

    @Test
    fun cetakTigaLaporan() {
        val tercatat = mutableListOf<String>()
        ulangi(3) {
            println("Laporan ke-$it")
            tercatat += "Laporan ke-$it"
        }
        assertEquals(listOf("Laporan ke-1", "Laporan ke-2", "Laporan ke-3"), tercatat)
    }

    @Test
    fun jumlahkanSatuSampaiLima() {
        var total = 0
        ulangi(5) { total += it }
        println("Jumlah 1..5 = $total")
        assertEquals(15, total)
    }
}
