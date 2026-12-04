package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.data.LaporanApi
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Uji yang BENAR-BENAR memanggil my-json-server lewat internet.
 * Sengaja dipisah: hanya berjalan kalau variabel lingkungan UJI_JARINGAN=1, supaya jvmTest biasa
 * (dan CI) tidak gagal saat offline atau server sedang down. Cara menjalankan:
 *   UJI_JARINGAN=1 ./gradlew :shared:jvmTest --tests "*LaporanApiLangsungTest*"
 */
class LaporanApiLangsungTest {

    @Test
    fun semuaDanAmbil7() {
        if (System.getenv("UJI_JARINGAN") != "1") {
            println("Dilewati: set UJI_JARINGAN=1 untuk memanggil server sungguhan.")
            return
        }
        runBlocking {
            val api = LaporanApi()
            val semua = api.semua()
            println("Jumlah laporan dari server: ${semua.size}")
            val tujuh = api.ambil(7)
            println("Judul laporan id 7: ${tujuh.judul}")
            assertTrue(semua.isNotEmpty())
        }
    }
}
