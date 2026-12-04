package id.ac.itera.laporkampus.data

import kotlinx.serialization.Serializable

/** Bentuk satu laporan persis seperti di JSON server (status masih berupa teks). */
@Serializable
data class LaporanDto(
    val id: Int,
    val judul: String,
    val lokasi: String,
    val status: String,
    val petugas: String? = null,
    val catatan: String? = null,
)

/** Badan permintaan POST untuk laporan baru. */
@Serializable
data class LaporanBaruDto(val judul: String, val lokasi: String)
