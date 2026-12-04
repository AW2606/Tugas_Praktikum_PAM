package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.data.ambilLaporan
import id.ac.itera.laporkampus.data.ambilRiwayat
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlin.system.measureTimeMillis
import kotlin.test.Test
import kotlin.test.assertEquals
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

        // Bersamaan ≈ delay terlama (1000), berurutan ≈ jumlahnya (1000 + 800).
        assertTrue(x in 1000 until 1500, "bersamaan $x ms")
        assertTrue(y in 1800 until 2300, "berurutan $y ms")
    }

    @Test
    fun asyncAwaitSatuBaris() = runBlocking {
        val z = measureTimeMillis {
            // await() langsung menunggu di baris yang sama, jadi async kedua
            // baru mulai setelah yang pertama selesai (1000 + 800).
            val laporan = async { ambilLaporan(7) }.await()
            val riwayat = async { ambilRiwayat(7) }.await()
            assertEquals(7, laporan.id)
            assertEquals(2, riwayat.size)
        }
        println("Satu baris: $z ms")

        assertTrue(z in 1800 until 2300, "satu baris $z ms")
    }
}
