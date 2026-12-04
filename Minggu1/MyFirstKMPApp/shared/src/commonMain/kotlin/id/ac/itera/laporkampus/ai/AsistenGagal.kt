package id.ac.itera.laporkampus.ai

/** Selalu gagal, untuk menguji dan menunjukkan keadaan Gagal tanpa harus memutus internet. */
class AsistenGagal : AsistenLaporan {
    override suspend fun sarankan(isi: String) =
        Result.failure<SaranLaporan>(IllegalStateException("simulasi gagal"))
}
