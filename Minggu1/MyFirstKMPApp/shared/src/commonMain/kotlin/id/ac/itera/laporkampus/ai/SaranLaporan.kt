package id.ac.itera.laporkampus.ai

import kotlinx.serialization.Serializable

/** Jawaban terstruktur dari asisten. alasan opsional (tidak ada di required SKEMA_SARAN). */
@Serializable
data class SaranLaporan(
    val kategori: String,
    val gedung: String,
    val urgensi: String,
    val alasan: String = "",
)
