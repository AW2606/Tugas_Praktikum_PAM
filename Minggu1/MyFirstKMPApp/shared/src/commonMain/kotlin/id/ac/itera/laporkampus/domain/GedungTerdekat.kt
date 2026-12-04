package id.ac.itera.laporkampus.domain

import kotlin.math.pow

/** Titik di peta dalam derajat (lintang, bujur). */
data class Koordinat(val lat: Double, val lon: Double)

/**
 * Nama gedung yang paling dekat dengan [posisi], atau null bila [gedung] kosong.
 *
 * Jarak dibandingkan dengan kuadrat selisih derajat (tanpa akar dan tanpa rumus bola bumi): cukup
 * untuk MEMBANDINGKAN jarak di area sekecil kampus, karena urutan jaraknya tetap sama.
 * Logika murni ini ada di commonMain; yang khusus platform hanya cara MENDAPATKAN posisi (GPS).
 */
fun gedungTerdekat(posisi: Koordinat, gedung: Map<String, Koordinat>): String? =
    gedung.minByOrNull { (_, g) -> (g.lat - posisi.lat).pow(2) + (g.lon - posisi.lon).pow(2) }?.key
