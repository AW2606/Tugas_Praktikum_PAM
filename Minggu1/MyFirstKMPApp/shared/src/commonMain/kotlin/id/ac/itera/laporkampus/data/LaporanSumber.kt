package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.delay

suspend fun ambilLaporan(id: Int): Laporan {
    delay(1000)
    return Laporan(id, "Proyektor mati", "GKU 1 R201", null)
}

suspend fun ambilRiwayat(id: Int): List<String> {
    delay(1500) // tugas: 800 diganti 1500
    return listOf("Dikirim 08.10", "Diterima 08.40")
}
