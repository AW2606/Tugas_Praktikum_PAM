package id.ac.itera.laporkampus.ai

import io.ktor.client.HttpClient
import io.ktor.client.plugins.timeout
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.content.TextContent
import kotlinx.serialization.json.Json

/**
 * Asisten sungguhan lewat REST generateContent Gemini dengan structured output (SKEMA_SARAN).
 *
 * KEAMANAN KUNCI:
 * - [kunci] datang dari titik masuk (BuildConfig di Android, local.properties/env di desktop), tidak
 *   pernah ditulis di kode, tidak pernah di-log, dan tidak ikut ke pesan galat di layar.
 * - Kunci dikirim lewat header x-goog-api-key, BUKAN parameter ?key= di URL: pesan exception Ktor
 *   (misalnya ClientRequestException untuk 4xx) memuat URL lengkap, jadi kunci di URL bisa bocor ke log.
 */
class AsistenGemini(
    private val client: HttpClient,
    private val kunci: String,
    private val model: String = MODEL_GEMINI,
) : AsistenLaporan {

    override suspend fun sarankan(isi: String): Result<SaranLaporan> = runCatching {
        val permintaan = GeminiRequest(
            contents = listOf(Content(listOf(Part(susunPrompt(isi))))),
            generationConfig = GenerationConfig("application/json", SKEMA_SARAN),
        )
        // Body diserialisasi sendiri dengan explicitNulls = false supaya field skema yang null
        // (mis. "properties" pada STRING) tidak terkirim sebagai null.
        val balasan = client.post(urlGenerateContent(model)) {
            header("x-goog-api-key", kunci)
            setBody(TextContent(json.encodeToString(permintaan), ContentType.Application.Json))
            timeout { requestTimeoutMillis = 30_000 } // model bisa lebih lambat dari server laporan
        }.bodyAsText()

        val teks = json.decodeFromString<GeminiResponse>(balasan)
            .candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: error("Gemini tidak memberi jawaban")
        json.decodeFromString<SaranLaporan>(teks).also { it.validasi() }
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true; explicitNulls = false }
    }
}

/** Jangan percaya begitu saja walau ada enum di skema: nilai di luar daftar dianggap gagal. */
fun SaranLaporan.validasi() {
    require(kategori in KATEGORI) { "kategori di luar daftar: $kategori" }
    require(gedung in GEDUNG) { "gedung di luar daftar: $gedung" }
    require(urgensi in URGENSI) { "urgensi di luar daftar: $urgensi" }
}
