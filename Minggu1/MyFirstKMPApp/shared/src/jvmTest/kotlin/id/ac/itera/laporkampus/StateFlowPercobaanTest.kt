package id.ac.itera.laporkampus

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class StateFlowPercobaanTest {

    /** Mengumpulkan semua nilai yang "digambar UI" saat [nilai] di-set satu per satu dengan jeda. */
    private fun percobaan(vararg nilai: String): List<String> = runBlocking {
        val state = MutableStateFlow("")
        val tergambar = mutableListOf<String>()
        val ui = launch {
            state.collect {
                println("UI menggambar: '$it'")
                tergambar += it
            }
        }
        for (n in nilai) {
            delay(100) // beri kesempatan collector berjalan, supaya tidak ada conflation
            state.value = n
        }
        delay(100)
        ui.cancel()
        tergambar
    }

    @Test
    fun versiAsli() {
        println("--- versi asli: '' (awal), 'AC', 'AC', 'AC mati' ---")
        val hasil = percobaan("AC", "AC", "AC mati")
        // KELUARAN ASLI: '', 'AC', 'AC mati'. 'AC' kedua sama dengan nilai sebelumnya, jadi
        // StateFlow tidak memancarkannya ulang (distinctUntilChanged bawaan).
        assertEquals(listOf("", "AC", "AC mati"), hasil)
    }

    @Test
    fun versiUrutanDiganti() {
        println("--- versi urutan diganti: '' (awal), 'AC mati', 'AC', 'AC', '' ---")
        // TEBAKAN (ditulis sebelum dijalankan):
        // '', 'AC mati', 'AC', ''
        // 'AC' kedua dilewati karena sama dengan nilai tepat sebelumnya. '' terakhir TETAP muncul
        // walau sama dengan nilai awal, karena StateFlow hanya membandingkan dengan nilai terakhir.
        val hasil = percobaan("AC mati", "AC", "AC", "")
        println("hasil: $hasil")
        // KELUARAN ASLI: '', 'AC mati', 'AC', ''  -> sama dengan tebakan.
        assertEquals(listOf("", "AC mati", "AC", ""), hasil)
    }

    @Test
    fun tanpaJedaTerjadiConflation() = runBlocking {
        println("--- tanpa jeda: set 'AC', 'AC', 'AC mati' berturut-turut ---")
        // TEBAKAN (ditulis sebelum dijalankan): hanya 'AC mati'. Collector baru sempat berjalan
        // setelah ketiga nilai di-set (satu thread, tanpa suspend), dan StateFlow hanya menyimpan
        // nilai terakhir, jadi '' dan 'AC' tidak pernah terlihat.
        val state = MutableStateFlow("")
        val tergambar = mutableListOf<String>()
        val ui = launch { state.collect { println("UI menggambar: '$it'"); tergambar += it } }
        state.value = "AC"
        state.value = "AC"
        state.value = "AC mati"
        delay(100)
        ui.cancel()
        // KELUARAN ASLI: hanya 'AC mati' -> sama dengan tebakan.
        assertEquals(listOf("AC mati"), tergambar)
    }
}
