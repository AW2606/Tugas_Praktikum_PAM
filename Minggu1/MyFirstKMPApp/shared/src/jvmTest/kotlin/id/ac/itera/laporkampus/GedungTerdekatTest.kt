package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.domain.Koordinat
import id.ac.itera.laporkampus.domain.gedungTerdekat
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/*
 * Keluaran persis (./gradlew :shared:jvmTest --tests "*GedungTerdekatTest*"):
 *     3 gedung -> Labtek 1
 *     4 gedung -> Perpustakaan
 *     kosong -> null
 * Tebakan untuk 4 gedung ("Perpustakaan") TERBUKTI benar.
 */
class GedungTerdekatTest {

    private val posisi = Koordinat(-5.3600, 105.3125)

    private val tigaGedung = mapOf(
        "GKU 1" to Koordinat(-5.3580, 105.3140),
        "GKU 2" to Koordinat(-5.3595, 105.3150),
        "Labtek 1" to Koordinat(-5.3610, 105.3120),
    )

    @Test
    fun tigaLaluEmpatGedung() {
        val hasil1 = gedungTerdekat(posisi, tigaGedung)
        println("3 gedung -> $hasil1")
        assertEquals("Labtek 1", hasil1)

        // TEBAKAN (ditulis sebelum dijalankan): "Perpustakaan" (-5.3602, 105.3126) hanya berselisih
        // 0.0002 lintang dan 0.0001 bujur dari posisi, jauh lebih dekat daripada Labtek 1
        // (0.0010 dan 0.0005), jadi hasil kedua berubah menjadi "Perpustakaan".
        val empatGedung = tigaGedung + ("Perpustakaan" to Koordinat(-5.3602, 105.3126))
        val hasil2 = gedungTerdekat(posisi, empatGedung)
        println("4 gedung -> $hasil2")
        assertEquals("Perpustakaan", hasil2)
    }

    @Test
    fun mapKosongMenghasilkanNull() {
        val hasil = gedungTerdekat(posisi, emptyMap())
        println("kosong -> $hasil")
        assertNull(hasil)
    }
}
