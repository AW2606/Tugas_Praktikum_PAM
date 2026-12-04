package id.ac.itera.laporkampus.ai

import kotlinx.coroutines.delay

/**
 * Sumber saran AI. Kegagalan dikembalikan sebagai Result.failure, bukan dilempar, supaya layar
 * cukup menangani dua kemungkinan (berhasil/gagal) tanpa try/catch.
 */
interface AsistenLaporan {
    suspend fun sarankan(isi: String): Result<SaranLaporan>
}

/** Tanpa jaringan dan tanpa kunci: selalu memberi saran yang sama setelah 1 detik. */
class AsistenPalsu : AsistenLaporan {
    override suspend fun sarankan(isi: String) = runCatching {
        delay(1000)
        SaranLaporan("AC", "GKU 1", "Sedang", "data palsu")
    }
}
