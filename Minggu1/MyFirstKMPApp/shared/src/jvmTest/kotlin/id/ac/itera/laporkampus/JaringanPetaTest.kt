package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.data.LaporanDto
import id.ac.itera.laporkampus.data.keLaporan
import id.ac.itera.laporkampus.data.pesanUntuk
import id.ac.itera.laporkampus.model.StatusLaporan
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondError
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.runBlocking
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals

class JaringanPetaTest {

    private fun dto(status: String, petugas: String? = null, catatan: String? = null) =
        LaporanDto(7, "Lampu padam", "Labtek 1", status, petugas, catatan)

    @Test
    fun keLaporanSemuaStatus() {
        assertEquals(StatusLaporan.Baru, dto("Baru").keLaporan().status)
        assertEquals(StatusLaporan.Diproses("Pak Joko"), dto("Diproses", petugas = "Pak Joko").keLaporan().status)
        assertEquals(StatusLaporan.Selesai("Keran diganti"), dto("Selesai", catatan = "Keran diganti").keLaporan().status)
        assertEquals(StatusLaporan.Ditolak("Duplikat"), dto("Ditolak", catatan = "Duplikat").keLaporan().status)
        // Nilai null diganti string kosong, status tak dikenal dianggap Baru.
        assertEquals(StatusLaporan.Diproses(""), dto("Diproses").keLaporan().status)
        assertEquals(StatusLaporan.Baru, dto("Aneh").keLaporan().status)

        val l = dto("Baru").keLaporan()
        assertEquals(7, l.id); assertEquals("Lampu padam", l.judul); assertEquals("Labtek 1", l.lokasi)
        assertEquals(null, l.fotoUrl)
    }

    /** Exception Ktor sungguhan untuk status tertentu (expectSuccess = true). */
    private fun exceptionUntuk(status: HttpStatusCode): Throwable = runBlocking {
        val client = HttpClient(MockEngine { respondError(status) }) { expectSuccess = true }
        runCatching { client.get("https://contoh.test/laporan/1") }.exceptionOrNull()!!
    }

    @Test
    fun pesanUntukSetiapCabang() {
        assertEquals("Tidak bisa terhubung. Periksa internet.", pesanUntuk(IOException("putus")))
        assertEquals("Laporan tidak ditemukan.", pesanUntuk(exceptionUntuk(HttpStatusCode.NotFound)))
        assertEquals("Permintaan ditolak server.", pesanUntuk(exceptionUntuk(HttpStatusCode.BadRequest)))
        assertEquals("Server sedang bermasalah. Coba lagi nanti.", pesanUntuk(exceptionUntuk(HttpStatusCode.InternalServerError)))
    }
}
