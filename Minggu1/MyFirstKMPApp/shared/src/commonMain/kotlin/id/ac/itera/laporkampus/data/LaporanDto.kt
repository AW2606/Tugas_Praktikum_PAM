package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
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

/** Mengubah DTO dari server menjadi model aplikasi; status teks dipetakan ke StatusLaporan. */
fun LaporanDto.keLaporan() = Laporan(
    id = id,
    judul = judul,
    lokasi = lokasi,
    fotoUrl = null,
    status = statusDariTeks(status, petugas, catatan),
)

/**
 * Aturan bersama untuk mengubah status teks (dari server maupun database) menjadi StatusLaporan.
 * Dipakai oleh LaporanDto.keLaporan() dan LaporanEntity.keLaporan().
 */
fun statusDariTeks(status: String, petugas: String?, catatan: String?): StatusLaporan = when (status) {
    "Diproses" -> StatusLaporan.Diproses(petugas.orEmpty())
    "Selesai" -> StatusLaporan.Selesai(catatan.orEmpty())
    "Ditolak" -> StatusLaporan.Ditolak(catatan.orEmpty())
    else -> StatusLaporan.Baru
}
