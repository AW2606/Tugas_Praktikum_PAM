package id.ac.itera.laporkampus.model

fun StatusLaporan.label(): String = when (this) {
    StatusLaporan.Baru -> "Menunggu petugas"
    is StatusLaporan.Diproses -> "Ditangani $petugas"
    is StatusLaporan.Selesai -> "Selesai: $catatan"
    is StatusLaporan.Ditolak -> "Ditolak: $alasan"
}

fun warna(s: StatusLaporan): String = when (s) {
    StatusLaporan.Baru -> "abu-abu"
    is StatusLaporan.Diproses -> "kuning"
    is StatusLaporan.Selesai -> "hijau"
    is StatusLaporan.Ditolak -> "merah"
}

fun Laporan.ringkas(): String = "#$id $judul, $lokasi"

fun Laporan.adaFoto(): Boolean = !fotoUrl.isNullOrBlank()

fun belumSelesaiTerbaru(semua: List<Laporan>): List<Laporan> =
    semua.filter { it.status !is StatusLaporan.Selesai }.sortedByDescending { it.id }
