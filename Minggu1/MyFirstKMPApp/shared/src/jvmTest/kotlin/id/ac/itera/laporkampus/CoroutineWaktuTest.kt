package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.data.ambilLaporan
import id.ac.itera.laporkampus.data.ambilRiwayat
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlin.system.measureTimeMillis
import kotlin.test.Test
import kotlin.test.assertTrue

class CoroutineWaktuTest {

    @Test
    fun bersamaanVsBerurutan() = runBlocking {
        val x = measureTimeMillis {
            val a = async { ambilLaporan(7) }
            val b = async { ambilRiwayat(7) }
            a.await()
            b.await()
        }
        val y = measureTimeMillis {
            ambilLaporan(7)
            ambilRiwayat(7)
        }
        println("Bersamaan: $x ms")
        println("Berurutan: $y ms")

        // Bersamaan ≈ delay terlama (1500), berurutan ≈ jumlahnya (1000 + 1500).
        assertTrue(x in 1500 until 2000, "bersamaan $x ms")
        assertTrue(y in 2500 until 3000, "berurutan $y ms")
    }
}
