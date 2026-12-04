package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.ai.AsistenGemini
import id.ac.itera.laporkampus.ai.SaranLaporan
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpTimeout
import io.ktor.http.HttpHeaders
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Tanpa jaringan: MockEngine meniru balasan generateContent. Kunci di sini kunci palsu. */
class AsistenGeminiTest {
    private var bodyTerkirim = ""
    private var urlTerkirim = ""
    private var headerKunci: String? = null

    private fun asisten(teksJawaban: String) = AsistenGemini(
        HttpClient(MockEngine { req ->
            urlTerkirim = req.url.toString()
            headerKunci = req.headers["x-goog-api-key"]
            bodyTerkirim = (req.body as TextContent).text
            val isi = teksJawaban.replace("\\", "\\\\").replace("\"", "\\\"")
            respond(
                """{"candidates":[{"content":{"parts":[{"text":"$isi"}],"role":"model"},"finishReason":"STOP"}]}""",
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }) { install(HttpTimeout); expectSuccess = true },
        kunci = "kunci-uji",
    )

    @Test
    fun jawabanValidMenjadiSaran() = runBlocking {
        val hasil = asisten("""{"kategori":"AC","gedung":"GKU 1","urgensi":"Tinggi","alasan":"Lantai licin."}""")
            .sarankan("AC di GKU 1 R201 netes ke meja, lantai licin")
        assertEquals(SaranLaporan("AC", "GKU 1", "Tinggi", "Lantai licin."), hasil.getOrThrow())
        assertEquals("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent", urlTerkirim)
        assertEquals("kunci-uji", headerKunci)
        assertFalse("kunci-uji" in urlTerkirim, "kunci tidak boleh ada di URL")
        assertTrue("\"responseMimeType\":\"application/json\"" in bodyTerkirim)
        assertTrue("\"responseSchema\":{\"type\":\"OBJECT\"" in bodyTerkirim)
    }

    @Test
    fun nilaiDiLuarDaftarDianggapGagal() = runBlocking {
        val hasil = asisten("""{"kategori":"Internet","gedung":"GKU 1","urgensi":"Sedang"}""").sarankan("wifi lemot")
        assertTrue(hasil.isFailure)
        println("Galat: ${hasil.exceptionOrNull()?.message}")
    }
}
