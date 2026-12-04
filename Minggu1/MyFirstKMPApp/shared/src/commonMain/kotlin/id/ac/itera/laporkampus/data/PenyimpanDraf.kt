package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.db.DrafQueries

/** Isi draf form yang belum terkirim. */
data class IsiDraf(val judul: String, val lokasi: String)

/**
 * Tempat menyimpan draf form (P7 3.3). Dipisah sebagai interface (P10 2.2) supaya
 * FormLaporanViewModel bisa diuji di commonTest dengan draf palsu, tanpa driver SQLite yang
 * berbeda-beda per platform.
 */
interface PenyimpanDraf {
    fun ambil(): IsiDraf?
    fun simpan(judul: String, lokasi: String)
    fun hapus()
}

/** Implementasi aplikasi: tabel Draf di SQLDelight. */
class PenyimpanDrafDb(private val q: DrafQueries) : PenyimpanDraf {
    override fun ambil(): IsiDraf? = q.ambilDraf().executeAsOneOrNull()?.let { IsiDraf(it.judul, it.lokasi) }
    override fun simpan(judul: String, lokasi: String) = q.simpanDraf(judul, lokasi).let { }
    override fun hapus() = q.hapusDraf().let { }
}
