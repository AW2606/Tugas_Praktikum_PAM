package id.ac.itera.laporkampus

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import id.ac.itera.laporkampus.data.LaporanApi
import id.ac.itera.laporkampus.data.SumberLaporanOffline
import id.ac.itera.laporkampus.db.LaporKampusDb
import id.ac.itera.laporkampus.model.StatusLaporan
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Database di memori yang baru untuk setiap test. */
fun dbUji(): LaporKampusDb {
    val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    LaporKampusDb.Schema.create(driver)
    return LaporKampusDb(driver)
}

/** LaporanApi palsu: MockEngine membalas JSON tertentu, atau error HTTP bila json == null. */
fun apiUji(json: String?): LaporanApi {
    val mesin = MockEngine {
        if (json == null) respondError(HttpStatusCode.ServiceUnavailable)
        else respond(json, headers = headersOf(HttpHeaders.ContentType, "application/json"))
    }
    return LaporanApi(HttpClient(mesin) {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        expectSuccess = true
    })
}

const val JSON_SERVER = """[
  {"id": 1, "judul": "Proyektor mati", "lokasi": "GKU 1 R201", "status": "Baru", "petugas": null, "catatan": null, "dibuatPada": "2026-12-01"},
  {"id": 2, "judul": "AC mati", "lokasi": "GKU 2 R305", "status": "Diproses", "petugas": "Pak Joko", "catatan": null},
  {"id": 3, "judul": "Keran bocor", "lokasi": "Perpustakaan", "status": "Selesai", "petugas": null, "catatan": "Keran diganti"}
]"""

class SumberLaporanOfflineTest {

    @Test
    fun segarkanMengisiTabel() = runBlocking {
        val db = dbUji()
        val sumber = SumberLaporanOffline(db, apiUji(JSON_SERVER))
        assertEquals(0, sumber.pantauSemua().first().size)

        sumber.segarkan()

        val isi = sumber.pantauSemua().first()
        assertEquals(listOf(3, 2, 1), isi.map { it.id }, "urut id DESC dari query semua")
        assertEquals(StatusLaporan.Diproses("Pak Joko"), isi.first { it.id == 2 }.status)
        assertEquals(StatusLaporan.Selesai("Keran diganti"), isi.first { it.id == 3 }.status)
    }

    @Test
    fun apiGagalDataLamaTetapAda() = runBlocking {
        val db = dbUji()
        SumberLaporanOffline(db, apiUji(JSON_SERVER)).segarkan()   // data lama: 3 baris

        val sumberGagal = SumberLaporanOffline(db, apiUji(null))
        assertFailsWith<Exception> { sumberGagal.segarkan() }

        assertEquals(3, sumberGagal.pantauSemua().first().size, "data lama tidak boleh hilang")
    }
}
