package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.data.pantauStatus
import id.ac.itera.laporkampus.model.label
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class FlowOperatorTest {

    @Test
    fun mapLaluFilter() = runBlocking {
        val diterima = mutableListOf<String>()
        pantauStatus(7)
            .map { it.label() }
            // Setelah map nilainya sudah String, bukan StatusLaporan,
            // jadi `it !is StatusLaporan.Baru` tidak bisa dipakai lagi.
            .filter { it != "Menunggu petugas" }
            .onEach { println("Log: $it") }
            .collect { println("Notifikasi: $it"); diterima += it }

        assertEquals(
            listOf("Ditangani Pak Joko", "Selesai: Lampu proyektor diganti"),
            diterima,
        )
    }
}
