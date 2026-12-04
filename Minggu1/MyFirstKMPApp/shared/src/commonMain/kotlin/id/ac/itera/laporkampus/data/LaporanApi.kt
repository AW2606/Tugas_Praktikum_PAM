package id.ac.itera.laporkampus.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

/** Pemanggilan REST ke /laporan. */
class LaporanApi(private val client: HttpClient = buatClient()) {
    suspend fun semua(): List<LaporanDto> = client.get("$BASE_URL/laporan").body()

    suspend fun ambil(id: Int): LaporanDto = client.get("$BASE_URL/laporan/$id").body()

    suspend fun kirim(baru: LaporanBaruDto): LaporanDto = client.post("$BASE_URL/laporan") {
        contentType(ContentType.Application.Json)
        setBody(baru)
    }.body()
}
