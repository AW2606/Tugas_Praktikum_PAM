package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Fake Sumber<Laporan> untuk semua test (menggantikan SumberUji lama di jvmTest).
 * - [isi]: "isi server". Id contoh dimulai 101 supaya tidak bentrok dengan PenyimpananLaporan.
 * - [gagal]: bila diisi, SETIAP fungsi melempar exception ini (meniru internet putus/server error).
 * - [jumlahKirim]: berapa kali kirim() dipanggil, termasuk yang gagal.
 */
class SumberLaporanFake(
    var isi: MutableList<Laporan> = mutableListOf(
        Laporan(101, "AC mati", "GKU 1 R201", null),
        Laporan(102, "Lampu koridor padam", "Labtek 1", null, StatusLaporan.Diproses("Pak Joko")),
        Laporan(103, "Keran bocor", "GKU 2", null, StatusLaporan.Selesai("Keran diganti")),
    ),
    var gagal: Throwable? = null,
) : Sumber<Laporan> {
    var jumlahKirim = 0
        private set

    private fun lemparBilaGagal() {
        gagal?.let { throw it }
    }

    override suspend fun semua(): List<Laporan> {
        lemparBilaGagal()
        return isi.toList()
    }

    override suspend fun ambil(id: Int): Laporan {
        lemparBilaGagal()
        return isi.firstOrNull { it.id == id } ?: throw NoSuchElementException("Laporan #$id tidak ada")
    }

    override fun pantau(id: Int): Flow<Laporan> = flow { emit(ambil(id)) }

    /** Seperti server: menyimpan laporan dan membalas dengan id baru (id terbesar + 1). */
    override suspend fun kirim(baru: Laporan): Laporan {
        jumlahKirim++
        lemparBilaGagal()
        val tersimpan = baru.copy(id = (isi.maxOfOrNull { it.id } ?: 0) + 1)
        isi += tersimpan
        return tersimpan
    }
}
