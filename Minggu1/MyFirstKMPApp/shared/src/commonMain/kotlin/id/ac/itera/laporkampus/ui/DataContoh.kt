package id.ac.itera.laporkampus.ui

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan

val contoh = listOf(
    Laporan(1, "Proyektor mati", "GKU 1 R201", null),
    Laporan(2, "AC mati", "GKU 2 R305", null, StatusLaporan.Diproses("Pak Joko")),
    Laporan(3, "Keran bocor", "Perpustakaan", null, StatusLaporan.Selesai("Keran diganti")),
)

val contoh200 = (1..200).map { Laporan(it, "Laporan ke-$it", "Gedung ${it % 10}", null) }

/** Isi awal PenyimpananLaporan: data contoh ditambah laporan #7 untuk uji "Detail 7". */
val laporanAwal = contoh + Laporan(7, "Lampu koridor mati", "Labtek 3 lantai 2", null)
