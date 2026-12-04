package id.ac.itera.laporkampus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SharedCommonTest {

    @Test
    fun sapaanMemakaiNama() {
        assertEquals("Halo, Adhitya Warman!", sayHello(NAMA))
    }

    @Test
    fun greetMenyebutNimDanPlatform() {
        val teks = Greeting().greet()
        assertTrue(teks.contains("NIM: 124140007"))
        assertTrue(teks.contains("Platform: "))
    }
}
