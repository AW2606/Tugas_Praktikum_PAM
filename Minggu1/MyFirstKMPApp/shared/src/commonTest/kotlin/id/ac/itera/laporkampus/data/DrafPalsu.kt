package id.ac.itera.laporkampus.data

/** Draf di memori untuk test; [isi] bisa diperiksa langsung. */
class DrafPalsu(var isi: IsiDraf? = null) : PenyimpanDraf {
    override fun ambil(): IsiDraf? = isi
    override fun simpan(judul: String, lokasi: String) {
        isi = IsiDraf(judul, lokasi)
    }
    override fun hapus() {
        isi = null
    }
}
