package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.data.pantauStatus
import id.ac.itera.laporkampus.model.label
import kotlinx.coroutines.runBlocking
import kotlin.system.measureTimeMillis
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FlowTest {

    @Test
    fun collectDuaKali() = runBlocking {
        // Cold flow: membuat aliran belum menjalankan apa-apa.
        // Setiap collect menjalankan blok flow { } dari awal lagi.
        val aliran = pantauStatus(7)
        println("Sebelum collect")

        var jumlah = 0
        val total = measureTimeMillis {
            aliran.collect { println(it.label()); jumlah++ }
            aliran.collect { println(it.label()); jumlah++ }
        }
        println("Total: $total ms")

        assertEquals(6, jumlah)
        assertTrue(total in 7000 until 7500, "total $total ms")
    }
}
